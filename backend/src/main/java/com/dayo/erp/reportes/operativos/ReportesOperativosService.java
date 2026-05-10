package com.dayo.erp.reportes.operativos;

import com.dayo.erp.reportes.operativos.dto.ReporteDtos;
import com.dayo.erp.security.exception.BusinessException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportesOperativosService {

    @PersistenceContext
    private EntityManager em;

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    // ============================================
    // VENTAS
    // ============================================

    @Transactional(readOnly = true)
    public ReporteDtos.ResumenVentas resumenVentas(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        Object[] r = (Object[]) em.createQuery("""
            SELECT
              COUNT(v),
              COALESCE(SUM(CASE WHEN v.estado = 'EMITIDA' THEN v.subtotal ELSE 0 END), 0),
              COALESCE(SUM(CASE WHEN v.estado = 'EMITIDA' THEN v.descuento ELSE 0 END), 0),
              COALESCE(SUM(CASE WHEN v.estado = 'EMITIDA' THEN v.iva ELSE 0 END), 0),
              COALESCE(SUM(CASE WHEN v.estado = 'EMITIDA' THEN v.total ELSE 0 END), 0),
              SUM(CASE WHEN v.estado = 'ANULADA' THEN 1 ELSE 0 END),
              SUM(CASE WHEN v.estado = 'EMITIDA' THEN 1 ELSE 0 END)
            FROM VentaCab v
            WHERE v.fechaEmision BETWEEN :desde AND :hasta
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getSingleResult();

        long totalCount   = ((Number) r[0]).longValue();
        BigDecimal bruto  = (BigDecimal) r[1];
        BigDecimal desc   = (BigDecimal) r[2];
        BigDecimal iva    = (BigDecimal) r[3];
        BigDecimal neto   = (BigDecimal) r[4];
        long anuladas     = ((Number) r[5]).longValue();
        long emitidas     = ((Number) r[6]).longValue();

        BigDecimal costo = (BigDecimal) em.createQuery("""
            SELECT COALESCE(SUM(d.costoUnitario * d.cantidad), 0)
            FROM VentaDet d
            JOIN VentaCab v ON v.id = d.ventaId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getSingleResult();

        BigDecimal utilidad = (neto.subtract(iva)).subtract(costo);
        BigDecimal ticket = emitidas > 0
            ? neto.divide(BigDecimal.valueOf(emitidas), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        BigDecimal margen = neto.subtract(iva).signum() > 0
            ? utilidad.multiply(CIEN).divide(neto.subtract(iva), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        return ReporteDtos.ResumenVentas.builder()
            .desde(desde).hasta(hasta)
            .cantidadVentas((int) emitidas).ventasAnuladas((int) anuladas)
            .totalBruto(bruto).totalDescuentos(desc).totalIva(iva).totalNeto(neto)
            .ticketPromedio(ticket).costoTotal(costo).utilidadBruta(utilidad).margenPct(margen)
            .build();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.VentasPorDia> ventasPorDia(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT v.fechaEmision, COUNT(v), COALESCE(SUM(v.total), 0)
            FROM VentaCab v
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY v.fechaEmision
            ORDER BY v.fechaEmision
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getResultList();
        return rows.stream().map(r -> ReporteDtos.VentasPorDia.builder()
            .fecha((LocalDate) r[0])
            .cantidad(((Number) r[1]).intValue())
            .monto((BigDecimal) r[2])
            .build()).toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.VentasPorVendedor> ventasPorVendedor(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT v.vendedorId, vd.razonSocial,
                   COUNT(v), COALESCE(SUM(v.total), 0),
                   COALESCE(SUM(v.subtotal -
                     (SELECT COALESCE(SUM(dd.costoUnitario * dd.cantidad), 0)
                      FROM VentaDet dd WHERE dd.ventaId = v.id)
                   ), 0)
            FROM VentaCab v
            LEFT JOIN Vendedor vd ON vd.id = v.vendedorId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
              AND v.vendedorId IS NOT NULL
            GROUP BY v.vendedorId, vd.razonSocial
            ORDER BY SUM(v.total) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getResultList();
        return rows.stream().map(r -> ReporteDtos.VentasPorVendedor.builder()
            .vendedorId((Long) r[0])
            .vendedorNombre((String) r[1])
            .cantidadVentas(((Number) r[2]).intValue())
            .totalNeto((BigDecimal) r[3])
            .utilidad((BigDecimal) r[4])
            .build()).toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.VentasPorCliente> ventasPorCliente(LocalDate desde, LocalDate hasta, int limit) {
        validarRango(desde, hasta);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT v.clienteId, p.identificacion, p.razonSocial,
                   COUNT(v), COALESCE(SUM(v.total), 0), MAX(v.fechaEmision)
            FROM VentaCab v
            JOIN Cliente c ON c.id = v.clienteId
            JOIN Persona p ON p.id = c.personaId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY v.clienteId, p.identificacion, p.razonSocial
            ORDER BY SUM(v.total) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .setMaxResults(limit)
            .getResultList();
        return rows.stream().map(r -> ReporteDtos.VentasPorCliente.builder()
            .clienteId((Long) r[0])
            .identificacion((String) r[1])
            .clienteNombre((String) r[2])
            .cantidadVentas(((Number) r[3]).intValue())
            .totalNeto((BigDecimal) r[4])
            .ultimaCompra((LocalDate) r[5])
            .build()).toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.VentasPorProducto> ventasPorProducto(LocalDate desde, LocalDate hasta, int limit) {
        validarRango(desde, hasta);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT d.productoId, p.codigo, p.nombre,
                   COALESCE(SUM(d.cantidad), 0),
                   COALESCE(SUM(d.subtotal), 0),
                   COALESCE(SUM(d.subtotal - (d.costoUnitario * d.cantidad)), 0)
            FROM VentaDet d
            JOIN VentaCab v ON v.id = d.ventaId
            JOIN Producto p ON p.id = d.productoId
            WHERE v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY d.productoId, p.codigo, p.nombre
            ORDER BY SUM(d.subtotal) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .setMaxResults(limit)
            .getResultList();
        return rows.stream().map(r -> {
            BigDecimal neto = (BigDecimal) r[4];
            BigDecimal util = (BigDecimal) r[5];
            BigDecimal mg = neto.signum() > 0
                ? util.multiply(CIEN).divide(neto, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            return ReporteDtos.VentasPorProducto.builder()
                .productoId((Long) r[0]).codigo((String) r[1]).nombre((String) r[2])
                .cantidadVendida((BigDecimal) r[3]).totalNeto(neto).utilidad(util).margenPct(mg)
                .build();
        }).toList();
    }

    // ============================================
    // COMPRAS
    // ============================================

    @Transactional(readOnly = true)
    public ReporteDtos.ResumenCompras resumenCompras(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        Object[] r = (Object[]) em.createQuery("""
            SELECT
              SUM(CASE WHEN c.estado = 'APLICADA' THEN 1 ELSE 0 END),
              SUM(CASE WHEN c.estado = 'ANULADA'  THEN 1 ELSE 0 END),
              COALESCE(SUM(CASE WHEN c.estado = 'APLICADA' THEN c.subtotal ELSE 0 END), 0),
              COALESCE(SUM(CASE WHEN c.estado = 'APLICADA' THEN c.iva ELSE 0 END), 0),
              COALESCE(SUM(CASE WHEN c.estado = 'APLICADA' THEN c.total ELSE 0 END), 0)
            FROM CompraCab c
            WHERE c.fechaEmision BETWEEN :desde AND :hasta
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .getSingleResult();
        return ReporteDtos.ResumenCompras.builder()
            .desde(desde).hasta(hasta)
            .cantidadCompras(((Number) r[0]).intValue())
            .comprasAnuladas(((Number) r[1]).intValue())
            .totalBruto((BigDecimal) r[2]).totalIva((BigDecimal) r[3]).totalNeto((BigDecimal) r[4])
            .build();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.ComprasPorProveedor> comprasPorProveedor(LocalDate desde, LocalDate hasta, int limit) {
        validarRango(desde, hasta);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT c.proveedorId, p.identificacion, p.razonSocial,
                   COUNT(c), COALESCE(SUM(c.total), 0), MAX(c.fechaEmision)
            FROM CompraCab c
            JOIN Proveedor pr ON pr.id = c.proveedorId
            JOIN Persona p ON p.id = pr.personaId
            WHERE c.estado = 'APLICADA' AND c.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY c.proveedorId, p.identificacion, p.razonSocial
            ORDER BY SUM(c.total) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .setMaxResults(limit)
            .getResultList();
        return rows.stream().map(r -> ReporteDtos.ComprasPorProveedor.builder()
            .proveedorId((Long) r[0]).identificacion((String) r[1]).proveedorNombre((String) r[2])
            .cantidadCompras(((Number) r[3]).intValue()).totalNeto((BigDecimal) r[4])
            .ultimaCompra((LocalDate) r[5])
            .build()).toList();
    }

    // ============================================
    // INVENTARIO
    // ============================================

    @Transactional(readOnly = true)
    public List<ReporteDtos.InventarioValorizado> inventarioValorizado() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT p.id, p.codigo, p.nombre,
                   m.nombre, c.nombre,
                   COALESCE(SUM(s.cantidad), 0), p.costoPromedio,
                   COALESCE(SUM(s.cantidad), 0) * p.costoPromedio,
                   p.precioMinorista
            FROM Producto p
            LEFT JOIN Stock s ON s.productoId = p.id
            LEFT JOIN MarcaProducto m ON m.id = p.marcaId
            LEFT JOIN CategoriaProducto c ON c.id = p.categoriaId
            WHERE p.activo = true
            GROUP BY p.id, p.codigo, p.nombre, m.nombre, c.nombre,
                     p.costoPromedio, p.precioMinorista
            HAVING COALESCE(SUM(s.cantidad), 0) > 0
            ORDER BY (COALESCE(SUM(s.cantidad), 0) * p.costoPromedio) DESC
            """)
            .getResultList();
        return rows.stream().map(r -> {
            BigDecimal costo = (BigDecimal) r[6];
            BigDecimal precio = (BigDecimal) r[8];
            BigDecimal margen = costo.signum() > 0
                ? precio.subtract(costo).multiply(CIEN).divide(costo, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            return ReporteDtos.InventarioValorizado.builder()
                .productoId((Long) r[0]).codigo((String) r[1]).nombre((String) r[2])
                .marca((String) r[3]).categoria((String) r[4])
                .stockTotal((BigDecimal) r[5]).costoPromedio(costo)
                .valorTotal((BigDecimal) r[7]).precioVenta(precio).margenPct(margen)
                .build();
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.RotacionProducto> rotacion(LocalDate desde, LocalDate hasta, int limit) {
        validarRango(desde, hasta);
        long dias = Math.max(1, ChronoUnit.DAYS.between(desde, hasta) + 1);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT p.id, p.codigo, p.nombre,
                   COALESCE((SELECT SUM(s.cantidad) FROM Stock s WHERE s.productoId = p.id), 0),
                   COALESCE(SUM(d.cantidad), 0)
            FROM Producto p
            LEFT JOIN VentaDet d ON d.productoId = p.id
            LEFT JOIN VentaCab v ON v.id = d.ventaId
              AND v.estado = 'EMITIDA' AND v.fechaEmision BETWEEN :desde AND :hasta
            WHERE p.activo = true
            GROUP BY p.id, p.codigo, p.nombre
            HAVING COALESCE(SUM(d.cantidad), 0) > 0
            ORDER BY COALESCE(SUM(d.cantidad), 0) DESC
            """)
            .setParameter("desde", desde).setParameter("hasta", hasta)
            .setMaxResults(limit)
            .getResultList();
        return rows.stream().map(r -> {
            BigDecimal stock = (BigDecimal) r[3];
            BigDecimal vendida = (BigDecimal) r[4];
            BigDecimal rot = stock.signum() > 0
                ? vendida.divide(stock, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            int diasInv = vendida.signum() > 0
                ? stock.multiply(BigDecimal.valueOf(dias)).divide(vendida, 0, RoundingMode.HALF_UP).intValue()
                : 0;
            return ReporteDtos.RotacionProducto.builder()
                .productoId((Long) r[0]).codigo((String) r[1]).nombre((String) r[2])
                .stockActual(stock).cantidadVendida(vendida).rotacion(rot).diasInventario(diasInv)
                .build();
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.ProductoSinMovimiento> productosSinMovimiento(int diasMin) {
        LocalDate corte = LocalDate.now().minusDays(diasMin);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT p.id, p.codigo, p.nombre,
                   COALESCE(SUM(s.cantidad), 0), p.costoPromedio,
                   MAX(s.fechaUltimoMovimiento)
            FROM Producto p
            LEFT JOIN Stock s ON s.productoId = p.id
            WHERE p.activo = true
            GROUP BY p.id, p.codigo, p.nombre, p.costoPromedio
            HAVING COALESCE(SUM(s.cantidad), 0) > 0
            ORDER BY MAX(s.fechaUltimoMovimiento) ASC NULLS FIRST
            """)
            .getResultList();
        List<ReporteDtos.ProductoSinMovimiento> resultado = new ArrayList<>();
        for (var r : rows) {
            BigDecimal stock = (BigDecimal) r[3];
            BigDecimal costo = (BigDecimal) r[4];
            java.time.OffsetDateTime ult = (java.time.OffsetDateTime) r[5];
            LocalDate ultDate = ult != null ? ult.toLocalDate() : null;
            int diasSin = ultDate != null
                ? (int) ChronoUnit.DAYS.between(ultDate, LocalDate.now())
                : 9999;
            if (diasSin < diasMin) continue;
            resultado.add(ReporteDtos.ProductoSinMovimiento.builder()
                .productoId((Long) r[0]).codigo((String) r[1]).nombre((String) r[2])
                .stockActual(stock).valorInmovilizado(stock.multiply(costo))
                .ultimoMovimiento(ultDate).diasSinMovimiento(diasSin)
                .build());
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.StockBajo> stockBajo() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery("""
            SELECT p.id, p.codigo, p.nombre, p.stockMinimo,
                   COALESCE(SUM(s.cantidad), 0)
            FROM Producto p
            LEFT JOIN Stock s ON s.productoId = p.id
            WHERE p.activo = true AND p.stockMinimo > 0
            GROUP BY p.id, p.codigo, p.nombre, p.stockMinimo
            HAVING COALESCE(SUM(s.cantidad), 0) <= p.stockMinimo
            ORDER BY (p.stockMinimo - COALESCE(SUM(s.cantidad), 0)) DESC
            """)
            .getResultList();
        return rows.stream().map(r -> {
            BigDecimal min = (BigDecimal) r[3];
            BigDecimal actual = (BigDecimal) r[4];
            return ReporteDtos.StockBajo.builder()
                .productoId((Long) r[0]).codigo((String) r[1]).nombre((String) r[2])
                .stockActual(actual).stockMinimo(min).faltante(min.subtract(actual))
                .build();
        }).toList();
    }

    // ============================================
    // FINANCIERO
    // ============================================

    @Transactional(readOnly = true)
    public List<ReporteDtos.AntiguedadCartera> antiguedadCxC() {
        return antiguedadCartera(true);
    }

    @Transactional(readOnly = true)
    public List<ReporteDtos.AntiguedadCartera> antiguedadCxP() {
        return antiguedadCartera(false);
    }

    private List<ReporteDtos.AntiguedadCartera> antiguedadCartera(boolean cxc) {
        LocalDate hoy = LocalDate.now();
        String entidad = cxc ? "CuentaCobrar" : "CuentaPagar";
        String fkEntidad = cxc ? "clienteId" : "proveedorId";
        String entidadTabla = cxc ? "Cliente" : "Proveedor";

        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createQuery(String.format("""
            SELECT c.%s, p.identificacion, p.razonSocial, c.fechaVencimiento, c.saldo
            FROM %s c
            JOIN %s e ON e.id = c.%s
            JOIN Persona p ON p.id = e.personaId
            WHERE c.saldo > 0 AND c.estado IN ('PENDIENTE', 'PARCIAL')
            ORDER BY p.razonSocial
            """, fkEntidad, entidad, entidadTabla, fkEntidad))
            .getResultList();

        java.util.Map<Long, ReporteDtos.AntiguedadCartera> map = new java.util.LinkedHashMap<>();
        for (var r : rows) {
            Long entidadId = (Long) r[0];
            String ident = (String) r[1];
            String nombre = (String) r[2];
            LocalDate venc = (LocalDate) r[3];
            BigDecimal saldo = (BigDecimal) r[4];

            int dias = venc != null ? (int) ChronoUnit.DAYS.between(venc, hoy) : 0;
            BigDecimal corr = BigDecimal.ZERO, h30 = BigDecimal.ZERO, h60 = BigDecimal.ZERO,
                       h90 = BigDecimal.ZERO, m90 = BigDecimal.ZERO;
            if (dias <= 0)       corr = saldo;
            else if (dias <= 30) h30 = saldo;
            else if (dias <= 60) h60 = saldo;
            else if (dias <= 90) h90 = saldo;
            else                 m90 = saldo;

            var existente = map.get(entidadId);
            if (existente == null) {
                map.put(entidadId, ReporteDtos.AntiguedadCartera.builder()
                    .entidadId(entidadId).identificacion(ident).nombre(nombre)
                    .corriente(corr).hasta30(h30).hasta60(h60).hasta90(h90).mas90(m90).total(saldo)
                    .build());
            } else {
                map.put(entidadId, ReporteDtos.AntiguedadCartera.builder()
                    .entidadId(entidadId).identificacion(ident).nombre(nombre)
                    .corriente(existente.corriente().add(corr))
                    .hasta30(existente.hasta30().add(h30))
                    .hasta60(existente.hasta60().add(h60))
                    .hasta90(existente.hasta90().add(h90))
                    .mas90(existente.mas90().add(m90))
                    .total(existente.total().add(saldo))
                    .build());
            }
        }
        return new ArrayList<>(map.values());
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) throw new BusinessException("Rango de fechas requerido");
        if (hasta.isBefore(desde)) throw new BusinessException("Fecha hasta no puede ser anterior a fecha desde");
        if (ChronoUnit.DAYS.between(desde, hasta) > 730) {
            throw new BusinessException("Rango maximo de 2 años");
        }
    }
}
