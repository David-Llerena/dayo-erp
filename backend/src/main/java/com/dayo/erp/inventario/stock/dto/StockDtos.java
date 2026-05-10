package com.dayo.erp.inventario.stock.dto;

import com.dayo.erp.inventario.stock.Stock;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class StockDtos {

    @Builder
    public record StockDetalle(
        Long productoId, String productoCodigo, String productoNombre,
        Long bodegaId, String bodegaNombre,
        BigDecimal cantidad, BigDecimal costoPromedio, BigDecimal valorTotal,
        BigDecimal stockMinimo, BigDecimal stockMaximo,
        boolean stockBajo,
        OffsetDateTime fechaUltimoMovimiento
    ) {
        public static StockDetalle from(Stock s, String pCodigo, String pNombre, String bNombre,
                                         BigDecimal stockMin, BigDecimal stockMax) {
            BigDecimal valor = s.getCantidad().multiply(s.getCostoPromedio());
            boolean bajo = stockMin != null && stockMin.signum() > 0
                && s.getCantidad().compareTo(stockMin) <= 0;
            return StockDetalle.builder()
                .productoId(s.getProductoId()).productoCodigo(pCodigo).productoNombre(pNombre)
                .bodegaId(s.getBodegaId()).bodegaNombre(bNombre)
                .cantidad(s.getCantidad()).costoPromedio(s.getCostoPromedio()).valorTotal(valor)
                .stockMinimo(stockMin).stockMaximo(stockMax).stockBajo(bajo)
                .fechaUltimoMovimiento(s.getFechaUltimoMovimiento())
                .build();
        }
    }

    private StockDtos() {}
}
