package com.dayo.erp.ventas.notacredito;

import com.dayo.erp.financiero.cxc.CuentaCobrar;
import com.dayo.erp.financiero.cxc.CuentaCobrarRepository;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.inventario.InventarioService;
import com.dayo.erp.inventario.InventarioService.TipoMovimiento;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import com.dayo.erp.ventas.notacredito.dto.NotaCreditoDtos;
import com.dayo.erp.ventas.venta.VentaCab;
import com.dayo.erp.ventas.venta.VentaCabRepository;
import com.dayo.erp.ventas.venta.VentaDet;
import com.dayo.erp.ventas.venta.VentaDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotaCreditoService {

    private final NotaCreditoCabRepository cabRepo;
    private final NotaCreditoDetRepository detRepo;
    private final VentaCabRepository ventaRepo;
    private final VentaDetRepository ventaDetRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final InventarioService inventarioService;
    private final CuentaCobrarRepository cxcRepo;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<NotaCreditoDtos.Detalle> listarPorVenta(Long ventaId) {
        return cabRepo.findByVentaIdOrderByFechaDesc(ventaId).stream().map(this::toDetalle).toList();
    }

    @Transactional(readOnly = true)
    public NotaCreditoDtos.Detalle obtener(Long id) {
        return toDetalle(cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Nota de credito no encontrada")));
    }

    private NotaCreditoDtos.Detalle toDetalle(NotaCreditoCab c) {
        String ventaNumero = ventaRepo.findById(c.getVentaId()).map(VentaCab::getNumero).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        var lineas = detRepo.findByNotaCreditoId(c.getId()).stream().map(d -> {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            return NotaCreditoDtos.DetalleLinea.from(d,
                p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
        }).toList();
        return NotaCreditoDtos.Detalle.from(c, ventaNumero, usuario, lineas);
    }

    /**
     * Emite una nota de credito sobre una venta:
     * - Valida que las cantidades a devolver no excedan lo no devuelto
     * - Si devuelve a inventario: genera kardex INGRESO
     * - Actualiza cantidad_devuelta en venta_det
     * - Si la venta tenia CxC, reduce el saldo (la NC compensa la deuda)
     * - Si la venta era contado, queda pendiente de devolucion en efectivo (registrar manual)
     * - Si todas las lineas son devueltas totalmente, marca venta como DEVUELTA
     */
    @Transactional
    public NotaCreditoDtos.Detalle crear(NotaCreditoDtos.CrearRequest req) {
        VentaCab v = ventaRepo.findById(req.ventaId())
            .orElseThrow(() -> BusinessException.notFound("Venta no encontrada"));
        if ("ANULADA".equals(v.getEstado())) {
            throw new BusinessException("No se pueden emitir notas de credito sobre ventas anuladas");
        }

        Long usuarioId = obtenerUsuarioId();
        long count = cabRepo.count();
        NotaCreditoCab nc = NotaCreditoCab.builder()
            .numero(String.format("NC-%06d", count + 1))
            .ventaId(req.ventaId())
            .motivo(req.motivo())
            .devuelveAInventario(req.devuelveAInventario())
            .estado("EMITIDA")
            .usuarioId(usuarioId)
            .build();
        nc = cabRepo.save(nc);

        BigDecimal subtotal = BigDecimal.ZERO, iva = BigDecimal.ZERO;
        BigDecimal costoTotal = BigDecimal.ZERO;
        var lineasOrig = ventaDetRepo.findByVentaId(req.ventaId());

        for (var l : req.detalles()) {
            VentaDet vd = lineasOrig.stream().filter(x -> x.getId().equals(l.ventaDetId())).findFirst()
                .orElseThrow(() -> BusinessException.notFound("Linea de venta no encontrada: " + l.ventaDetId()));

            BigDecimal disponible = vd.getCantidad().subtract(vd.getCantidadDevuelta());
            if (l.cantidad().compareTo(disponible) > 0) {
                throw new BusinessException(String.format(
                    "La cantidad a devolver (%s) excede lo disponible (%s) para el producto",
                    l.cantidad(), disponible));
            }

            // Calcular monto proporcional sobre la linea original
            BigDecimal precioUnit = vd.getPrecioUnitario();
            BigDecimal lineSub = l.cantidad().multiply(precioUnit).setScale(2, RoundingMode.HALF_UP);
            // Aplicar el mismo descuento porcentual que la venta original
            BigDecimal descPorc = vd.getDescuentoPorcentaje();
            BigDecimal lineNeto = lineSub.multiply(BigDecimal.valueOf(100).subtract(descPorc))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal ivaPorc = vd.getIvaPorcentaje();
            BigDecimal lineIva = lineNeto.multiply(ivaPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            NotaCreditoDet d = NotaCreditoDet.builder()
                .notaCreditoId(nc.getId()).ventaDetId(vd.getId())
                .productoId(vd.getProductoId())
                .cantidad(l.cantidad()).precioUnitario(precioUnit)
                .ivaPorcentaje(ivaPorc)
                .subtotal(lineNeto).iva(lineIva).total(lineNeto.add(lineIva))
                .build();
            detRepo.save(d);

            // Actualizar cantidad devuelta en la venta original
            vd.setCantidadDevuelta(vd.getCantidadDevuelta().add(l.cantidad()));
            ventaDetRepo.save(vd);

            // Reingreso a inventario si corresponde
            if (Boolean.TRUE.equals(req.devuelveAInventario())) {
                inventarioService.aplicarMovimiento(
                    vd.getProductoId(), v.getBodegaId(), TipoMovimiento.INGRESO,
                    l.cantidad(), vd.getCostoUnitario(),
                    "NOTA_CREDITO", nc.getId(), nc.getNumero(),
                    "Devolucion por nota de credito: " + req.motivo(), false);
            }

            subtotal = subtotal.add(lineNeto);
            iva = iva.add(lineIva);
            if (Boolean.TRUE.equals(req.devuelveAInventario())) {
                costoTotal = costoTotal.add(vd.getCostoUnitario().multiply(l.cantidad()));
            }
        }

        BigDecimal total = subtotal.add(iva);
        nc.setSubtotal(subtotal); nc.setIva(iva); nc.setTotal(total);
        nc = cabRepo.save(nc);

        // Reducir CxC si existe (la nota de credito compensa la deuda)
        cxcRepo.findByDocumentoTipoAndDocumentoId("VENTA", v.getId()).ifPresent(cxc -> {
            BigDecimal montoCompensar = total.min(cxc.getSaldo());
            if (montoCompensar.signum() > 0) {
                cxc.setMontoCobrado(cxc.getMontoCobrado().add(montoCompensar));
                cxc.setSaldo(cxc.getMontoTotal().subtract(cxc.getMontoCobrado()));
                if (cxc.getSaldo().compareTo(BigDecimal.ZERO) <= 0) cxc.setEstado("COBRADA");
                else cxc.setEstado("PARCIAL");
                cxcRepo.save(cxc);
            }
        });

        // Si todas las lineas estan totalmente devueltas, marcar venta como DEVUELTA
        boolean todoDevuelto = ventaDetRepo.findByVentaId(v.getId()).stream()
            .allMatch(d -> d.getCantidadDevuelta().compareTo(d.getCantidad()) >= 0);
        if (todoDevuelto && !"DEVUELTA".equals(v.getEstado())) {
            v.setEstado("DEVUELTA");
            ventaRepo.save(v);
        }

        auditoria.registrar("EMITIR", "NOTA_CREDITO", String.valueOf(nc.getId()),
            "NC " + nc.getNumero() + " sobre venta " + v.getNumero() + " - $" + total);

        // Asiento contable automatico (Fase 10)
        boolean compensaCxC = "CREDITO".equals(v.getFormaPago());
        contabilizacionService.contabilizarNotaCredito(
            nc.getId(), nc.getNumero(), nc.getFecha(),
            subtotal, iva, total, costoTotal,
            v.getClienteId(), compensaCxC,
            Boolean.TRUE.equals(req.devuelveAInventario()));

        return toDetalle(nc);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
