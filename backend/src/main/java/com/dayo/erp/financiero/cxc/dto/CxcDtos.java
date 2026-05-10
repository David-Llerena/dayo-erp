package com.dayo.erp.financiero.cxc.dto;

import com.dayo.erp.financiero.cxc.Cobro;
import com.dayo.erp.financiero.cxc.CuentaCobrar;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CxcDtos {

    @Builder
    public record CxcDetalle(
        Long id, Long clienteId, String clienteIdentif, String clienteNombre,
        String documentoTipo, Long documentoId, String documentoNumero,
        LocalDate fechaEmision, LocalDate fechaVencimiento,
        BigDecimal montoTotal, BigDecimal montoCobrado, BigDecimal saldo,
        String estado, Integer diasVencido, String observacion
    ) {
        public static CxcDetalle from(CuentaCobrar c, String identif, String nombre) {
            int diasVenc = 0;
            if (c.getSaldo().signum() > 0 && c.getFechaVencimiento() != null) {
                diasVenc = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    c.getFechaVencimiento(), LocalDate.now());
                if (diasVenc < 0) diasVenc = 0;
            }
            return CxcDetalle.builder()
                .id(c.getId()).clienteId(c.getClienteId())
                .clienteIdentif(identif).clienteNombre(nombre)
                .documentoTipo(c.getDocumentoTipo()).documentoId(c.getDocumentoId())
                .documentoNumero(c.getDocumentoNumero())
                .fechaEmision(c.getFechaEmision()).fechaVencimiento(c.getFechaVencimiento())
                .montoTotal(c.getMontoTotal()).montoCobrado(c.getMontoCobrado()).saldo(c.getSaldo())
                .estado(c.getEstado()).diasVencido(diasVenc).observacion(c.getObservacion())
                .build();
        }
    }

    @Builder
    public record CobroDetalle(
        Long id, Long cuentaCobrarId, Long aperturaCajaId,
        LocalDate fecha, BigDecimal monto, String formaPago, String referencia,
        String observacion, String usuario
    ) {
        public static CobroDetalle from(Cobro c, String usuario) {
            return CobroDetalle.builder()
                .id(c.getId()).cuentaCobrarId(c.getCuentaCobrarId())
                .aperturaCajaId(c.getAperturaCajaId())
                .fecha(c.getFecha()).monto(c.getMonto()).formaPago(c.getFormaPago())
                .referencia(c.getReferencia()).observacion(c.getObservacion()).usuario(usuario)
                .build();
        }
    }

    public record RegistrarCobroRequest(
        @NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank String formaPago,
        @Size(max = 100) String referencia,
        @Size(max = 300) String observacion
    ) {}

    private CxcDtos() {}
}
