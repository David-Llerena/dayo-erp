package com.dayo.erp.caja.dto;

import com.dayo.erp.caja.AperturaCaja;
import com.dayo.erp.caja.MovimientoCaja;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class CajaDtos {

    @Builder
    public record AperturaDetalle(
        Long id, Long cajaId, String cajaNombre, Long usuarioId, String usuario,
        OffsetDateTime fechaApertura, BigDecimal montoInicial,
        OffsetDateTime fechaCierre, BigDecimal montoEsperado, BigDecimal montoFisico, BigDecimal diferencia,
        String observacionApertura, String observacionCierre, String estado,
        // Datos calculados
        BigDecimal totalEfectivoEnCaja, BigDecimal totalVentas, BigDecimal totalCobros,
        BigDecimal totalIngresosOtros, BigDecimal totalEgresos
    ) {
        public static AperturaDetalle from(AperturaCaja a, String caja, String usuario,
                                             BigDecimal totalEfectivo, BigDecimal totalVentas,
                                             BigDecimal totalCobros, BigDecimal otrosIng, BigDecimal egresos) {
            return AperturaDetalle.builder()
                .id(a.getId()).cajaId(a.getCajaId()).cajaNombre(caja)
                .usuarioId(a.getUsuarioId()).usuario(usuario)
                .fechaApertura(a.getFechaApertura()).montoInicial(a.getMontoInicial())
                .fechaCierre(a.getFechaCierre()).montoEsperado(a.getMontoEsperado())
                .montoFisico(a.getMontoFisico()).diferencia(a.getDiferencia())
                .observacionApertura(a.getObservacionApertura()).observacionCierre(a.getObservacionCierre())
                .estado(a.getEstado())
                .totalEfectivoEnCaja(totalEfectivo).totalVentas(totalVentas).totalCobros(totalCobros)
                .totalIngresosOtros(otrosIng).totalEgresos(egresos)
                .build();
        }
    }

    @Builder
    public record MovimientoDetalle(
        Long id, Long aperturaCajaId, String tipo, BigDecimal monto, String formaPago,
        String descripcion, String documentoTipo, Long documentoId, String documentoNumero,
        OffsetDateTime fecha
    ) {
        public static MovimientoDetalle from(MovimientoCaja m) {
            return MovimientoDetalle.builder()
                .id(m.getId()).aperturaCajaId(m.getAperturaCajaId())
                .tipo(m.getTipo()).monto(m.getMonto()).formaPago(m.getFormaPago())
                .descripcion(m.getDescripcion())
                .documentoTipo(m.getDocumentoTipo()).documentoId(m.getDocumentoId())
                .documentoNumero(m.getDocumentoNumero())
                .fecha(m.getFecha())
                .build();
        }
    }

    public record AbrirRequest(
        @NotNull Long cajaId,
        @NotNull @PositiveOrZero BigDecimal montoInicial,
        @Size(max = 300) String observacion
    ) {}

    public record CerrarRequest(
        @NotNull @PositiveOrZero BigDecimal montoFisico,
        @Size(max = 300) String observacion
    ) {}

    public record MovimientoManualRequest(
        @NotBlank String tipo,                    // INGRESO o EGRESO
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        String formaPago,
        @NotBlank @Size(max = 300) String descripcion
    ) {}

    private CajaDtos() {}
}
