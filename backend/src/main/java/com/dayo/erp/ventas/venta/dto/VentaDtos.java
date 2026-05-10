package com.dayo.erp.ventas.venta.dto;

import com.dayo.erp.ventas.venta.VentaCab;
import com.dayo.erp.ventas.venta.VentaDet;
import com.dayo.erp.ventas.venta.VentaPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class VentaDtos {

    @Builder
    public record DetalleLinea(
        Long id, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal costoUnitario,
        BigDecimal descuentoPorcentaje, BigDecimal descuentoValor,
        Long ivaTarifaId, BigDecimal ivaPorcentaje,
        BigDecimal subtotal, BigDecimal iva, BigDecimal total,
        BigDecimal cantidadDevuelta
    ) {
        public static DetalleLinea from(VentaDet d, String pCodigo, String pNombre) {
            return DetalleLinea.builder()
                .id(d.getId()).productoId(d.getProductoId())
                .productoCodigo(pCodigo).productoNombre(pNombre)
                .cantidad(d.getCantidad()).precioUnitario(d.getPrecioUnitario()).costoUnitario(d.getCostoUnitario())
                .descuentoPorcentaje(d.getDescuentoPorcentaje()).descuentoValor(d.getDescuentoValor())
                .ivaTarifaId(d.getIvaTarifaId()).ivaPorcentaje(d.getIvaPorcentaje())
                .subtotal(d.getSubtotal()).iva(d.getIva()).total(d.getTotal())
                .cantidadDevuelta(d.getCantidadDevuelta())
                .build();
        }
    }

    @Builder
    public record PagoLinea(Long id, String formaPago, BigDecimal monto, String referencia) {
        public static PagoLinea from(VentaPago p) {
            return new PagoLinea(p.getId(), p.getFormaPago(), p.getMonto(), p.getReferencia());
        }
    }

    @Builder
    public record Detalle(
        Long id, String numero,
        Long clienteId, String clienteIdentif, String clienteNombre,
        Long vendedorId, String vendedorNombre,
        Long bodegaId, String bodegaNombre, Long aperturaCajaId,
        String tipoComprobante, String serieDocumento, String numeroDocumento,
        LocalDate fechaEmision,
        String formaPago, Integer plazoDias, LocalDate fechaVencimiento,
        BigDecimal subtotal, BigDecimal descuento, BigDecimal baseIva, BigDecimal baseNoIva,
        BigDecimal iva, BigDecimal total, BigDecimal totalPagado,
        String observacion, String estado,
        OffsetDateTime fechaAnulacion, String motivoAnulacion,
        OffsetDateTime fechaCreacion, String usuario,
        List<DetalleLinea> detalles, List<PagoLinea> pagos
    ) {
        public static Detalle from(VentaCab c, String identif, String cNombre,
                                     String vNombre, String bNombre, String usuario,
                                     List<DetalleLinea> detalles, List<PagoLinea> pagos) {
            return Detalle.builder()
                .id(c.getId()).numero(c.getNumero())
                .clienteId(c.getClienteId()).clienteIdentif(identif).clienteNombre(cNombre)
                .vendedorId(c.getVendedorId()).vendedorNombre(vNombre)
                .bodegaId(c.getBodegaId()).bodegaNombre(bNombre)
                .aperturaCajaId(c.getAperturaCajaId())
                .tipoComprobante(c.getTipoComprobante())
                .serieDocumento(c.getSerieDocumento()).numeroDocumento(c.getNumeroDocumento())
                .fechaEmision(c.getFechaEmision())
                .formaPago(c.getFormaPago()).plazoDias(c.getPlazoDias())
                .fechaVencimiento(c.getFechaVencimiento())
                .subtotal(c.getSubtotal()).descuento(c.getDescuento())
                .baseIva(c.getBaseIva()).baseNoIva(c.getBaseNoIva())
                .iva(c.getIva()).total(c.getTotal()).totalPagado(c.getTotalPagado())
                .observacion(c.getObservacion()).estado(c.getEstado())
                .fechaAnulacion(c.getFechaAnulacion()).motivoAnulacion(c.getMotivoAnulacion())
                .fechaCreacion(c.getFechaCreacion()).usuario(usuario)
                .detalles(detalles).pagos(pagos)
                .build();
        }
    }

    public record CrearLineaRequest(
        @NotNull Long productoId,
        @NotNull @DecimalMin("0.0001") BigDecimal cantidad,
        @NotNull @PositiveOrZero BigDecimal precioUnitario,
        @PositiveOrZero @DecimalMax("100.0") BigDecimal descuentoPorcentaje,
        Long ivaTarifaId,
        @PositiveOrZero @DecimalMax("100.0") BigDecimal ivaPorcentaje
    ) {}

    public record CrearPagoRequest(
        @NotBlank String formaPago,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @Size(max = 100) String referencia
    ) {}

    public record CrearRequest(
        @NotNull Long clienteId,
        Long vendedorId,
        @NotNull Long bodegaId,
        @NotBlank String tipoComprobante,
        @Size(max = 20) String serieDocumento,
        @Size(max = 50) String numeroDocumento,
        LocalDate fechaEmision,
        @NotBlank String formaPago,
        @PositiveOrZero Integer plazoDias,
        @Size(max = 500) String observacion,
        Long cotizacionId,
        @Valid @NotEmpty List<CrearLineaRequest> detalles,
        @Valid List<CrearPagoRequest> pagos
    ) {}

    public record AnularRequest(@NotBlank @Size(max = 300) String motivo) {}

    private VentaDtos() {}
}
