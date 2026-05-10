package com.dayo.erp.bancos.movimiento.dto;

import com.dayo.erp.bancos.movimiento.MovimientoBancario;
import com.dayo.erp.bancos.movimiento.TransferenciaBancaria;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class MovimientoDtos {

    @Builder
    public record MovimientoDetalle(
        Long id, String codigo, Long cuentaBancariaId, String cuentaAlias,
        LocalDate fecha, String tipo, BigDecimal monto, BigDecimal saldoDespues,
        String descripcion, String referencia,
        String documentoTipo, Long documentoId, String documentoNumero,
        Long cobroId, Long pagoId, Long transaccionPagoId, Long transferenciaId,
        Boolean conciliado, Long conciliacionId,
        String observacion, OffsetDateTime fechaCreacion, String usuario
    ) {
        public static MovimientoDetalle from(MovimientoBancario m, String cuentaAlias, String usuario) {
            return MovimientoDetalle.builder()
                .id(m.getId()).codigo(m.getCodigo())
                .cuentaBancariaId(m.getCuentaBancariaId()).cuentaAlias(cuentaAlias)
                .fecha(m.getFecha()).tipo(m.getTipo()).monto(m.getMonto())
                .saldoDespues(m.getSaldoDespues())
                .descripcion(m.getDescripcion()).referencia(m.getReferencia())
                .documentoTipo(m.getDocumentoTipo()).documentoId(m.getDocumentoId())
                .documentoNumero(m.getDocumentoNumero())
                .cobroId(m.getCobroId()).pagoId(m.getPagoId())
                .transaccionPagoId(m.getTransaccionPagoId()).transferenciaId(m.getTransferenciaId())
                .conciliado(m.getConciliado()).conciliacionId(m.getConciliacionId())
                .observacion(m.getObservacion()).fechaCreacion(m.getFechaCreacion())
                .usuario(usuario)
                .build();
        }
    }

    public record MovimientoCrearRequest(
        @NotNull Long cuentaBancariaId,
        @NotNull LocalDate fecha,
        @NotBlank String tipo,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank @Size(max = 300) String descripcion,
        @Size(max = 100) String referencia,
        @Size(max = 500) String observacion
    ) {}

    @Builder
    public record TransferenciaDetalle(
        Long id, String codigo,
        Long cuentaOrigenId, String cuentaOrigenAlias,
        Long cuentaDestinoId, String cuentaDestinoAlias,
        LocalDate fecha, BigDecimal monto, String referencia, String descripcion,
        Long movimientoEnvioId, Long movimientoRecepcionId,
        OffsetDateTime fechaCreacion, String usuario
    ) {
        public static TransferenciaDetalle from(TransferenciaBancaria t,
                                                   String origAlias, String destAlias, String usuario) {
            return TransferenciaDetalle.builder()
                .id(t.getId()).codigo(t.getCodigo())
                .cuentaOrigenId(t.getCuentaOrigenId()).cuentaOrigenAlias(origAlias)
                .cuentaDestinoId(t.getCuentaDestinoId()).cuentaDestinoAlias(destAlias)
                .fecha(t.getFecha()).monto(t.getMonto())
                .referencia(t.getReferencia()).descripcion(t.getDescripcion())
                .movimientoEnvioId(t.getMovimientoEnvioId())
                .movimientoRecepcionId(t.getMovimientoRecepcionId())
                .fechaCreacion(t.getFechaCreacion()).usuario(usuario)
                .build();
        }
    }

    public record TransferenciaCrearRequest(
        @NotNull Long cuentaOrigenId,
        @NotNull Long cuentaDestinoId,
        @NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @Size(max = 100) String referencia,
        @NotBlank @Size(max = 300) String descripcion
    ) {}

    private MovimientoDtos() {}
}
