package com.dayo.erp.compras.dto;

import com.dayo.erp.compras.CompraCab;
import com.dayo.erp.compras.CompraDet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class CompraDtos {

    @Builder
    public record DetalleLinea(
        Long id, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal cantidad, BigDecimal costoUnitario,
        BigDecimal descuentoPorcentaje, BigDecimal descuentoValor,
        Long ivaTarifaId, BigDecimal ivaPorcentaje,
        BigDecimal subtotal, BigDecimal iva, BigDecimal total
    ) {
        public static DetalleLinea from(CompraDet d, String pCodigo, String pNombre) {
            return DetalleLinea.builder()
                .id(d.getId()).productoId(d.getProductoId())
                .productoCodigo(pCodigo).productoNombre(pNombre)
                .cantidad(d.getCantidad()).costoUnitario(d.getCostoUnitario())
                .descuentoPorcentaje(d.getDescuentoPorcentaje()).descuentoValor(d.getDescuentoValor())
                .ivaTarifaId(d.getIvaTarifaId()).ivaPorcentaje(d.getIvaPorcentaje())
                .subtotal(d.getSubtotal()).iva(d.getIva()).total(d.getTotal())
                .build();
        }
    }

    @Builder
    public record Detalle(
        Long id, String numero,
        Long proveedorId, String proveedorRuc, String proveedorNombre,
        Long bodegaId, String bodegaNombre,
        String tipoDocumento, String serieDocumento, String numeroDocumento,
        LocalDate fechaEmision, LocalDate fechaRecepcion, String autorizacionSri,
        String formaPago, Integer plazoDias, LocalDate fechaVencimiento,
        BigDecimal subtotal, BigDecimal descuento, BigDecimal baseIva, BigDecimal baseNoIva,
        BigDecimal iva, BigDecimal ice, BigDecimal total,
        String estado, String observacion,
        OffsetDateTime fechaCreacion, OffsetDateTime fechaAplicacion, OffsetDateTime fechaAnulacion,
        String motivoAnulacion, String usuario,
        List<DetalleLinea> detalles
    ) {
        public static Detalle from(CompraCab c, String ruc, String pNombre, String bNombre, String usuario,
                                    List<DetalleLinea> detalles) {
            return Detalle.builder()
                .id(c.getId()).numero(c.getNumero())
                .proveedorId(c.getProveedorId()).proveedorRuc(ruc).proveedorNombre(pNombre)
                .bodegaId(c.getBodegaId()).bodegaNombre(bNombre)
                .tipoDocumento(c.getTipoDocumento()).serieDocumento(c.getSerieDocumento())
                .numeroDocumento(c.getNumeroDocumento())
                .fechaEmision(c.getFechaEmision()).fechaRecepcion(c.getFechaRecepcion())
                .autorizacionSri(c.getAutorizacionSri())
                .formaPago(c.getFormaPago()).plazoDias(c.getPlazoDias())
                .fechaVencimiento(c.getFechaVencimiento())
                .subtotal(c.getSubtotal()).descuento(c.getDescuento())
                .baseIva(c.getBaseIva()).baseNoIva(c.getBaseNoIva())
                .iva(c.getIva()).ice(c.getIce()).total(c.getTotal())
                .estado(c.getEstado()).observacion(c.getObservacion())
                .fechaCreacion(c.getFechaCreacion()).fechaAplicacion(c.getFechaAplicacion())
                .fechaAnulacion(c.getFechaAnulacion()).motivoAnulacion(c.getMotivoAnulacion())
                .usuario(usuario)
                .detalles(detalles)
                .build();
        }
    }

    public record CrearLineaRequest(
        @NotNull Long productoId,
        @NotNull @DecimalMin("0.0001") BigDecimal cantidad,
        @NotNull @PositiveOrZero BigDecimal costoUnitario,
        @PositiveOrZero @DecimalMax("100.0") BigDecimal descuentoPorcentaje,
        Long ivaTarifaId,
        @PositiveOrZero @DecimalMax("100.0") BigDecimal ivaPorcentaje
    ) {}

    public record CrearRequest(
        @NotNull Long proveedorId,
        @NotNull Long bodegaId,
        @NotBlank String tipoDocumento,
        @Size(max = 20) String serieDocumento,
        @Size(max = 50) String numeroDocumento,
        @NotNull LocalDate fechaEmision,
        LocalDate fechaRecepcion,
        @Size(max = 50) String autorizacionSri,
        @NotBlank String formaPago,
        @PositiveOrZero Integer plazoDias,
        @Size(max = 500) String observacion,
        @Valid @NotEmpty List<CrearLineaRequest> detalles
    ) {}

    public record AnularRequest(@NotBlank @Size(max = 300) String motivo) {}

    private CompraDtos() {}
}
