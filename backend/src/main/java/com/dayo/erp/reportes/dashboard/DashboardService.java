package com.dayo.erp.reportes.dashboard;

import com.dayo.erp.reportes.dashboard.dto.DashboardDtos;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    @PersistenceContext
    private EntityManager em;

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    @Transactional(readOnly = true)
    public DashboardDtos.DashboardCompleto obtener() {
        return DashboardDtos.DashboardCompleto.builder()
            .kpis(calcularKpis())
            .serieVentas(serieVentasUltimos30Dias())
            .topProductos(topProductosMes(10))
            .build();
    }

    private DashboardDtos.KPIs calcularKpis() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate inicioMesAnt = inicioMes.minusMonths(1);
        LocalDate finMesAnt = inicioMes.minusDays(1);

        // Ventas hoy
        Object[] vHoy = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(v.total), 0), COUNT(v)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision = :fecha
            """).setParameter("fecha", hoy).getSingleResult();

        // Ventas mes actual
        Object[] vMes = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(v.total), 0), COUNT(v)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            """).setParameter("desde", inicioMes).setParameter("hasta", hoy).getSingleResult();

        // Ventas mes anterior
        BigDecimal vMesAnt = (BigDecimal) em.createQuery("""
            SELECT COALESCE(SUM(v.total), 0)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            """).setParameter("desde", inicioMesAnt).setParameter("hasta", finMesAnt).getSingleResult();

        BigDecimal variacion = BigDecimal.ZERO;
        BigDecimal vMesActual = (BigDecimal) vMes[0];
        if (vMesAnt.signum() > 0) {
            variacion = vMesActual.subtract(vMesAnt).multiply(CIEN)
                .divide(vMesAnt, 2, RoundingMode.HALF_UP);
        }

        // CxC
        Object[] cxcInfo = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(c.saldo), 0), COUNT(c),
                   COALESCE(SUM(CASE WHEN c.fechaVencimiento < :hoy THEN c.saldo ELSE 0 END), 0)
            FROM CuentaCobrar c
            WHERE c.saldo > 0 AND c.estado IN ('PENDIENTE', 'PARCIAL')
            """).setParameter("hoy", hoy).getSingleResult();

        // CxP
        Object[] cxpInfo = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(c.saldo), 0), COUNT(c),
                   COALESCE(SUM(CASE WHEN c.fechaVencimiento < :hoy THEN c.saldo ELSE 0 END), 0)
            FROM CuentaPagar c
            WHERE c.saldo > 0 AND c.estado IN ('PENDIENTE', 'PARCIAL')
            """).setParameter("hoy", hoy).getSingleResult();

        // Inventario
        BigDecimal valorInv = (BigDecimal) em.createQuery("""
            SELECT COALESCE(SUM(s.cantidad * p.costoPromedio), 0)
            FROM Stock s
            JOIN Producto p ON p.id = s.productoId
            WHERE p.activo = true
            """).getSingleResult();

        Long stockBajoCnt = (Long) em.createQuery("""
            SELECT COUNT(p) FROM Producto p
            WHERE p.activo = true AND p.stockMinimo > 0
              AND COALESCE((SELECT SUM(s.cantidad) FROM Stock s WHERE s.productoId = p.id), 0) <= p.stockMinimo
            """).getSingleResult();

        // Caja
        Object[] cajaInfo = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(a.montoInicial +
              COALESCE((SELECT SUM(CASE WHEN m.tipo IN ('VENTA_EFECTIVO', 'COBRO_EFECTIVO', 'INGRESO')
                                          THEN m.monto ELSE -m.monto END)
                        FROM MovimientoCaja m WHERE m.aperturaCajaId = a.id), 0)), 0),
                   COUNT(a)
            FROM AperturaCaja a
            WHERE a.estado = 'ABIERTA'
            """).getSingleResult();

        // Bancos
        Object[] bancoInfo = (Object[]) em.createQuery("""
            SELECT COALESCE(SUM(c.saldoActual), 0), COUNT(c)
            FROM CuentaBancaria c
            WHERE c.activo = true
            """).getSingleResult();

        // Utilidad estimada del mes (ventas - costo)
        BigDecimal costoMes = (BigDecimal) em.createQuery("""
            SELECT COALESCE(SUM(d.costoUnitario * d.cantidad), 0)
            FROM VentaDet d
            JOIN VentaCab v ON v.id = d.ventaId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            """).setParameter("desde", inicioMes).setParameter("hasta", hoy).getSingleResult();
        BigDecimal subtotalMes = (BigDecimal) em.createQuery("""
            SELECT COALESCE(SUM(v.subtotal), 0)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            """).setParameter("desde", inicioMes).setParameter("hasta", hoy).getSingleResult();

        return DashboardDtos.KPIs.builder()
            .ventasHoy((BigDecimal) vHoy[0])
            .cantidadVentasHoy(((Number) vHoy[1]).intValue())
            .ventasMes(vMesActual)
            .cantidadVentasMes(((Number) vMes[1]).intValue())
            .ventasMesAnterior(vMesAnt)
            .variacionMesPct(variacion)
            .cxcTotal((BigDecimal) cxcInfo[0])
            .cxcCantidad(((Number) cxcInfo[1]).intValue())
            .cxcVencidas((BigDecimal) cxcInfo[2])
            .cxpTotal((BigDecimal) cxpInfo[0])
            .cxpCantidad(((Number) cxpInfo[1]).intValue())
            .cxpVencidas((BigDecimal) cxpInfo[2])
            .valorInventario(valorInv)
            .productosStockBajo(stockBajoCnt.intValue())
            .productosSinMov60d(0) // Calculado en otra query si se quiere
            .saldoCajasAbiertas((BigDecimal) cajaInfo[0])
            .cajasAbiertas(((Number) cajaInfo[1]).intValue())
            .saldoBancos((BigDecimal) bancoInfo[0])
            .cuentasBancos(((Number) bancoInfo[1]).intValue())
            .utilidadMes(subtotalMes.subtract(costoMes))
            .build();
    }

    private List<DashboardDtos.VentasUltimos30Dias> serieVentasUltimos30Dias() {
        LocalDate hasta = LocalDate.now();
        LocalDate desde = hasta.minusDays(29);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT v.fechaEmision, COALESCE(SUM(v.total), 0)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY v.fechaEmision ORDER BY v.fechaEmision
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getResultList();
        return rows.stream().map(r ->
            DashboardDtos.VentasUltimos30Dias.builder()
                .fecha((LocalDate) r[0]).monto((BigDecimal) r[1])
                .build()).toList();
    }

    private List<DashboardDtos.TopProducto> topProductosMes(int limit) {
        LocalDate hasta = LocalDate.now();
        LocalDate desde = hasta.withDayOfMonth(1);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT p.codigo, p.nombre, COALESCE(SUM(d.cantidad), 0), COALESCE(SUM(d.subtotal), 0)
            FROM VentaDet d
            JOIN VentaCab v ON v.id = d.ventaId
            JOIN Producto p ON p.id = d.productoId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY p.codigo, p.nombre
            ORDER BY SUM(d.subtotal) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .setMaxResults(limit)
            .getResultList();
        return rows.stream().map(r -> DashboardDtos.TopProducto.builder()
            .codigo((String) r[0]).nombre((String) r[1])
            .cantidad((BigDecimal) r[2]).monto((BigDecimal) r[3])
            .build()).toList();
    }
}
