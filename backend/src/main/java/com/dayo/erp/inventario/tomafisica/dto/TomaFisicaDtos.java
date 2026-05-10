package com.dayo.erp.inventario.tomafisica.dto;

import com.dayo.erp.inventario.tomafisica.TomaFisica;
import com.dayo.erp.inventario.tomafisica.TomaFisicaDet;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class TomaFisicaDtos {

    @Builder
    public record TomaDetalle(
        Long id, String numero, Long bodegaId, String bodegaNombre,
        OffsetDateTime fechaInicio, OffsetDateTime fechaCierre,
        String estado, String observacion, String usuario,
        Long movimientoId, int totalLineas, int lineasContadas, int lineasConDiferencia
    ) {
        public static TomaDetalle from(TomaFisica t, String bodega, String usuario,
                                         List<TomaFisicaDet> dets) {
            int total = dets.size();
            int contadas = (int) dets.stream().filter(d -> d.getStockFisico() != null).count();
            int conDif = (int) dets.stream().filter(d ->
                d.getDiferencia() != null && d.getDiferencia().signum() != 0).count();
            return TomaDetalle.builder()
                .id(t.getId()).numero(t.getNumero())
                .bodegaId(t.getBodegaId()).bodegaNombre(bodega)
                .fechaInicio(t.getFechaInicio()).fechaCierre(t.getFechaCierre())
                .estado(t.getEstado()).observacion(t.getObservacion()).usuario(usuario)
                .movimientoId(t.getMovimientoId())
                .totalLineas(total).lineasContadas(contadas).lineasConDiferencia(conDif)
                .build();
        }
    }

    @Builder
    public record LineaDetalle(
        Long id, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal stockSistema, BigDecimal stockFisico, BigDecimal diferencia, String observacion
    ) {
        public static LineaDetalle from(TomaFisicaDet d, String pCodigo, String pNombre) {
            return LineaDetalle.builder()
                .id(d.getId()).productoId(d.getProductoId())
                .productoCodigo(pCodigo).productoNombre(pNombre)
                .stockSistema(d.getStockSistema()).stockFisico(d.getStockFisico())
                .diferencia(d.getDiferencia()).observacion(d.getObservacion())
                .build();
        }
    }

    public record AbrirRequest(
        @NotNull Long bodegaId,
        @Size(max = 500) String observacion
    ) {}

    public record RegistrarConteoRequest(
        @NotNull Long productoId,
        @NotNull @PositiveOrZero BigDecimal stockFisico,
        @Size(max = 300) String observacion
    ) {}

    private TomaFisicaDtos() {}
}
