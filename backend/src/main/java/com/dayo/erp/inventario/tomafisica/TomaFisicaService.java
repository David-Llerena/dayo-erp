package com.dayo.erp.inventario.tomafisica;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.inventario.movimiento.MovimientoInventarioService;
import com.dayo.erp.inventario.movimiento.dto.MovimientoDtos;
import com.dayo.erp.inventario.stock.StockRepository;
import com.dayo.erp.inventario.tomafisica.dto.TomaFisicaDtos;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TomaFisicaService {

    private final TomaFisicaRepository repo;
    private final TomaFisicaDetRepository detRepo;
    private final StockRepository stockRepo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;
    private final UsuarioRepository usuarioRepo;
    private final MovimientoInventarioService movimientoService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<TomaFisicaDtos.TomaDetalle> listar(String estado) {
        var tomas = estado != null ? repo.findByEstadoOrderByFechaInicioDesc(estado) : repo.findAll();
        return tomas.stream().map(this::toDetalle).toList();
    }

    @Transactional(readOnly = true)
    public TomaFisicaDtos.TomaDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Toma no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<TomaFisicaDtos.LineaDetalle> obtenerLineas(Long id) {
        if (!repo.existsById(id)) throw BusinessException.notFound("Toma no encontrada");
        return detRepo.findByTomaId(id).stream().map(d -> {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            return TomaFisicaDtos.LineaDetalle.from(d,
                p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
        }).toList();
    }

    private TomaFisicaDtos.TomaDetalle toDetalle(TomaFisica t) {
        String bodega = bodegaRepo.findById(t.getBodegaId()).map(b -> b.getNombre()).orElse("?");
        String usuario = usuarioRepo.findById(t.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        return TomaFisicaDtos.TomaDetalle.from(t, bodega, usuario, detRepo.findByTomaId(t.getId()));
    }

    /**
     * Abre una toma fisica: snapshot del stock actual de la bodega.
     */
    @Transactional
    public TomaFisicaDtos.TomaDetalle abrir(TomaFisicaDtos.AbrirRequest req) {
        if (!bodegaRepo.existsById(req.bodegaId())) {
            throw BusinessException.notFound("Bodega no existe");
        }
        // No permitir mas de una toma abierta por bodega
        if (!repo.findByBodegaIdAndEstado(req.bodegaId(), "EN_PROCESO").isEmpty()) {
            throw BusinessException.conflict("Ya hay una toma fisica en proceso para esta bodega");
        }

        Long usuarioId = obtenerUsuarioId();
        long count = repo.countByEstado("EN_PROCESO") + repo.countByEstado("CERRADA") + repo.countByEstado("ANULADA");
        TomaFisica t = TomaFisica.builder()
            .numero(String.format("TF-%06d", count + 1))
            .bodegaId(req.bodegaId())
            .observacion(req.observacion())
            .estado("EN_PROCESO")
            .usuarioId(usuarioId)
            .build();
        t = repo.save(t);

        // Snapshot: una linea por cada producto con stock != 0 en esta bodega
        var stocks = stockRepo.findByBodegaId(req.bodegaId());
        for (var s : stocks) {
            TomaFisicaDet d = TomaFisicaDet.builder()
                .tomaId(t.getId()).productoId(s.getProductoId())
                .stockSistema(s.getCantidad())
                .build();
            detRepo.save(d);
        }

        auditoria.registrar("CREAR", "TOMA_FISICA", String.valueOf(t.getId()),
            "Toma fisica abierta: " + t.getNumero() + " (" + stocks.size() + " productos)");
        return toDetalle(t);
    }

    /**
     * Registra el conteo fisico de un producto. Calcula la diferencia.
     */
    @Transactional
    public TomaFisicaDtos.LineaDetalle registrarConteo(Long tomaId, TomaFisicaDtos.RegistrarConteoRequest req) {
        TomaFisica t = repo.findById(tomaId)
            .orElseThrow(() -> BusinessException.notFound("Toma no encontrada"));
        if (!"EN_PROCESO".equals(t.getEstado())) {
            throw new BusinessException("Solo se puede registrar conteos en tomas en proceso");
        }

        TomaFisicaDet d = detRepo.findByTomaIdAndProductoId(tomaId, req.productoId())
            .orElseGet(() -> {
                // Producto que no estaba en el snapshot inicial (encontrado fisicamente)
                return TomaFisicaDet.builder()
                    .tomaId(tomaId).productoId(req.productoId())
                    .stockSistema(BigDecimal.ZERO)
                    .build();
            });

        d.setStockFisico(req.stockFisico());
        d.setDiferencia(req.stockFisico().subtract(d.getStockSistema()));
        d.setObservacion(req.observacion());
        d = detRepo.save(d);

        Producto p = productoRepo.findById(req.productoId()).orElse(null);
        return TomaFisicaDtos.LineaDetalle.from(d,
            p != null ? p.getCodigo() : "?", p != null ? p.getNombre() : "?");
    }

    /**
     * Cierra la toma fisica: genera ajustes automaticos por las diferencias.
     */
    @Transactional
    public TomaFisicaDtos.TomaDetalle cerrar(Long tomaId) {
        TomaFisica t = repo.findById(tomaId)
            .orElseThrow(() -> BusinessException.notFound("Toma no encontrada"));
        if (!"EN_PROCESO".equals(t.getEstado())) {
            throw new BusinessException("Solo se pueden cerrar tomas en proceso");
        }

        var lineas = detRepo.findByTomaId(tomaId);
        var positivas = new ArrayList<MovimientoDtos.CrearLineaRequest>();
        var negativas = new ArrayList<MovimientoDtos.CrearLineaRequest>();

        for (var d : lineas) {
            if (d.getStockFisico() == null) continue; // No contado: se omite
            BigDecimal dif = d.getDiferencia();
            if (dif == null || dif.signum() == 0) continue;

            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            BigDecimal costo = p != null ? p.getCostoPromedio() : BigDecimal.ZERO;

            if (dif.signum() > 0) {
                positivas.add(new MovimientoDtos.CrearLineaRequest(d.getProductoId(), dif, costo));
            } else {
                negativas.add(new MovimientoDtos.CrearLineaRequest(d.getProductoId(), dif.abs(), costo));
            }
        }

        // Generar ajustes con motivo TOMA_FISICA. Permitimos negativo porque es una correccion contable.
        Long movimientoId = null;
        if (!positivas.isEmpty()) {
            var mov = movimientoService.aplicarAjuste(new MovimientoDtos.CrearAjusteRequest(
                t.getBodegaId(), "AJUSTE_POS", "TOMA_FISICA",
                "Ajuste por toma fisica " + t.getNumero(), positivas), true);
            movimientoId = mov.id();
        }
        if (!negativas.isEmpty()) {
            var mov = movimientoService.aplicarAjuste(new MovimientoDtos.CrearAjusteRequest(
                t.getBodegaId(), "AJUSTE_NEG", "TOMA_FISICA",
                "Ajuste por toma fisica " + t.getNumero(), negativas), true);
            // Usamos el ultimo movimiento como referencia
            if (movimientoId == null) movimientoId = mov.id();
        }

        t.setEstado("CERRADA");
        t.setFechaCierre(OffsetDateTime.now());
        t.setMovimientoId(movimientoId);
        t = repo.save(t);

        auditoria.registrar("CERRAR", "TOMA_FISICA", String.valueOf(t.getId()),
            String.format("Toma %s cerrada. Diferencias: +%d / -%d",
                t.getNumero(), positivas.size(), negativas.size()));
        return toDetalle(t);
    }

    @Transactional
    public void anular(Long tomaId) {
        TomaFisica t = repo.findById(tomaId)
            .orElseThrow(() -> BusinessException.notFound("Toma no encontrada"));
        if (!"EN_PROCESO".equals(t.getEstado())) {
            throw new BusinessException("Solo se pueden anular tomas en proceso");
        }
        t.setEstado("ANULADA");
        t.setFechaCierre(OffsetDateTime.now());
        repo.save(t);
        auditoria.registrar("ANULAR", "TOMA_FISICA", String.valueOf(t.getId()),
            "Toma " + t.getNumero() + " anulada por " + SecurityUtils.getUsernameActual());
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
