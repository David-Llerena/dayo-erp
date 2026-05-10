package com.dayo.erp.financiero.cxp.dto;

import com.dayo.erp.financiero.cxp.CuentaPagar;
import com.dayo.erp.financiero.cxp.Pago;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CxpDtos {

    @Builder
    public record CxpDetalle(
        Long id, Long proveedorId, String proveedorRuc, String proveedorNombre,
        String documentoTipo, Long documentoId, String documentoNumero,
        LocalDate fechaEmision, LocalDate fechaVencimiento,
        BigDecimal montoTotal, BigDecimal montoPagado, BigDecimal saldo,
        String estado, Integer diasVencido,
        String observacion
    ) {
        public static CxpDetalle from(CuentaPagar c, String ruc, String nombre) {
            int diasVenc = 0;
            if (c.getSaldo().signum() > 0 && c.getFechaVencimiento() != null) {
                diasVenc = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    c.getFechaVencimiento(), LocalDate.now());
                if (diasVenc < 0) diasVenc = 0;
            }
            return CxpDetalle.builder()
                .id(c.getId()).proveedorId(c.getProveedorId())
                .proveedorRuc(ruc).proveedorNombre(nombre)
                .documentoTipo(c.getDocumentoTipo()).documentoId(c.getDocumentoId())
                .documentoNumero(c.getDocumentoNumero())
                .fechaEmision(c.getFechaEmision()).fechaVencimiento(c.getFechaVencimiento())
                .montoTotal(c.getMontoTotal()).montoPagado(c.getMontoPagado()).saldo(c.getSaldo())
                .estado(c.getEstado()).diasVencido(diasVenc)
                .observacion(c.getObservacion())
                .build();
        }
    }

    @Builder
    public record PagoDetalle(
        Long id, Long cuentaPagarId, LocalDate fecha,
        BigDecimal monto, String formaPago, String referencia, String observacion, String usuario
    ) {
        public static PagoDetalle from(Pago p, String usuario) {
            return PagoDetalle.builder()
                .id(p.getId()).cuentaPagarId(p.getCuentaPagarId()).fecha(p.getFecha())
                .monto(p.getMonto()).formaPago(p.getFormaPago())
                .referencia(p.getReferencia()).observacion(p.getObservacion())
                .usuario(usuario)
                .build();
        }
    }

    public record RegistrarPagoRequest(
        @NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank String formaPago,
        @Size(max = 100) String referencia,
        @Size(max = 300) String observacion
    ) {}

    private CxpDtos() {}
}
