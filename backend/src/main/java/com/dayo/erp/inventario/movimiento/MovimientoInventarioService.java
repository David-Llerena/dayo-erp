package com.dayo.erp.inventario.movimiento;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.inventario.InventarioService;
import com.dayo.erp.inventario.InventarioService.TipoMovimiento;
import com.dayo.erp.inventario.movimiento.dto.MovimientoDtos;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoInventarioService {

    private final MovimientoInventarioCabRepository cabRepo;
    private final MovimientoInventarioDetRepository detRepo;
    private final InventarioService inventarioService;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<MovimientoDtos.MovimientoDetalle> buscar(String tipo, String estado, Long bodegaId,
                                                          int page, int size) {
        return cabRepo.buscar(tipo, estado, bodegaId, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public MovimientoDtos.MovimientoDetalle obtener(Long id) {
        return toDetalle(cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Movimiento no encontrado")));
    }

    private MovimientoDtos.MovimientoDetalle toDetalle(MovimientoInventarioCab c) {
        String origen = c.getBodegaOrigenId() != null
            ? bodegaRepo.findById(c.getBodegaOrigenId()).map(b -> b.getNombre()).orElse("?") : null;
        String destino = c.getBodegaDestinoId() != null
            ? bodegaRepo.findById(c.getBodegaDestinoId()).map(b -> b.getNombre()).orElse("?") : null;
        String usuario = usuarioRepo.findById(c.getUsuarioId())
            .map(u -> u.getUsername()).orElse("?");

        List<MovimientoDtos.DetalleLinea> det = detRepo.findByMovimientoId(c.getId()).stream()
            .map(d -> {
                Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
                return MovimientoDtos.DetalleLinea.from(d,
                    p != null ? p.getCodigo() : "?",
                    p != null ? p.getNombre() : "?");
            }).toList();

        return MovimientoDtos.MovimientoDetalle.from(c, origen, destino, usuario, det);
    }

    /**
     * Aplica un ajuste de inventario (positivo o negativo).
     */
    @Transactional
    public MovimientoDtos.MovimientoDetalle aplicarAjuste(MovimientoDtos.CrearAjusteRequest req,
                                                            boolean permitirNegativo) {
        if (!"AJUSTE_POS".equals(req.tipo()) && !"AJUSTE_NEG".equals(req.tipo())) {
            throw new BusinessException("Tipo invalido. Debe ser AJUSTE_POS o AJUSTE_NEG");
        }
        if (!bodegaRepo.existsById(req.bodegaId())) {
            throw BusinessException.notFound("Bodega no existe");
        }

        Long usuarioId = obtenerUsuarioId();
        TipoMovimiento tipo = "AJUSTE_POS".equals(req.tipo())
            ? TipoMovimiento.AJUSTE_POS : TipoMovimiento.AJUSTE_NEG;

        MovimientoInventarioCab cab = MovimientoInventarioCab.builder()
            .numero(generarNumero("AJ"))
            .tipo("AJUSTE")
            .bodegaOrigenId(tipo == TipoMovimiento.AJUSTE_NEG ? req.bodegaId() : null)
            .bodegaDestinoId(tipo == TipoMovimiento.AJUSTE_POS ? req.bodegaId() : null)
            .motivo(req.motivo())
            .observacion(req.observacion())
            .estado("APLICADO")
            .usuarioId(usuarioId)
            .fechaAplicado(OffsetDateTime.now())
            .build();
        cab = cabRepo.save(cab);

        for (var linea : req.detalles()) {
            MovimientoInventarioDet d = MovimientoInventarioDet.builder()
                .movimientoId(cab.getId()).productoId(linea.productoId())
                .cantidad(linea.cantidad())
                .costoUnitario(linea.costoUnitario() == null ? java.math.BigDecimal.ZERO : linea.costoUnitario())
                .build();
            detRepo.save(d);

            inventarioService.aplicarMovimiento(
                linea.productoId(), req.bodegaId(), tipo,
                linea.cantidad(), d.getCostoUnitario(),
                "AJUSTE", cab.getId(), cab.getNumero(),
                req.motivo(), permitirNegativo);
        }

        auditoria.registrar("CREAR", "MOVIMIENTO_INVENTARIO", String.valueOf(cab.getId()),
            "Ajuste " + req.tipo() + " " + cab.getNumero() + " aplicado");
        return toDetalle(cab);
    }

    /**
     * Aplica una transferencia entre bodegas. Es atomica: si falla el ingreso al destino,
     * se reversa el egreso del origen (Spring rollback automatico).
     */
    @Transactional
    public MovimientoDtos.MovimientoDetalle aplicarTransferencia(MovimientoDtos.CrearTransferenciaRequest req,
                                                                   boolean permitirNegativo) {
        if (req.bodegaOrigenId().equals(req.bodegaDestinoId())) {
            throw new BusinessException("Las bodegas origen y destino deben ser diferentes");
        }
        if (!bodegaRepo.existsById(req.bodegaOrigenId())) {
            throw BusinessException.notFound("Bodega origen no existe");
        }
        if (!bodegaRepo.existsById(req.bodegaDestinoId())) {
            throw BusinessException.notFound("Bodega destino no existe");
        }

        Long usuarioId = obtenerUsuarioId();

        MovimientoInventarioCab cab = MovimientoInventarioCab.builder()
            .numero(generarNumero("TR"))
            .tipo("TRANSFERENCIA")
            .bodegaOrigenId(req.bodegaOrigenId())
            .bodegaDestinoId(req.bodegaDestinoId())
            .motivo(req.motivo())
            .observacion(req.observacion())
            .estado("APLICADO")
            .usuarioId(usuarioId)
            .fechaAplicado(OffsetDateTime.now())
            .build();
        cab = cabRepo.save(cab);

        for (var linea : req.detalles()) {
            MovimientoInventarioDet d = MovimientoInventarioDet.builder()
                .movimientoId(cab.getId()).productoId(linea.productoId())
                .cantidad(linea.cantidad())
                .costoUnitario(java.math.BigDecimal.ZERO)
                .build();
            detRepo.save(d);

            // 1. Egreso de bodega origen
            var kardexOut = inventarioService.aplicarMovimiento(
                linea.productoId(), req.bodegaOrigenId(), TipoMovimiento.TRANSFERENCIA_OUT,
                linea.cantidad(), java.math.BigDecimal.ZERO,
                "TRANSFERENCIA", cab.getId(), cab.getNumero(),
                "Transferencia a bodega " + req.bodegaDestinoId(), permitirNegativo);

            // 2. Ingreso a bodega destino con el mismo costo del egreso
            inventarioService.aplicarMovimiento(
                linea.productoId(), req.bodegaDestinoId(), TipoMovimiento.TRANSFERENCIA_IN,
                linea.cantidad(),
                kardexOut != null ? kardexOut.getCostoUnitario() : java.math.BigDecimal.ZERO,
                "TRANSFERENCIA", cab.getId(), cab.getNumero(),
                "Transferencia desde bodega " + req.bodegaOrigenId(), false);
        }

        auditoria.registrar("CREAR", "MOVIMIENTO_INVENTARIO", String.valueOf(cab.getId()),
            "Transferencia " + cab.getNumero() + " aplicada");
        return toDetalle(cab);
    }

    private String generarNumero(String prefijo) {
        long count = cabRepo.contarPorTipo("AJUSTE".equals(prefijo) || "AJ".equals(prefijo) ? "AJUSTE" : "TRANSFERENCIA");
        return String.format("%s-%06d", prefijo, count + 1);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
