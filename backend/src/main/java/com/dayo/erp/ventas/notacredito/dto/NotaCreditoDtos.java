package com.dayo.erp.ventas.notacredito.dto;

import com.dayo.erp.ventas.notacredito.NotaCreditoCab;
import com.dayo.erp.ventas.notacredito.NotaCreditoDet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class NotaCreditoDtos {

    @Builder
    public record DetalleLinea(
        Long id, Long ventaDetId, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal ivaPorcentaje,
        BigDecimal subtotal, BigDecimal iva, BigDecimal total
    ) {
        public static DetalleLinea from(NotaCreditoDet d, String pCodigo, String pNombre) {
            return DetalleLinea.builder()
                .id(d.getId()).ventaDetId(d.getVentaDetId())
                .productoId(d.getProductoId()).productoCodigo(pCodigo).productoNombre(pNombre)
                .cantidad(d.getCantidad()).precioUnitario(d.getPrecioUnitario())
                .ivaPorcentaje(d.getIvaPorcentaje())
                .subtotal(d.getSubtotal()).iva(d.getIva()).total(d.getTotal())
                .build();
        }
    }

    @Builder
    public record Detalle(
        Long id, String numero, Long ventaId, String ventaNumero,
        LocalDate fecha, String motivo, Boolean devuelveAInventario,
        BigDecimal subtotal, BigDecimal iva, BigDecimal total,
        String estado, String usuario,
        List<DetalleLinea> detalles
    ) {
        public static Detalle from(NotaCreditoCab c, String ventaNumero, String usuario,
                                     List<DetalleLinea> detalles) {
            return Detalle.builder()
                .id(c.getId()).numero(c.getNumero())
                .ventaId(c.getVentaId()).ventaNumero(ventaNumero)
                .fecha(c.getFecha()).motivo(c.getMotivo())
                .devuelveAInventario(c.getDevuelveAInventario())
                .subtotal(c.getSubtotal()).iva(c.getIva()).total(c.getTotal())
                .estado(c.getEstado()).usuario(usuario)
                .detalles(detalles)
                .build();
        }
    }

    public record CrearLineaRequest(
        @NotNull Long ventaDetId,
        @NotNull @DecimalMin("0.0001") BigDecimal cantidad
    ) {}

    public record CrearRequest(
        @NotNull Long ventaId,
        @NotBlank @Size(max = 300) String motivo,
        @NotNull Boolean devuelveAInventario,
        @Valid @NotEmpty List<CrearLineaRequest> detalles
    ) {}

    private NotaCreditoDtos() {}
}
