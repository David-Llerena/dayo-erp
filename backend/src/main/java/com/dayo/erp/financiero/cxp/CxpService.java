package com.dayo.erp.financiero.cxp;

import com.dayo.erp.financiero.cxp.dto.CxpDtos;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.proveedor.ProveedorRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CxpService {

    private final CuentaPagarRepository repo;
    private final PagoRepository pagoRepo;
    private final ProveedorRepository proveedorRepo;
    private final PersonaRepository personaRepo;
    private final UsuarioRepository usuarioRepo;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CxpDtos.CxpDetalle> buscar(Long proveedorId, String estado) {
        return repo.buscar(proveedorId, estado).stream().map(this::toDetalle).toList();
    }

    @Transactional(readOnly = true)
    public CxpDtos.CxpDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("CxP no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<CxpDtos.PagoDetalle> listarPagos(Long cxpId) {
        if (!repo.existsById(cxpId)) throw BusinessException.notFound("CxP no encontrada");
        return pagoRepo.findByCuentaPagarIdOrderByFecha(cxpId).stream()
            .map(p -> {
                String u = usuarioRepo.findById(p.getUsuarioId()).map(x -> x.getUsername()).orElse("?");
                return CxpDtos.PagoDetalle.from(p, u);
            }).toList();
    }

    private CxpDtos.CxpDetalle toDetalle(CuentaPagar c) {
        var pr = proveedorRepo.findById(c.getProveedorId()).orElse(null);
        String ruc = "?", nombre = "?";
        if (pr != null) {
            var p = personaRepo.findById(pr.getPersonaId()).orElse(null);
            if (p != null) { ruc = p.getIdentificacion(); nombre = p.getRazonSocial(); }
        }
        return CxpDtos.CxpDetalle.from(c, ruc, nombre);
    }

    /**
     * Registra un pago a una CxP. Lock pesimista, valida monto.
     */
    @Transactional
    public CxpDtos.PagoDetalle registrarPago(Long cxpId, CxpDtos.RegistrarPagoRequest req) {
        CuentaPagar c = repo.findForUpdate(cxpId)
            .orElseThrow(() -> BusinessException.notFound("CxP no encontrada"));
        if ("PAGADA".equals(c.getEstado())) throw new BusinessException("La CxP ya esta pagada");
        if ("ANULADA".equals(c.getEstado())) throw new BusinessException("La CxP esta anulada");
        if (req.monto().compareTo(c.getSaldo()) > 0) {
            throw new BusinessException("El monto excede el saldo pendiente: $" + c.getSaldo());
        }

        Long usuarioId = obtenerUsuarioId();
        Pago pago = Pago.builder()
            .cuentaPagarId(cxpId)
            .fecha(req.fecha()).monto(req.monto()).formaPago(req.formaPago())
            .referencia(req.referencia()).observacion(req.observacion())
            .usuarioId(usuarioId)
            .build();
        pago = pagoRepo.save(pago);

        c.setMontoPagado(c.getMontoPagado().add(req.monto()));
        c.setSaldo(c.getMontoTotal().subtract(c.getMontoPagado()));
        if (c.getSaldo().compareTo(BigDecimal.ZERO) <= 0) c.setEstado("PAGADA");
        else c.setEstado("PARCIAL");
        repo.save(c);

        auditoria.registrar("REGISTRAR_PAGO", "CXP", String.valueOf(cxpId),
            "Pago registrado: $" + req.monto() + " forma " + req.formaPago());

        // Asiento contable automatico (Fase 10)
        contabilizacionService.contabilizarPago(
            pago.getId(), "PG-" + pago.getId(), pago.getFecha(),
            req.monto(), req.formaPago(), c.getProveedorId(), c.getDocumentoNumero());

        String usuario = usuarioRepo.findById(usuarioId).map(u -> u.getUsername()).orElse("?");
        return CxpDtos.PagoDetalle.from(pago, usuario);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
