package com.dayo.erp.financiero.cxc;

import com.dayo.erp.caja.AperturaCaja;
import com.dayo.erp.caja.AperturaCajaRepository;
import com.dayo.erp.caja.CajaService;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.financiero.cxc.dto.CxcDtos;
import com.dayo.erp.maestros.cliente.ClienteRepository;
import com.dayo.erp.maestros.persona.PersonaRepository;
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
public class CxcService {

    private final CuentaCobrarRepository repo;
    private final CobroRepository cobroRepo;
    private final ClienteRepository clienteRepo;
    private final PersonaRepository personaRepo;
    private final UsuarioRepository usuarioRepo;
    private final AperturaCajaRepository aperturaRepo;
    private final CajaService cajaService;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CxcDtos.CxcDetalle> buscar(Long clienteId, String estado) {
        return repo.buscar(clienteId, estado).stream().map(this::toDetalle).toList();
    }

    @Transactional(readOnly = true)
    public CxcDtos.CxcDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("CxC no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<CxcDtos.CobroDetalle> listarCobros(Long cxcId) {
        if (!repo.existsById(cxcId)) throw BusinessException.notFound("CxC no encontrada");
        return cobroRepo.findByCuentaCobrarIdOrderByFecha(cxcId).stream().map(c -> {
            String u = usuarioRepo.findById(c.getUsuarioId()).map(x -> x.getUsername()).orElse("?");
            return CxcDtos.CobroDetalle.from(c, u);
        }).toList();
    }

    private CxcDtos.CxcDetalle toDetalle(CuentaCobrar c) {
        var cliente = clienteRepo.findById(c.getClienteId()).orElse(null);
        String identif = "?", nombre = "?";
        if (cliente != null) {
            var p = personaRepo.findById(cliente.getPersonaId()).orElse(null);
            if (p != null) { identif = p.getIdentificacion(); nombre = p.getRazonSocial(); }
        }
        return CxcDtos.CxcDetalle.from(c, identif, nombre);
    }

    /**
     * Registra un cobro a una CxC. Lock pesimista, valida monto.
     * Si el usuario tiene caja abierta, el cobro se registra como ingreso a esa caja.
     */
    @Transactional
    public CxcDtos.CobroDetalle registrarCobro(Long cxcId, CxcDtos.RegistrarCobroRequest req) {
        CuentaCobrar c = repo.findForUpdate(cxcId)
            .orElseThrow(() -> BusinessException.notFound("CxC no encontrada"));
        if ("COBRADA".equals(c.getEstado())) throw new BusinessException("La CxC ya esta cobrada");
        if ("ANULADA".equals(c.getEstado())) throw new BusinessException("La CxC esta anulada");
        if (req.monto().compareTo(c.getSaldo()) > 0) {
            throw new BusinessException("El monto excede el saldo pendiente: $" + c.getSaldo());
        }

        Long usuarioId = obtenerUsuarioId();
        AperturaCaja apertura = aperturaRepo.findByUsuarioIdAndEstado(usuarioId, "ABIERTA").orElse(null);

        Cobro cobro = Cobro.builder()
            .cuentaCobrarId(cxcId)
            .aperturaCajaId(apertura != null ? apertura.getId() : null)
            .fecha(req.fecha()).monto(req.monto()).formaPago(req.formaPago())
            .referencia(req.referencia()).observacion(req.observacion())
            .usuarioId(usuarioId)
            .build();
        cobro = cobroRepo.save(cobro);

        c.setMontoCobrado(c.getMontoCobrado().add(req.monto()));
        c.setSaldo(c.getMontoTotal().subtract(c.getMontoCobrado()));
        if (c.getSaldo().compareTo(BigDecimal.ZERO) <= 0) c.setEstado("COBRADA");
        else c.setEstado("PARCIAL");
        repo.save(c);

        // Si hay caja abierta, registrar como ingreso (excepto credito)
        if (apertura != null) {
            cajaService.registrarMovimientoVentaOCobro(
                apertura.getId(), "COBRO", req.monto(), req.formaPago(),
                "Cobro CxC " + c.getDocumentoNumero(),
                "COBRO", cobro.getId(), c.getDocumentoNumero());
        }

        auditoria.registrar("REGISTRAR_COBRO", "CXC", String.valueOf(cxcId),
            "Cobro registrado: $" + req.monto() + " forma " + req.formaPago());

        // Asiento contable automatico (Fase 10)
        contabilizacionService.contabilizarCobro(
            cobro.getId(), "CB-" + cobro.getId(), cobro.getFecha(),
            req.monto(), req.formaPago(), c.getClienteId(), c.getDocumentoNumero());

        String usuario = usuarioRepo.findById(usuarioId).map(u -> u.getUsername()).orElse("?");
        return CxcDtos.CobroDetalle.from(cobro, usuario);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
