package com.dayo.erp.inventario.stock;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.inventario.stock.dto.StockDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@Tag(name = "Stock")
public class StockController {

    private final StockService service;

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<List<StockDtos.StockDetalle>> porProducto(@PathVariable Long productoId) {
        return ApiResponse.ok(service.stockPorProducto(productoId));
    }

    @GetMapping("/bodega/{bodegaId}")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<List<StockDtos.StockDetalle>> porBodega(
        @PathVariable Long bodegaId,
        @RequestParam(defaultValue = "false") boolean soloConStock
    ) {
        return ApiResponse.ok(service.stockPorBodega(bodegaId, soloConStock));
    }

    @GetMapping("/bodega/{bodegaId}/stock-bajo")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<List<StockDtos.StockDetalle>> stockBajo(@PathVariable Long bodegaId) {
        return ApiResponse.ok(service.stockBajoEnBodega(bodegaId));
    }

    @GetMapping("/producto/{productoId}/total")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<BigDecimal> totalProducto(@PathVariable Long productoId) {
        return ApiResponse.ok(service.stockTotalProducto(productoId));
    }
}
