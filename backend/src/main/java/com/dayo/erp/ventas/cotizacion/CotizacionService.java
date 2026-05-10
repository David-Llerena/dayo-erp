package com.dayo.erp.ventas.cotizacion;

import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.maestros.cliente.ClienteRepository;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.maestros.vendedor.VendedorRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import com.dayo.erp.ventas.cotizacion.dto.CotizacionDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionCabRepository cabRepo;
    private final CotizacionDetRepository detRepo;
    private final ClienteRepository clienteRepo;
    private final VendedorRepository vendedorRepo;
    private final PersonaRepository personaRepo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<CotizacionDtos.Detalle> buscar(Long clienteId, String estado, int page, int size) {
        return cabRepo.buscar(clienteId, estado, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public CotizacionDtos.Detalle obtener(Long id) {
        return toDetalle(cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Cotizacion no encontrada")));
    }

    private CotizacionDtos.Detalle toDetalle(CotizacionCab c) {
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

        var lineas = detRepo.findByCotizacionId(c.getId()).stream().map(d -> {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            return CotizacionDtos.DetalleLinea.from(d,
                p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
        }).toList();

        return CotizacionDtos.Detalle.from(c, identif, cNombre, vNombre, bNombre, usuario, lineas);
    }

    @Transactional
    public CotizacionDtos.Detalle crear(CotizacionDtos.CrearRequest req) {
        if (!clienteRepo.existsById(req.clienteId())) throw BusinessException.notFound("Cliente no existe");
        if (!bodegaRepo.existsById(req.bodegaId())) throw BusinessException.notFound("Bodega no existe");

        long count = cabRepo.count();
        CotizacionCab c = CotizacionCab.builder()
            .numero(String.format("COT-%06d", count + 1))
            .clienteId(req.clienteId()).vendedorId(req.vendedorId()).bodegaId(req.bodegaId())
            .fecha(req.fecha() == null ? LocalDate.now() : req.fecha())
            .fechaValidez(req.fechaValidez())
            .observacion(req.observacion())
            .estado("VIGENTE")
            .usuarioId(obtenerUsuarioId())
            .build();
        c = cabRepo.save(c);

        BigDecimal subtotal = BigDecimal.ZERO, descuento = BigDecimal.ZERO;
        BigDecimal baseIva = BigDecimal.ZERO, baseNoIva = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;

        for (var l : req.detalles()) {
            if (!productoRepo.existsById(l.productoId())) {
                throw BusinessException.notFound("Producto " + l.productoId() + " no existe");
            }
            BigDecimal lineSub = l.cantidad().multiply(l.precioUnitario()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal descPorc = l.descuentoPorcentaje() == null ? BigDecimal.ZERO : l.descuentoPorcentaje();
            BigDecimal descValor = lineSub.multiply(descPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineNeto = lineSub.subtract(descValor);
            BigDecimal ivaPorc = l.ivaPorcentaje() == null ? BigDecimal.ZERO : l.ivaPorcentaje();
            BigDecimal lineIva = lineNeto.multiply(ivaPorc).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            CotizacionDet d = CotizacionDet.builder()
                .cotizacionId(c.getId()).productoId(l.productoId())
                .cantidad(l.cantidad()).precioUnitario(l.precioUnitario())
                .descuentoPorcentaje(descPorc).descuentoValor(descValor)
                .ivaTarifaId(l.ivaTarifaId()).ivaPorcentaje(ivaPorc)
                .subtotal(lineNeto).iva(lineIva).total(lineNeto.add(lineIva))
                .build();
            detRepo.save(d);

            subtotal = subtotal.add(lineSub);
            descuento = descuento.add(descValor);
            if (ivaPorc.signum() > 0) baseIva = baseIva.add(lineNeto);
            else baseNoIva = baseNoIva.add(lineNeto);
            iva = iva.add(lineIva);
        }

        c.setSubtotal(subtotal); c.setDescuento(descuento);
        c.setBaseIva(baseIva); c.setBaseNoIva(baseNoIva);
        c.setIva(iva); c.setTotal(baseIva.add(baseNoIva).add(iva));
        c = cabRepo.save(c);

        auditoria.registrar("CREAR", "COTIZACION", String.valueOf(c.getId()),
            "Cotizacion creada: " + c.getNumero());
        return toDetalle(c);
    }

    @Transactional
    public CotizacionDtos.Detalle anular(Long id) {
        CotizacionCab c = cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Cotizacion no encontrada"));
        if ("CONVERTIDA".equals(c.getEstado())) {
            throw new BusinessException("No se puede anular una cotizacion ya convertida en venta");
        }
        c.setEstado("ANULADA");
        cabRepo.save(c);
        auditoria.registrar("ANULAR", "COTIZACION", String.valueOf(id), "Cotizacion anulada: " + c.getNumero());
        return toDetalle(c);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
