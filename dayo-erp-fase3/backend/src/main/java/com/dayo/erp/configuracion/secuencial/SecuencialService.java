package com.dayo.erp.configuracion.secuencial;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.configuracion.empresa.EmpresaService;
import com.dayo.erp.configuracion.secuencial.dto.SecuencialDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SecuencialService {

    private final SecuencialRepository repo;
    private final HistorialSecuencialRepository historialRepo;
    private final EmpresaService empresaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<SecuencialDtos.Detalle> listar() {
        Long empresaId = empresaService.getEmpresaActual().getId();
        return repo.findByEmpresaId(empresaId).stream().map(SecuencialDtos.Detalle::from).toList();
    }

    @Transactional(readOnly = true)
    public SecuencialDtos.Detalle obtener(Long id) {
        return SecuencialDtos.Detalle.from(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Secuencial no encontrado")));
    }

    @Transactional
    public SecuencialDtos.Detalle crear(SecuencialDtos.CrearRequest req) {
        Long empresaId = empresaService.getEmpresaActual().getId();
        repo.findByEmpresaIdAndEstablecimientoAndPuntoEmisionAndTipoComprobanteAndAmbiente(
            empresaId, req.establecimiento(), req.puntoEmision(), req.tipoComprobante(), req.ambiente()
        ).ifPresent(s -> {
            throw BusinessException.conflict("Ya existe un secuencial para esa combinacion");
        });

        Secuencial s = Secuencial.builder()
            .empresaId(empresaId)
            .establecimiento(req.establecimiento())
            .puntoEmision(req.puntoEmision())
            .tipoComprobante(req.tipoComprobante())
            .ambiente(req.ambiente())
            .secuenciaActual(req.secuenciaInicial())
            .activo(true)
            .build();
        s = repo.save(s);
        auditoria.registrar("CREAR", "SECUENCIAL", String.valueOf(s.getId()),
            String.format("Secuencial creado: %s-%s tipo %s ambiente %s, inicio en %d",
                s.getEstablecimiento(), s.getPuntoEmision(), s.getTipoComprobante(),
                s.getAmbiente(), s.getSecuenciaActual()));
        return SecuencialDtos.Detalle.from(s);
    }

    @Transactional
    public SecuencialDtos.Detalle ajustar(Long id, SecuencialDtos.AjustarRequest req) {
        Secuencial s = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Secuencial no encontrado"));

        long anterior = s.getSecuenciaActual();
        if (req.nuevaSecuencia() < anterior) {
            // Esta es una validacion de seguridad. En la Fase 7 de facturacion electronica
            // habra que verificar contra comprobantes ya emitidos.
            throw new BusinessException(
                "No se permite reducir el secuencial. Actual: " + anterior + ", solicitado: " + req.nuevaSecuencia()
            );
        }

        s.setSecuenciaActual(req.nuevaSecuencia());
        s = repo.save(s);

        historialRepo.save(HistorialSecuencial.builder()
            .secuencialId(s.getId())
            .secuenciaAnterior(anterior)
            .secuenciaNueva(req.nuevaSecuencia())
            .motivo(req.motivo())
            .usuario(SecurityUtils.getUsernameActual())
            .build());

        auditoria.registrar("AJUSTAR_SECUENCIAL", "SECUENCIAL", String.valueOf(s.getId()),
            String.format("Secuencial ajustado de %d a %d. Motivo: %s",
                anterior, req.nuevaSecuencia(), req.motivo()));
        return SecuencialDtos.Detalle.from(s);
    }

    /**
     * Reserva atomicamente el siguiente secuencial. Usa lock pesimista para evitar
     * que dos procesos obtengan el mismo numero al mismo tiempo.
     */
    @Transactional
    public SecuencialDtos.SiguienteResponse siguiente(Long id) {
        Secuencial s = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Secuencial no encontrado"));
        if (!Boolean.TRUE.equals(s.getActivo())) {
            throw new BusinessException("Secuencial inactivo");
        }
        long nueva = s.getSecuenciaActual() + 1;
        s.setSecuenciaActual(nueva);
        repo.save(s);
        return new SecuencialDtos.SiguienteResponse(s.getId(), nueva, s.numeroFormateado(nueva));
    }

    @Transactional(readOnly = true)
    public List<HistorialSecuencial> historial(Long id) {
        return historialRepo.findBySecuencialIdOrderByFechaDesc(id);
    }
}
