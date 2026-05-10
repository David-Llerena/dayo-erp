package com.dayo.erp.reportes.dashboard.dto;

import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DashboardDtos {

    @Builder
    public record KPIs(
        // Ventas hoy
        BigDecimal ventasHoy, Integer cantidadVentasHoy,
        // Ventas mes
        BigDecimal ventasMes, Integer cantidadVentasMes,
        BigDecimal ventasMesAnterior, BigDecimal variacionMesPct,
        // Cobros y pagos pendientes
        BigDecimal cxcTotal, Integer cxcCantidad,
        BigDecimal cxcVencidas,
        BigDecimal cxpTotal, Integer cxpCantidad,
        BigDecimal cxpVencidas,
        // Inventario
        BigDecimal valorInventario, Integer productosStockBajo,
        Integer productosSinMov60d,
        // Caja
        BigDecimal saldoCajasAbiertas, Integer cajasAbiertas,
        // Bancos
        BigDecimal saldoBancos, Integer cuentasBancos,
        // Utilidad estimada
        BigDecimal utilidadMes
    ) {}

    @Builder
    public record VentasUltimos30Dias(LocalDate fecha, BigDecimal monto) {}

    @Builder
    public record TopProducto(String codigo, String nombre, BigDecimal cantidad, BigDecimal monto) {}

    @Builder
    public record DashboardCompleto(
        KPIs kpis,
        List<VentasUltimos30Dias> serieVentas,
        List<TopProducto> topProductos
    ) {}

    private DashboardDtos() {}
}
