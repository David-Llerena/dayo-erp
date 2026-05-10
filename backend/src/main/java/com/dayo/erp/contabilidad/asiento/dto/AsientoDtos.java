package com.dayo.erp.contabilidad.asiento.dto;

import com.dayo.erp.contabilidad.asiento.AsientoCab;
import com.dayo.erp.contabilidad.asiento.AsientoDet;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class AsientoDtos {

    @Builder
    public record AsientoDetalle(
        Long id, String numero, LocalDate fecha,
        Long periodoId, String periodoNombre, String tipo,
        String descripcion, String referencia,
        String documentoTipo, Long documentoId, String documentoNumero,
        BigDecimal totalDebe, BigDecimal totalHaber,
        String estado, OffsetDateTime fechaCreacion, String usuario,
        OffsetDateTime fechaAnulacion, String motivoAnulacion,
        Long asientoReversaId, Long asientoOriginalId,
        List<LineaDetalle> lineas
    ) {
        public static AsientoDetalle from(AsientoCab c, String periodo, String usuario, List<LineaDetalle> lineas) {
            return AsientoDetalle.builder()
                .id(c.getId()).numero(c.getNumero()).fecha(c.getFecha())
                .periodoId(c.getPeriodoId()).periodoNombre(periodo).tipo(c.getTipo())
                .descripcion(c.getDescripcion()).referencia(c.getReferencia())
                .documentoTipo(c.getDocumentoTipo()).documentoId(c.getDocumentoId())
                .documentoNumero(c.getDocumentoNumero())
                .totalDebe(c.getTotalDebe()).totalHaber(c.getTotalHaber())
                .estado(c.getEstado()).fechaCreacion(c.getFechaCreacion()).usuario(usuario)
                .fechaAnulacion(c.getFechaAnulacion()).motivoAnulacion(c.getMotivoAnulacion())
                .asientoReversaId(c.getAsientoReversaId())
                .asientoOriginalId(c.getAsientoOriginalId())
                .lineas(lineas)
                .build();
        }
    }

    @Builder
    public record LineaDetalle(
        Long id, Long cuentaId, String cuentaCodigo, String cuentaNombre,
        BigDecimal debe, BigDecimal haber, String descripcion,
        String entidadTipo, Long entidadId, Integer orden
    ) {
        public static LineaDetalle from(AsientoDet d, String codigo, String nombre) {
            return LineaDetalle.builder()
                .id(d.getId()).cuentaId(d.getCuentaId())
                .cuentaCodigo(codigo).cuentaNombre(nombre)
                .debe(d.getDebe()).haber(d.getHaber())
                .descripcion(d.getDescripcion())
                .entidadTipo(d.getEntidadTipo()).entidadId(d.getEntidadId())
                .orden(d.getOrden())
                .build();
        }
    }

    public record AsientoManualRequest(
        @NotNull LocalDate fecha,
        @NotBlank @Size(max = 500) String descripcion,
        @Size(max = 100) String referencia,
        @NotNull @Size(min = 2) List<LineaManual> lineas
    ) {}

    public record LineaManual(
        @NotNull Long cuentaId,
        BigDecimal debe,
        BigDecimal haber,
        @Size(max = 300) String descripcion,
        String entidadTipo,
        Long entidadId
    ) {}

    public record AnularRequest(@NotBlank @Size(max = 500) String motivo) {}

    private AsientoDtos() {}
}
