package com.dayo.erp.ventas.cotizacion.dto;

import com.dayo.erp.ventas.cotizacion.CotizacionCab;
import com.dayo.erp.ventas.cotizacion.CotizacionDet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CotizacionDtos {

    @Builder
    public record DetalleLinea(
        Long id, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal cantidad, BigDecimal precioUnitario,
        BigDecimal descuentoPorcentaje, BigDecimal descuentoValor,
        Long ivaTarifaId, BigDecimal ivaPorcentaje,
        BigDecimal subtotal, BigDecimal iva, BigDecimal total
    ) {
        public static DetalleLinea from(CotizacionDet d, String pCodigo, String pNombre) {
            return DetalleLinea.builder()
                .id(d.getId()).productoId(d.getProductoId())
                .productoCodigo(pCodigo).productoNombre(pNombre)
                .cantidad(d.getCantidad()).precioUnitario(d.getPrecioUnitario())
                .descuentoPorcentaje(d.getDescuentoPorcentaje()).descuentoValor(d.getDescuentoValor())
                .ivaTarifaId(d.getIvaTarifaId()).ivaPorcentaje(d.getIvaPorcentaje())
                .subtotal(d.getSubtotal()).iva(d.getIva()).total(d.getTotal())
                .build();
        }
    }

    @Builder
    public record Detalle(
        Long id, String numero,
        Long clienteId, String clienteIdentif, String clienteNombre,
        Long vendedorId, String vendedorNombre,
        Long bodegaId, String bodegaNombre,
        LocalDate fecha, LocalDate fechaValidez, String observacion,
        BigDecimal subtotal, BigDecimal descuento, BigDecimal baseIva, BigDecimal baseNoIva,
        BigDecimal iva, BigDecimal total,
        String estado, Long ventaId, String usuario,
        List<DetalleLinea> detalles
    ) {
        public static Detalle from(CotizacionCab c, String identif, String cNombre,
                                     String vNombre, String bNombre, String usuario,
                                     List<DetalleLinea> detalles) {
            return Detalle.builder()
                .id(c.getId()).numero(c.getNumero())
                .clienteId(c.getClienteId()).clienteIdentif(identif).clienteNombre(cNombre)
                .vendedorId(c.getVendedorId()).vendedorNombre(vNombre)
                .bodegaId(c.getBodegaId()).bodegaNombre(bNombre)
                .fecha(c.getFecha()).fechaValidez(c.getFechaValidez())
                .observacion(c.getObservacion())
                .subtotal(c.getSubtotal()).descuento(c.getDescuento())
                .baseIva(c.getBaseIva()).baseNoIva(c.getBaseNoIva())
                .iva(c.getIva()).total(c.getTotal())
                .estado(c.getEstado()).ventaId(c.getVentaId()).usuario(usuario)
                .detalles(detalles)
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

    public record CrearRequest(
        @NotNull Long clienteId,
        Long vendedorId,
        @NotNull Long bodegaId,
        LocalDate fecha,
        @NotNull LocalDate fechaValidez,
        @Size(max = 500) String observacion,
        @Valid @NotEmpty List<CrearLineaRequest> detalles
    ) {}

    private CotizacionDtos() {}
}
