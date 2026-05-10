package com.dayo.erp.maestros.producto.dto;

import com.dayo.erp.maestros.producto.CodigoAlterno;
import com.dayo.erp.maestros.producto.CompatibilidadVehicular;
import com.dayo.erp.maestros.producto.Producto;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;

public class ProductoDtos {

    @Builder
    public record Detalle(
        Long id, String codigo, String codigoBarras, String codigoFabricante,
        String nombre, String descripcion,
        Long marcaId, Long categoriaId, Long unidadMedidaId,
        BigDecimal costoPromedio, BigDecimal costoUltimaCompra,
        BigDecimal precioMinorista, BigDecimal precioMayorista, BigDecimal precioEspecial,
        Long ivaTarifaId, Long iceTarifaId, Long irbpnrTarifaId,
        BigDecimal stockMinimo, BigDecimal stockMaximo,
        Boolean controlaStock, Boolean permiteDecimales,
        String imagenPath, String observaciones, Boolean activo
    ) {
        public static Detalle from(Producto p) {
            return Detalle.builder()
                .id(p.getId()).codigo(p.getCodigo()).codigoBarras(p.getCodigoBarras())
                .codigoFabricante(p.getCodigoFabricante()).nombre(p.getNombre())
                .descripcion(p.getDescripcion()).marcaId(p.getMarcaId())
                .categoriaId(p.getCategoriaId()).unidadMedidaId(p.getUnidadMedidaId())
                .costoPromedio(p.getCostoPromedio()).costoUltimaCompra(p.getCostoUltimaCompra())
                .precioMinorista(p.getPrecioMinorista()).precioMayorista(p.getPrecioMayorista())
                .precioEspecial(p.getPrecioEspecial())
                .ivaTarifaId(p.getIvaTarifaId()).iceTarifaId(p.getIceTarifaId())
                .irbpnrTarifaId(p.getIrbpnrTarifaId())
                .stockMinimo(p.getStockMinimo()).stockMaximo(p.getStockMaximo())
                .controlaStock(p.getControlaStock()).permiteDecimales(p.getPermiteDecimales())
                .imagenPath(p.getImagenPath()).observaciones(p.getObservaciones())
                .activo(p.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Size(max = 50) String codigo,
        @Size(max = 50) String codigoBarras,
        @Size(max = 50) String codigoFabricante,
        @NotBlank @Size(max = 300) String nombre,
        @Size(max = 1000) String descripcion,
        Long marcaId, Long categoriaId,
        @NotNull Long unidadMedidaId,
        @PositiveOrZero BigDecimal costoPromedio,
        @PositiveOrZero BigDecimal precioMinorista,
        @PositiveOrZero BigDecimal precioMayorista,
        @PositiveOrZero BigDecimal precioEspecial,
        Long ivaTarifaId, Long iceTarifaId, Long irbpnrTarifaId,
        @PositiveOrZero BigDecimal stockMinimo,
        @PositiveOrZero BigDecimal stockMaximo,
        Boolean controlaStock, Boolean permiteDecimales,
        @Size(max = 1000) String observaciones
    ) {}

    public record EditarRequest(
        @Size(max = 50) String codigoBarras,
        @Size(max = 50) String codigoFabricante,
        @NotBlank @Size(max = 300) String nombre,
        @Size(max = 1000) String descripcion,
        Long marcaId, Long categoriaId, Long unidadMedidaId,
        @PositiveOrZero BigDecimal precioMinorista,
        @PositiveOrZero BigDecimal precioMayorista,
        @PositiveOrZero BigDecimal precioEspecial,
        Long ivaTarifaId, Long iceTarifaId, Long irbpnrTarifaId,
        @PositiveOrZero BigDecimal stockMinimo,
        @PositiveOrZero BigDecimal stockMaximo,
        Boolean controlaStock, Boolean permiteDecimales,
        @Size(max = 1000) String observaciones,
        Boolean activo
    ) {}

    @Builder
    public record CodigoAlternoDto(Long id, Long productoId, String tipo, String codigo, String descripcion) {
        public static CodigoAlternoDto from(CodigoAlterno c) {
            return CodigoAlternoDto.builder().id(c.getId()).productoId(c.getProductoId())
                .tipo(c.getTipo()).codigo(c.getCodigo()).descripcion(c.getDescripcion()).build();
        }
    }

    public record CrearCodigoAlternoRequest(
        @NotBlank String tipo,
        @NotBlank @Size(max = 80) String codigo,
        @Size(max = 200) String descripcion
    ) {}

    @Builder
    public record CompatibilidadDto(Long id, Long productoId, Long modeloId, String marcaNombre, String modeloNombre,
                                     Integer anioDesde, Integer anioHasta, String observaciones) {
        public static CompatibilidadDto from(CompatibilidadVehicular c, String marca, String modelo) {
            return CompatibilidadDto.builder()
                .id(c.getId()).productoId(c.getProductoId()).modeloId(c.getModeloId())
                .marcaNombre(marca).modeloNombre(modelo)
                .anioDesde(c.getAnioDesde()).anioHasta(c.getAnioHasta())
                .observaciones(c.getObservaciones())
                .build();
        }
    }

    public record CrearCompatibilidadRequest(
        @NotNull Long modeloId,
        Integer anioDesde,
        Integer anioHasta,
        @Size(max = 300) String observaciones
    ) {}

    private ProductoDtos() {}
}
