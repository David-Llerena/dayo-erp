package com.dayo.erp.pagos.transaccion;

import com.dayo.erp.caja.AperturaCajaRepository;
import com.dayo.erp.caja.CajaService;
import com.dayo.erp.financiero.cxc.Cobro;
import com.dayo.erp.financiero.cxc.CobroRepository;
import com.dayo.erp.financiero.cxc.CuentaCobrar;
import com.dayo.erp.financiero.cxc.CuentaCobrarRepository;
import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.pasarela.PasarelaRepository;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Concilia transacciones APROBADAS con CxC: genera el cobro y marca la transaccion conciliada.
 * Tambien permite reversar conciliaciones erroneas y ver pendientes.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ConciliacionService {

    private final TransaccionRepository txRepo;
    private final OrdenPagoRepository ordenRepo;
    private final PasarelaRepository pasarelaRepo;
    private final CuentaCobrarRepository cxcRepo;
    private final CobroRepository cobroRepo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<PagosDtos.TransaccionDetalle> pendientesConciliar() {
        return txRepo.aprobadasNoConciliadas().stream().map(t -> {
            String n = pasarelaRepo.findById(t.getPasarelaId()).map(PasarelaPago::getNombre).orElse("?");
            return PagosDtos.TransaccionDetalle.from(t, n);
        }).toList();
    }

    /**
     * Concilia una transaccion aprobada generando el cobro correspondiente sobre la CxC
     * (si aplica) o marcandola como conciliada si era una orden suelta.
     */
    @Transactional
    public PagosDtos.TransaccionDetalle conciliar(Long transaccionId) {
        TransaccionPago tx = txRepo.findById(transaccionId)
            .orElseThrow(() -> BusinessException.notFound("Transaccion no encontrada"));
        if (!"APROBADA".equals(tx.getEstado())) {
            throw new BusinessException("Solo se pueden conciliar transacciones APROBADAS");
        }
        if (Boolean.TRUE.equals(tx.getConciliada())) {
            throw new BusinessException("La transaccion ya esta conciliada");
        }

        OrdenPago o = ordenRepo.findById(tx.getOrdenPagoId())
            .orElseThrow(() -> BusinessException.notFound("Orden no encontrada"));

        if ("CXC".equals(o.getDocumentoTipo()) && o.getDocumentoId() != null) {
            CuentaCobrar cxc = cxcRepo.findForUpdate(o.getDocumentoId())
                .orElseThrow(() -> BusinessException.notFound("CxC no encontrada"));

            BigDecimal montoConciliar = tx.getMonto().min(cxc.getSaldo());
            if (montoConciliar.signum() <= 0) {
                throw new BusinessException("La CxC no tiene saldo pendiente");
            }

            Long usuarioId = obtenerUsuarioId();
            Cobro cobro = Cobro.builder()
                .cuentaCobrarId(cxc.getId())
                .fecha(LocalDate.now())
                .monto(montoConciliar)
                .formaPago(formaPagoTransaccion(tx))
                .referencia(tx.getCodigo() + (tx.getAuthorizationCode() != null ? " auth:" + tx.getAuthorizationCode() : ""))
                .observacion("Pago en linea - " + (tx.getMensajePasarela() != null ? tx.getMensajePasarela() : "OK"))
                .usuarioId(usuarioId)
                .build();
            cobro = cobroRepo.save(cobro);

            cxc.setMontoCobrado(cxc.getMontoCobrado().add(montoConciliar));
            cxc.setSaldo(cxc.getMontoTotal().subtract(cxc.getMontoCobrado()));
            cxc.setEstado(cxc.getSaldo().compareTo(BigDecimal.ZERO) <= 0 ? "COBRADA" : "PARCIAL");
            cxcRepo.save(cxc);

            tx.setCobroId(cobro.getId());
            tx.setConciliada(true);
            txRepo.save(tx);

            auditoria.registrar("CONCILIAR_PAGO", "TRANSACCION", String.valueOf(tx.getId()),
                "Conciliada con cobro " + cobro.getId() + " por $" + montoConciliar);
        } else {
            // No hay CxC, solo marcamos conciliada
            tx.setConciliada(true);
            txRepo.save(tx);
            auditoria.registrar("CONCILIAR_PAGO", "TRANSACCION", String.valueOf(tx.getId()),
                "Conciliada (sin CxC asociada)");
        }

        String pasarelaNombre = pasarelaRepo.findById(tx.getPasarelaId()).map(PasarelaPago::getNombre).orElse("?");
        return PagosDtos.TransaccionDetalle.from(tx, pasarelaNombre);
    }

    /**
     * Confirma manualmente una transaccion (transferencia bancaria reportada por el cliente).
     * Pasa el estado de EN_PROCESO a APROBADA y luego concilia.
     */
    @Transactional
    public PagosDtos.TransaccionDetalle confirmarYConciliarManual(Long transaccionId) {
        TransaccionPago tx = txRepo.findById(transaccionId)
            .orElseThrow(() -> BusinessException.notFound("Transaccion no encontrada"));
        if (!"EN_PROCESO".equals(tx.getEstado())) {
            throw new BusinessException("Solo transacciones EN_PROCESO se pueden confirmar manualmente");
        }
        tx.setEstado("APROBADA");
        tx.setFechaAprobacion(java.time.OffsetDateTime.now());
        tx.setAuthorizationCode("MANUAL-" + tx.getId());
        txRepo.save(tx);

        // Marcar orden aprobada
        OrdenPago o = ordenRepo.findById(tx.getOrdenPagoId())
            .orElseThrow(() -> BusinessException.notFound("Orden no encontrada"));
        o.setEstado("APROBADA");
        ordenRepo.save(o);

        return conciliar(tx.getId());
    }

    private String formaPagoTransaccion(TransaccionPago tx) {
        if (tx.getMetodoPago() == null) return "OTRO";
        return switch (tx.getMetodoPago().toUpperCase()) {
            case "TARJETA_CREDITO", "TARJETA_DEBITO", "TARJETA" -> "TARJETA";
            case "TRANSFERENCIA"                                 -> "TRANSFERENCIA";
            case "EFECTIVO"                                      -> "EFECTIVO";
            default                                              -> "OTRO";
        };
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
