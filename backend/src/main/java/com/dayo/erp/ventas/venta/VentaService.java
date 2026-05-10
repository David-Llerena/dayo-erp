package com.dayo.erp.ventas.venta;

import com.dayo.erp.caja.AperturaCaja;
import com.dayo.erp.caja.AperturaCajaRepository;
import com.dayo.erp.caja.CajaService;
import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.financiero.cxc.CuentaCobrar;
import com.dayo.erp.financiero.cxc.CuentaCobrarRepository;
import com.dayo.erp.inventario.InventarioService;
import com.dayo.erp.inventario.InventarioService.TipoMovimiento;
import com.dayo.erp.maestros.cliente.ClienteRepository;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.maestros.vendedor.VendedorRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import com.dayo.erp.ventas.cotizacion.CotizacionCab;
import com.dayo.erp.ventas.cotizacion.CotizacionCabRepository;
import com.dayo.erp.ventas.venta.dto.VentaDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaCabRepository cabRepo;
    private final VentaDetRepository detRepo;
    private final VentaPagoRepository pagoRepo;
    private final ClienteRepository clienteRepo;
    private final VendedorRepository vendedorRepo;
    private final PersonaRepository personaRepo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;
    private final UsuarioRepository usuarioRepo;
    private final InventarioService inventarioService;
    private final CajaService cajaService;
    private final AperturaCajaRepository aperturaRepo;
    private final CuentaCobrarRepository cxcRepo;
    private final CotizacionCabRepository cotizacionRepo;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<VentaDtos.Detalle> buscar(Long clienteId, String estado, Long aperturaCajaId,
                                            int page, int size) {
        return cabRepo.buscar(clienteId, estado, aperturaCajaId, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public VentaDtos.Detalle obtener(Long id) {
        return toDetalle(cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Venta no encontrada")));
    }

    private VentaDtos.Detalle toDetalle(VentaCab c) {
        var cliente = clienteRepo.findById(c.getClienteId()).orElse(null);
        String identif = "?", cNombre = "?";
        if (cliente != null) {
            var p = personaRepo.findById(cliente.getPersonaId()).orElse(null);
            if (p != null) { identif = p.getIdentificacion(); cNombre = p.getRazonSocial(); }
        }
        String vNombre = null;
        if (c.getVendedorId() != null) {
            var v = vendedorRepo.findById(c.getVendedorId()).orElse(null);
            if (v != null) {
                var p = personaRepo.findById(v.getPersonaId()).orElse(null);
                if (p != null) vNombre = p.getRazonSocial();
            }
        }
        String bNombre = bodegaRepo.findById(c.getBodegaId()).map(b -> b.getNombre()).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");

        var lineas = detRepo.findByVentaId(c.getId()).stream().map(d -> {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            return VentaDtos.DetalleLinea.from(d,
                p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
        }).toList();
        var pagos = pagoRepo.findByVentaId(c.getId()).stream()
            .map(VentaDtos.PagoLinea::from).toList();

        return VentaDtos.Detalle.from(c, identif, cNombre, vNombre, bNombre, usuario, lineas, pagos);
    }

    /**
     * Emite una venta. Una vez emitida, no se puede editar (solo anular o nota de credito).
     * - Valida stock
     * - Genera kardex EGRESO por cada linea
     * - Si es contado, registra los pagos en caja y marca total_pagado
     * - Si es a credito, genera CxC
     * - Si la venta sale de una caja abierta, se enlaza
     */
    @Transactional
    public VentaDtos.Detalle emitir(VentaDtos.CrearRequest req, Authentication auth) {
        if (!clienteRepo.existsById(req.clienteId())) throw BusinessException.notFound("Cliente no existe");
        if (req.vendedorId() != null) {
            var vendedor = vendedorRepo.findById(req.vendedorId())
                .orElseThrow(() -> BusinessException.notFound("Vendedor no existe"));
            if (!Boolean.TRUE.equals(vendedor.getActivo())) {
                throw new BusinessException("El vendedor no esta activo. Solo vendedores activos pueden facturar.");
            }
        }
        if (!bodegaRepo.existsById(req.bodegaId())) throw BusinessException.notFound("Bodega no existe");

        Long usuarioId = obtenerUsuarioId();
        boolean permitirNegativo = auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> "PERM_STOCK_NEGATIVO_PERMITIR".equals(a.getAuthority()));

        // Si tiene caja abierta y es venta al contado, la venta se enlaza
        AperturaCaja apertura = aperturaRepo.findByUsuarioIdAndEstado(usuarioId, "ABIERTA").orElse(null);

        long count = cabRepo.count();
        VentaCab v = VentaCab.builder()
            .numero(String.format("VEN-%06d", count + 1))
            .clienteId(req.clienteId()).vendedorId(req.vendedorId()).bodegaId(req.bodegaId())
            .aperturaCajaId(apertura != null ? apertura.getId() : null)
            .tipoComprobante(req.tipoComprobante())
            .serieDocumento(req.serieDocumento()).numeroDocumento(req.numeroDocumento())
            .fechaEmision(req.fechaEmision() == null ? LocalDate.now() : req.fechaEmision())
            .formaPago(req.formaPago())
            .plazoDias(req.plazoDias() == null ? 0 : req.plazoDias())
            .observacion(req.observacion())
            .estado("EMITIDA")
            .usuarioId(usuarioId)
            .build();
        if ("CREDITO".equals(req.formaPago()) && v.getPlazoDias() > 0) {
            v.setFechaVencimiento(v.getFechaEmision().plusDays(v.getPlazoDias()));
        }
        v = cabRepo.save(v);

        BigDecimal subtotal = BigDecimal.ZERO, descuento = BigDecimal.ZERO;
        BigDecimal baseIva = BigDecimal.ZERO, baseNoIva = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;
        BigDecimal costoTotal = BigDecimal.ZERO;

        // 1. Crear lineas y validar productos
        for (var l : req.detalles()) {
            Producto p = productoRepo.findById(l.productoId())
                .orElseThrow(() -> BusinessException.notFound("Producto " + l.productoId() + " no existe"));

            BigDecimal lineSubtotal = l.cantidad().multiply(l.precioUnitario())
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal descPorc = l.descuentoPorcentaje() == null ? BigDecimal.ZERO : l.descuentoPorcentaje();
            BigDecimal descValor = lineSubtotal.multiply(descPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineNeto = lineSubtotal.subtract(descValor);
            BigDecimal ivaPorc = l.ivaPorcentaje() == null ? BigDecimal.ZERO : l.ivaPorcentaje();
            BigDecimal lineIva = lineNeto.multiply(ivaPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineNeto.add(lineIva);

            // Costo: usar costo promedio actual del producto
            BigDecimal costo = p.getCostoPromedio() == null ? BigDecimal.ZERO : p.getCostoPromedio();

            VentaDet d = VentaDet.builder()
                .ventaId(v.getId()).productoId(l.productoId())
                .cantidad(l.cantidad()).precioUnitario(l.precioUnitario()).costoUnitario(costo)
                .descuentoPorcentaje(descPorc).descuentoValor(descValor)
                .ivaTarifaId(l.ivaTarifaId()).ivaPorcentaje(ivaPorc)
                .subtotal(lineNeto).iva(lineIva).total(lineTotal)
                .build();
            detRepo.save(d);

            // 2. Generar EGRESO en kardex (valida stock, lock pesimista interno)
            inventarioService.aplicarMovimiento(
                l.productoId(), v.getBodegaId(), TipoMovimiento.EGRESO,
                l.cantidad(), costo,
                "VENTA", v.getId(), v.getNumero(),
                "Egreso por venta", permitirNegativo);

            subtotal = subtotal.add(lineSubtotal);
            descuento = descuento.add(descValor);
            if (ivaPorc.signum() > 0) baseIva = baseIva.add(lineNeto);
            else baseNoIva = baseNoIva.add(lineNeto);
            iva = iva.add(lineIva);
            costoTotal = costoTotal.add(costo.multiply(l.cantidad()).setScale(2, RoundingMode.HALF_UP));
        }

        BigDecimal total = baseIva.add(baseNoIva).add(iva);
        v.setSubtotal(subtotal); v.setDescuento(descuento);
        v.setBaseIva(baseIva); v.setBaseNoIva(baseNoIva);
        v.setIva(iva); v.setTotal(total);

        // 3. Procesar pagos
        BigDecimal totalPagado = BigDecimal.ZERO;
        if (req.pagos() != null && !req.pagos().isEmpty()) {
            for (var p : req.pagos()) {
                VentaPago vp = VentaPago.builder()
                    .ventaId(v.getId()).formaPago(p.formaPago()).monto(p.monto()).referencia(p.referencia())
                    .build();
                pagoRepo.save(vp);
                if (!"CREDITO".equals(p.formaPago())) {
                    totalPagado = totalPagado.add(p.monto());
                    // Registrar en caja si esta abierta
                    if (apertura != null) {
                        cajaService.registrarMovimientoVentaOCobro(
                            apertura.getId(), "VENTA", p.monto(), p.formaPago(),
                            "Venta " + v.getNumero(), "VENTA", v.getId(), v.getNumero());
                    }
                }
            }
        } else if ("CONTADO".equals(req.formaPago())) {
            // Si no se especificaron pagos pero es contado, asumir pago en efectivo
            VentaPago vp = VentaPago.builder()
                .ventaId(v.getId()).formaPago("EFECTIVO").monto(total)
                .build();
            pagoRepo.save(vp);
            totalPagado = total;
            if (apertura != null) {
                cajaService.registrarMovimientoVentaOCobro(
                    apertura.getId(), "VENTA", total, "EFECTIVO",
                    "Venta " + v.getNumero(), "VENTA", v.getId(), v.getNumero());
            }
        }
        v.setTotalPagado(totalPagado);

        // 4. Si la diferencia es a credito, generar CxC
        BigDecimal porCobrar = total.subtract(totalPagado);
        if (porCobrar.signum() > 0) {
            String numDoc = v.getSerieDocumento() != null && v.getNumeroDocumento() != null
                ? v.getSerieDocumento() + "-" + v.getNumeroDocumento()
                : v.getNumero();
            LocalDate venc = v.getFechaVencimiento() == null
                ? v.getFechaEmision().plusDays(v.getPlazoDias() == null ? 0 : v.getPlazoDias())
                : v.getFechaVencimiento();
            CuentaCobrar cxc = CuentaCobrar.builder()
                .clienteId(v.getClienteId())
                .documentoTipo("VENTA").documentoId(v.getId()).documentoNumero(numDoc)
                .fechaEmision(v.getFechaEmision()).fechaVencimiento(venc)
                .montoTotal(porCobrar).saldo(porCobrar)
                .estado("PENDIENTE")
                .build();
            cxcRepo.save(cxc);
        }

        v = cabRepo.save(v);

        // 5. Si viene de una cotizacion, marcarla como CONVERTIDA
        if (req.cotizacionId() != null) {
            CotizacionCab cot = cotizacionRepo.findById(req.cotizacionId()).orElse(null);
            if (cot != null && "VIGENTE".equals(cot.getEstado())) {
                cot.setEstado("CONVERTIDA");
                cot.setVentaId(v.getId());
                cotizacionRepo.save(cot);
            }
        }

        auditoria.registrar("EMITIR", "VENTA", String.valueOf(v.getId()),
            "Venta emitida: " + v.getNumero() + " - Total $" + total + " - " + v.getFormaPago());

        // Asiento contable automatico (Fase 10)
        contabilizacionService.contabilizarVenta(
            v.getId(), v.getNumero(), v.getFechaEmision(),
            baseIva.add(baseNoIva), iva, total,
            costoTotal, v.getFormaPago(), v.getClienteId());

        return toDetalle(v);
    }

    /**
     * Anula una venta. Reversa kardex (INGRESO), CxC, y movimiento de caja si aplica.
     */
    @Transactional
    public VentaDtos.Detalle anular(Long ventaId, String motivo) {
        VentaCab v = cabRepo.findById(ventaId)
            .orElseThrow(() -> BusinessException.notFound("Venta no encontrada"));
        if ("ANULADA".equals(v.getEstado())) {
            throw new BusinessException("La venta ya esta anulada");
        }
        if ("DEVUELTA".equals(v.getEstado())) {
            throw new BusinessException("La venta tiene devoluciones registradas. Use notas de credito.");
        }

        // 1. Reversar kardex
        for (var d : detRepo.findByVentaId(ventaId)) {
            inventarioService.aplicarMovimiento(
                d.getProductoId(), v.getBodegaId(), TipoMovimiento.INGRESO,
                d.getCantidad(), d.getCostoUnitario(),
                "VENTA_ANUL", v.getId(), v.getNumero(),
                "Anulacion de venta: " + motivo, false);
        }

        // 2. Reversar CxC si hay y no tiene cobros
        cxcRepo.findByDocumentoTipoAndDocumentoId("VENTA", ventaId).ifPresent(cxc -> {
            if (cxc.getMontoCobrado().signum() > 0) {
                throw new BusinessException(
                    "No se puede anular: la CxC ya tiene cobros registrados. Reverse los cobros primero.");
            }
            cxc.setEstado("ANULADA");
            cxcRepo.save(cxc);
        });

        // 3. Reversar movimientos de caja si aplica (registrar EGRESO compensatorio)
        if (v.getAperturaCajaId() != null && v.getTotalPagado().signum() > 0) {
            AperturaCaja a = aperturaRepo.findById(v.getAperturaCajaId()).orElse(null);
            if (a != null && "ABIERTA".equals(a.getEstado())) {
                for (var p : pagoRepo.findByVentaId(ventaId)) {
                    if (!"CREDITO".equals(p.getFormaPago())) {
                        cajaService.registrarMovimientoVentaOCobro(
                            a.getId(), "EGRESO", p.getMonto(), p.getFormaPago(),
                            "Anulacion venta " + v.getNumero(),
                            "VENTA_ANUL", v.getId(), v.getNumero());
                    }
                }
            }
        }

        v.setEstado("ANULADA");
        v.setFechaAnulacion(OffsetDateTime.now());
        v.setMotivoAnulacion(motivo);
        cabRepo.save(v);

        // Anular asiento contable asociado (Fase 10)
        contabilizacionService.anularAsientoDocumento("VENTA", v.getId(),
            "Anulacion venta " + v.getNumero() + ": " + motivo);

        auditoria.registrar("ANULAR", "VENTA", String.valueOf(ventaId),
            "Venta anulada: " + v.getNumero() + ". Motivo: " + motivo);
        return toDetalle(v);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
