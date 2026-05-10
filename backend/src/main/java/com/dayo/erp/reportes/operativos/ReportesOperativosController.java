package com.dayo.erp.reportes.operativos;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.reportes.operativos.dto.ReporteDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes operativos")
public class ReportesOperativosController {

    private final ReportesOperativosService service;

    // ====== VENTAS ======
    @GetMapping("/ventas/resumen")
    @PreAuthorize("hasAuthority('PERM_REPORTE_VENTAS')")
    public ApiResponse<ReporteDtos.ResumenVentas> resumenVentas(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) { return ApiResponse.ok(service.resumenVentas(desde, hasta)); }

    @GetMapping("/ventas/por-dia")
    @PreAuthorize("hasAuthority('PERM_REPORTE_VENTAS')")
    public ApiResponse<List<ReporteDtos.VentasPorDia>> ventasPorDia(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) { return ApiResponse.ok(service.ventasPorDia(desde, hasta)); }

    @GetMapping("/ventas/por-vendedor")
    @PreAuthorize("hasAuthority('PERM_REPORTE_VENTAS')")
    public ApiResponse<List<ReporteDtos.VentasPorVendedor>> ventasPorVendedor(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) { return ApiResponse.ok(service.ventasPorVendedor(desde, hasta)); }

    @GetMapping("/ventas/por-cliente")
    @PreAuthorize("hasAuthority('PERM_REPORTE_VENTAS')")
    public ApiResponse<List<ReporteDtos.VentasPorCliente>> ventasPorCliente(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(defaultValue = "50") int limit
    ) { return ApiResponse.ok(service.ventasPorCliente(desde, hasta, limit)); }

    @GetMapping("/ventas/por-producto")
    @PreAuthorize("hasAuthority('PERM_REPORTE_VENTAS')")
    public ApiResponse<List<ReporteDtos.VentasPorProducto>> ventasPorProducto(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(defaultValue = "50") int limit
    ) { return ApiResponse.ok(service.ventasPorProducto(desde, hasta, limit)); }

    // ====== COMPRAS ======
    @GetMapping("/compras/resumen")
    @PreAuthorize("hasAuthority('PERM_REPORTE_COMPRAS')")
    public ApiResponse<ReporteDtos.ResumenCompras> resumenCompras(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) { return ApiResponse.ok(service.resumenCompras(desde, hasta)); }

    @GetMapping("/compras/por-proveedor")
    @PreAuthorize("hasAuthority('PERM_REPORTE_COMPRAS')")
    public ApiResponse<List<ReporteDtos.ComprasPorProveedor>> comprasPorProveedor(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(defaultValue = "50") int limit
    ) { return ApiResponse.ok(service.comprasPorProveedor(desde, hasta, limit)); }

    // ====== INVENTARIO ======
    @GetMapping("/inventario/valorizado")
    @PreAuthorize("hasAuthority('PERM_REPORTE_INVENTARIO')")
    public ApiResponse<List<ReporteDtos.InventarioValorizado>> inventarioValorizado() {
        return ApiResponse.ok(service.inventarioValorizado());
    }

    @GetMapping("/inventario/rotacion")
    @PreAuthorize("hasAuthority('PERM_REPORTE_INVENTARIO')")
    public ApiResponse<List<ReporteDtos.RotacionProducto>> rotacion(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(defaultValue = "100") int limit
    ) { return ApiResponse.ok(service.rotacion(desde, hasta, limit)); }

    @GetMapping("/inventario/sin-movimiento")
    @PreAuthorize("hasAuthority('PERM_REPORTE_INVENTARIO')")
    public ApiResponse<List<ReporteDtos.ProductoSinMovimiento>> sinMovimiento(
        @RequestParam(defaultValue = "60") int diasMin
    ) { return ApiResponse.ok(service.productosSinMovimiento(diasMin)); }

    @GetMapping("/inventario/stock-bajo")
    @PreAuthorize("hasAuthority('PERM_REPORTE_INVENTARIO')")
    public ApiResponse<List<ReporteDtos.StockBajo>> stockBajo() {
        return ApiResponse.ok(service.stockBajo());
    }

    // ====== FINANCIERO ======
    @GetMapping("/financiero/antiguedad-cxc")
    @PreAuthorize("hasAuthority('PERM_REPORTE_FINANCIERO')")
    public ApiResponse<List<ReporteDtos.AntiguedadCartera>> antiguedadCxC() {
        return ApiResponse.ok(service.antiguedadCxC());
    }

    @GetMapping("/financiero/antiguedad-cxp")
    @PreAuthorize("hasAuthority('PERM_REPORTE_FINANCIERO')")
    public ApiResponse<List<ReporteDtos.AntiguedadCartera>> antiguedadCxP() {
        return ApiResponse.ok(service.antiguedadCxP());
    }
}
