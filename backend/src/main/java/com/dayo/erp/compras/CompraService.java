package com.dayo.erp.compras;

import com.dayo.erp.compras.dto.CompraDtos;
import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.financiero.cxp.CuentaPagar;
import com.dayo.erp.financiero.cxp.CuentaPagarRepository;
import com.dayo.erp.inventario.InventarioService;
import com.dayo.erp.inventario.InventarioService.TipoMovimiento;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.maestros.proveedor.Proveedor;
import com.dayo.erp.maestros.proveedor.ProveedorRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class CompraService {

    private final CompraCabRepository cabRepo;
    private final CompraDetRepository detRepo;
    private final ProveedorRepository proveedorRepo;
    private final PersonaRepository personaRepo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;
    private final UsuarioRepository usuarioRepo;
    private final InventarioService inventarioService;
    private final CuentaPagarRepository cxpRepo;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<CompraDtos.Detalle> buscar(Long proveedorId, String estado, Long bodegaId,
                                             int page, int size) {
        return cabRepo.buscar(proveedorId, estado, bodegaId, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public CompraDtos.Detalle obtener(Long id) {
        return toDetalle(cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Compra no encontrada")));
    }

    private CompraDtos.Detalle toDetalle(CompraCab c) {
        Proveedor pr = proveedorRepo.findById(c.getProveedorId()).orElse(null);
        String ruc = "?", nombre = "?";
        if (pr != null) {
            var persona = personaRepo.findById(pr.getPersonaId()).orElse(null);
            if (persona != null) {
                ruc = persona.getIdentificacion();
                nombre = persona.getRazonSocial();
            }
        }
        String bodega = bodegaRepo.findById(c.getBodegaId()).map(b -> b.getNombre()).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");

        var lineas = detRepo.findByCompraId(c.getId()).stream().map(d -> {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            return CompraDtos.DetalleLinea.from(d,
                p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
        }).toList();

        return CompraDtos.Detalle.from(c, ruc, nombre, bodega, usuario, lineas);
    }

    /**
     * Crea una compra en estado BORRADOR. No afecta inventario ni CxP todavia.
     * El borrador se puede editar o eliminar; al "aplicar" es cuando se generan los efectos.
     */
    @Transactional
    public CompraDtos.Detalle crear(CompraDtos.CrearRequest req) {
        if (!proveedorRepo.existsById(req.proveedorId())) {
            throw BusinessException.notFound("Proveedor no existe");
        }
        if (!bodegaRepo.existsById(req.bodegaId())) {
            throw BusinessException.notFound("Bodega no existe");
        }

        long count = cabRepo.count();
        CompraCab c = CompraCab.builder()
            .numero(String.format("COM-%06d", count + 1))
            .proveedorId(req.proveedorId())
            .bodegaId(req.bodegaId())
            .tipoDocumento(req.tipoDocumento())
            .serieDocumento(req.serieDocumento())
            .numeroDocumento(req.numeroDocumento())
            .fechaEmision(req.fechaEmision())
            .fechaRecepcion(req.fechaRecepcion() == null ? LocalDate.now() : req.fechaRecepcion())
            .autorizacionSri(req.autorizacionSri())
            .formaPago(req.formaPago())
            .plazoDias(req.plazoDias() == null ? 0 : req.plazoDias())
            .observacion(req.observacion())
            .estado("BORRADOR")
            .usuarioId(obtenerUsuarioId())
            .build();
        if ("CREDITO".equals(req.formaPago()) && c.getPlazoDias() > 0) {
            c.setFechaVencimiento(req.fechaEmision().plusDays(c.getPlazoDias()));
        }
        c = cabRepo.save(c);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuento = BigDecimal.ZERO;
        BigDecimal baseIva = BigDecimal.ZERO;
        BigDecimal baseNoIva = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;

        for (var l : req.detalles()) {
            if (!productoRepo.existsById(l.productoId())) {
                throw BusinessException.notFound("Producto " + l.productoId() + " no existe");
            }
            BigDecimal lineSubtotal = l.cantidad().multiply(l.costoUnitario())
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal descPorc = l.descuentoPorcentaje() == null ? BigDecimal.ZERO : l.descuentoPorcentaje();
            BigDecimal descValor = lineSubtotal.multiply(descPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineNeto = lineSubtotal.subtract(descValor);
            BigDecimal ivaPorc = l.ivaPorcentaje() == null ? BigDecimal.ZERO : l.ivaPorcentaje();
            BigDecimal lineIva = lineNeto.multiply(ivaPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineNeto.add(lineIva);

            CompraDet d = CompraDet.builder()
                .compraId(c.getId()).productoId(l.productoId())
                .cantidad(l.cantidad()).costoUnitario(l.costoUnitario())
                .descuentoPorcentaje(descPorc).descuentoValor(descValor)
                .ivaTarifaId(l.ivaTarifaId()).ivaPorcentaje(ivaPorc)
                .subtotal(lineNeto).iva(lineIva).total(lineTotal)
                .build();
            detRepo.save(d);

            subtotal = subtotal.add(lineSubtotal);
            descuento = descuento.add(descValor);
            if (ivaPorc.signum() > 0) baseIva = baseIva.add(lineNeto);
            else baseNoIva = baseNoIva.add(lineNeto);
            iva = iva.add(lineIva);
        }

        c.setSubtotal(subtotal);
        c.setDescuento(descuento);
        c.setBaseIva(baseIva);
        c.setBaseNoIva(baseNoIva);
        c.setIva(iva);
        c.setTotal(baseIva.add(baseNoIva).add(iva));
        c = cabRepo.save(c);

        auditoria.registrar("CREAR", "COMPRA", String.valueOf(c.getId()),
            "Compra creada (borrador): " + c.getNumero());
        return toDetalle(c);
    }

    /**
     * Aplica la compra:
     * 1. Genera ingresos al inventario (kardex) por cada linea
     * 2. Actualiza costo promedio del producto en cada bodega
     * 3. Si es a credito, crea la cuenta por pagar
     */
    @Transactional
    public CompraDtos.Detalle aplicar(Long compraId) {
        CompraCab c = cabRepo.findById(compraId)
            .orElseThrow(() -> BusinessException.notFound("Compra no encontrada"));
        if (!"BORRADOR".equals(c.getEstado())) {
            throw new BusinessException("Solo se pueden aplicar compras en estado BORRADOR");
        }

        var lineas = detRepo.findByCompraId(compraId);
        if (lineas.isEmpty()) {
            throw new BusinessException("La compra no tiene productos");
        }

        // 1. Generar ingreso al inventario por cada linea
        for (var d : lineas) {
            // El costo unitario para el kardex es el neto despues de descuento (sin IVA)
            BigDecimal costoNeto = d.getCantidad().signum() > 0
                ? d.getSubtotal().divide(d.getCantidad(), 4, RoundingMode.HALF_UP)
                : d.getCostoUnitario();
            inventarioService.aplicarMovimiento(
                d.getProductoId(), c.getBodegaId(), TipoMovimiento.INGRESO,
                d.getCantidad(), costoNeto,
                "COMPRA", c.getId(), c.getNumero(),
                "Ingreso por compra", false);
        }

        // 2. Si es a credito, generar CxP
        if ("CREDITO".equals(c.getFormaPago())) {
            String numDoc = c.getSerieDocumento() != null && c.getNumeroDocumento() != null
                ? c.getSerieDocumento() + "-" + c.getNumeroDocumento()
                : c.getNumero();
            CuentaPagar cxp = CuentaPagar.builder()
                .proveedorId(c.getProveedorId())
                .documentoTipo("COMPRA").documentoId(c.getId())
                .documentoNumero(numDoc)
                .fechaEmision(c.getFechaEmision())
                .fechaVencimiento(c.getFechaVencimiento() == null
                    ? c.getFechaEmision().plusDays(c.getPlazoDias())
                    : c.getFechaVencimiento())
                .montoTotal(c.getTotal())
                .saldo(c.getTotal())
                .estado("PENDIENTE")
                .build();
            cxpRepo.save(cxp);
        }

        c.setEstado("APLICADA");
        c.setFechaAplicacion(OffsetDateTime.now());
        c = cabRepo.save(c);

        // Asiento contable automatico (Fase 10)
        contabilizacionService.contabilizarCompra(
            c.getId(), c.getNumero(), c.getFechaEmision(),
            c.getBaseIva().add(c.getBaseNoIva()), c.getIva(), c.getTotal(),
            c.getFormaPago(), c.getProveedorId());

        auditoria.registrar("APLICAR", "COMPRA", String.valueOf(c.getId()),
            "Compra aplicada: " + c.getNumero() + " - Total $" + c.getTotal());
        return toDetalle(c);
    }

    /**
     * Anula una compra. Si esta APLICADA, reversa los ingresos de inventario y la CxP.
     */
    @Transactional
    public CompraDtos.Detalle anular(Long compraId, String motivo) {
        CompraCab c = cabRepo.findById(compraId)
            .orElseThrow(() -> BusinessException.notFound("Compra no encontrada"));
        if ("ANULADA".equals(c.getEstado())) {
            throw new BusinessException("La compra ya esta anulada");
        }

        if ("APLICADA".equals(c.getEstado())) {
            // Reversar inventario - generar egreso por cada linea
            var lineas = detRepo.findByCompraId(compraId);
            for (var d : lineas) {
                BigDecimal costoNeto = d.getCantidad().signum() > 0
                    ? d.getSubtotal().divide(d.getCantidad(), 4, RoundingMode.HALF_UP)
                    : d.getCostoUnitario();
                inventarioService.aplicarMovimiento(
                    d.getProductoId(), c.getBodegaId(), TipoMovimiento.EGRESO,
                    d.getCantidad(), costoNeto,
                    "COMPRA_ANUL", c.getId(), c.getNumero(),
                    "Anulacion de compra: " + motivo, true);
            }

            // Reversar CxP si fue a credito
            if ("CREDITO".equals(c.getFormaPago())) {
                cxpRepo.findByDocumentoTipoAndDocumentoId("COMPRA", c.getId())
                    .ifPresent(cxp -> {
                        if (cxp.getMontoPagado().signum() > 0) {
                            throw new BusinessException(
                                "No se puede anular: la CxP ya tiene pagos registrados. Reverse los pagos primero.");
                        }
                        cxp.setEstado("ANULADA");
                        cxpRepo.save(cxp);
                    });
            }
        }

        c.setEstado("ANULADA");
        c.setFechaAnulacion(OffsetDateTime.now());
        c.setMotivoAnulacion(motivo);
        c = cabRepo.save(c);

        // Anular asiento contable asociado (Fase 10)
        contabilizacionService.anularAsientoDocumento("COMPRA", c.getId(),
            "Anulacion compra " + c.getNumero() + ": " + motivo);

        auditoria.registrar("ANULAR", "COMPRA", String.valueOf(c.getId()),
            "Compra anulada: " + c.getNumero() + ". Motivo: " + motivo);
        return toDetalle(c);
    }

    @Transactional
    public void eliminarBorrador(Long compraId) {
        CompraCab c = cabRepo.findById(compraId)
            .orElseThrow(() -> BusinessException.notFound("Compra no encontrada"));
        if (!"BORRADOR".equals(c.getEstado())) {
            throw new BusinessException("Solo se pueden eliminar compras en BORRADOR");
        }
        detRepo.deleteByCompraId(compraId);
        cabRepo.delete(c);
        auditoria.registrar("ELIMINAR", "COMPRA", String.valueOf(compraId),
            "Borrador de compra eliminado: " + c.getNumero());
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
