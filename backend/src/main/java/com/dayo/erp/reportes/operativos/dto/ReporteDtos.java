package com.dayo.erp.reportes.operativos.dto;

import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReporteDtos {

    // ============ VENTAS ============
    @Builder
    public record ResumenVentas(
        LocalDate desde, LocalDate hasta,
        Integer cantidadVentas, Integer ventasAnuladas,
        BigDecimal totalBruto, BigDecimal totalDescuentos, BigDecimal totalIva, BigDecimal totalNeto,
        BigDecimal ticketPromedio, BigDecimal costoTotal, BigDecimal utilidadBruta, BigDecimal margenPct
    ) {}

    @Builder
    public record VentasPorVendedor(
        Long vendedorId, String vendedorNombre,
        Integer cantidadVentas, BigDecimal totalNeto, BigDecimal utilidad
    ) {}

    @Builder
    public record VentasPorCliente(
        Long clienteId, String identificacion, String clienteNombre,
        Integer cantidadVentas, BigDecimal totalNeto, LocalDate ultimaCompra
    ) {}

    @Builder
    public record VentasPorProducto(
        Long productoId, String codigo, String nombre,
        BigDecimal cantidadVendida, BigDecimal totalNeto, BigDecimal utilidad, BigDecimal margenPct
    ) {}

    @Builder
    public record VentasPorDia(LocalDate fecha, Integer cantidad, BigDecimal monto) {}

    // ============ COMPRAS ============
    @Builder
    public record ResumenCompras(
        LocalDate desde, LocalDate hasta,
        Integer cantidadCompras, Integer comprasAnuladas,
        BigDecimal totalBruto, BigDecimal totalIva, BigDecimal totalNeto
    ) {}

    @Builder
    public record ComprasPorProveedor(
        Long proveedorId, String identificacion, String proveedorNombre,
        Integer cantidadCompras, BigDecimal totalNeto, LocalDate ultimaCompra
    ) {}

    // ============ INVENTARIO ============
    @Builder
    public record InventarioValorizado(
        Long productoId, String codigo, String nombre, String marca, String categoria,
        BigDecimal stockTotal, BigDecimal costoPromedio, BigDecimal valorTotal,
        BigDecimal precioVenta, BigDecimal margenPct
    ) {}

    @Builder
    public record RotacionProducto(
        Long productoId, String codigo, String nombre,
        BigDecimal stockActual, BigDecimal cantidadVendida,
        BigDecimal rotacion, Integer diasInventario
    ) {}

    @Builder
    public record ProductoSinMovimiento(
        Long productoId, String codigo, String nombre,
        BigDecimal stockActual, BigDecimal valorInmovilizado,
        LocalDate ultimoMovimiento, Integer diasSinMovimiento
    ) {}

    @Builder
    public record StockBajo(
        Long productoId, String codigo, String nombre,
        BigDecimal stockActual, BigDecimal stockMinimo, BigDecimal faltante
    ) {}

    // ============ FINANCIERO ============
    @Builder
    public record AntiguedadCartera(
        Long entidadId, String identificacion, String nombre,
        BigDecimal corriente, BigDecimal hasta30, BigDecimal hasta60,
        BigDecimal hasta90, BigDecimal mas90, BigDecimal total
    ) {}

    @Builder
    public record FlujoCajaItem(
        LocalDate fecha, String concepto, String tipo,
        BigDecimal ingresos, BigDecimal egresos, BigDecimal saldo
    ) {}

    private ReporteDtos() {}
}
