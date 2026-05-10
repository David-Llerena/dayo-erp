package com.dayo.erp.bancos.conciliacion.dto;

import com.dayo.erp.bancos.conciliacion.ConciliacionBancaria;
import com.dayo.erp.bancos.conciliacion.ExtractoLinea;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class ConciliacionDtos {

    @Builder
    public record ConciliacionDetalle(
        Long id, String codigo,
        Long cuentaBancariaId, String cuentaAlias,
        LocalDate fechaInicio, LocalDate fechaFin,
        BigDecimal saldoInicialExtracto, BigDecimal saldoFinalExtracto,
        BigDecimal saldoInicialErp, BigDecimal saldoFinalErp,
        BigDecimal diferencia, Integer movimientosConciliados,
        String estado, String observacion,
        OffsetDateTime fechaCierre, OffsetDateTime fechaCreacion, String usuario,
        Integer lineasExtracto, Integer lineasMatcheadas, Integer lineasNoEncontradas
    ) {
        public static ConciliacionDetalle from(ConciliacionBancaria c, String cuentaAlias, String usuario,
                                                  int lineas, int matched, int noEnc) {
            return ConciliacionDetalle.builder()
                .id(c.getId()).codigo(c.getCodigo())
                .cuentaBancariaId(c.getCuentaBancariaId()).cuentaAlias(cuentaAlias)
                .fechaInicio(c.getFechaInicio()).fechaFin(c.getFechaFin())
                .saldoInicialExtracto(c.getSaldoInicialExtracto())
                .saldoFinalExtracto(c.getSaldoFinalExtracto())
                .saldoInicialErp(c.getSaldoInicialErp())
                .saldoFinalErp(c.getSaldoFinalErp())
                .diferencia(c.getDiferencia()).movimientosConciliados(c.getMovimientosConciliados())
                .estado(c.getEstado()).observacion(c.getObservacion())
                .fechaCierre(c.getFechaCierre()).fechaCreacion(c.getFechaCreacion()).usuario(usuario)
                .lineasExtracto(lineas).lineasMatcheadas(matched).lineasNoEncontradas(noEnc)
                .build();
        }
    }

    public record CrearConciliacionRequest(
        @NotNull Long cuentaBancariaId,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin,
        @NotNull BigDecimal saldoInicialExtracto,
        @NotNull BigDecimal saldoFinalExtracto,
        @Size(max = 1000) String observacion
    ) {}

    @Builder
    public record LineaExtracto(
        Long id, Long conciliacionId,
        LocalDate fecha, String descripcion, String referencia,
        BigDecimal monto, String tipo,
        Long movimientoMatchedId, String estado, String observacion
    ) {
        public static LineaExtracto from(ExtractoLinea l) {
            return LineaExtracto.builder()
                .id(l.getId()).conciliacionId(l.getConciliacionId())
                .fecha(l.getFecha()).descripcion(l.getDescripcion()).referencia(l.getReferencia())
                .monto(l.getMonto()).tipo(l.getTipo())
                .movimientoMatchedId(l.getMovimientoMatchedId())
                .estado(l.getEstado()).observacion(l.getObservacion())
                .build();
        }
    }

    public record AgregarLineaRequest(
        @NotNull LocalDate fecha,
        @NotBlank @Size(max = 500) String descripcion,
        @Size(max = 100) String referencia,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank String tipo
    ) {}

    public record AgregarLineasBatchRequest(
        @NotNull List<AgregarLineaRequest> lineas
    ) {}

    public record MatchearRequest(
        @NotNull Long lineaExtractoId,
        @NotNull Long movimientoBancarioId
    ) {}

    public record CerrarRequest(
        @Size(max = 1000) String observacion
    ) {}

    private ConciliacionDtos() {}
}
