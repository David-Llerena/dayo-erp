package com.dayo.erp.maestros.producto;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.maestros.producto.dto.ProductoDtos;
import com.dayo.erp.maestros.vehiculo.MarcaVehiculoRepository;
import com.dayo.erp.maestros.vehiculo.ModeloVehiculo;
import com.dayo.erp.maestros.vehiculo.ModeloVehiculoRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository repo;
    private final CodigoAlternoRepository codigoAlternoRepo;
    private final CompatibilidadVehicularRepository compatRepo;
    private final ModeloVehiculoRepository modeloRepo;
    private final MarcaVehiculoRepository marcaVehRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<ProductoDtos.Detalle> buscar(String q, Long marcaId, Long categoriaId,
                                              boolean soloActivos, int page, int size) {
        return repo.buscar(q, marcaId, categoriaId, soloActivos,
                            PageRequest.of(page, Math.min(size, 100)))
            .map(ProductoDtos.Detalle::from);
    }

    @Transactional(readOnly = true)
    public ProductoDtos.Detalle obtener(Long id) {
        return ProductoDtos.Detalle.from(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Producto no encontrado")));
    }

    @Transactional(readOnly = true)
    public ProductoDtos.Detalle obtenerPorCodigo(String codigo) {
        return ProductoDtos.Detalle.from(repo.findByCodigo(codigo)
            .orElseThrow(() -> BusinessException.notFound("Producto no encontrado")));
    }

    @Transactional
    public ProductoDtos.Detalle crear(ProductoDtos.CrearRequest req) {
        if (repo.existsByCodigo(req.codigo())) {
            throw BusinessException.conflict("Ya existe un producto con codigo " + req.codigo());
        }
        Producto p = Producto.builder()
            .codigo(req.codigo()).codigoBarras(req.codigoBarras())
            .codigoFabricante(req.codigoFabricante()).nombre(req.nombre())
            .descripcion(req.descripcion()).marcaId(req.marcaId())
            .categoriaId(req.categoriaId()).unidadMedidaId(req.unidadMedidaId())
            .costoPromedio(req.costoPromedio() == null ? BigDecimal.ZERO : req.costoPromedio())
            .costoUltimaCompra(req.costoPromedio() == null ? BigDecimal.ZERO : req.costoPromedio())
            .precioMinorista(req.precioMinorista() == null ? BigDecimal.ZERO : req.precioMinorista())
            .precioMayorista(req.precioMayorista() == null ? BigDecimal.ZERO : req.precioMayorista())
            .precioEspecial(req.precioEspecial() == null ? BigDecimal.ZERO : req.precioEspecial())
            .ivaTarifaId(req.ivaTarifaId()).iceTarifaId(req.iceTarifaId())
            .irbpnrTarifaId(req.irbpnrTarifaId())
            .stockMinimo(req.stockMinimo() == null ? BigDecimal.ZERO : req.stockMinimo())
            .stockMaximo(req.stockMaximo() == null ? BigDecimal.ZERO : req.stockMaximo())
            .controlaStock(req.controlaStock() == null ? true : req.controlaStock())
            .permiteDecimales(Boolean.TRUE.equals(req.permiteDecimales()))
            .observaciones(req.observaciones())
            .activo(true)
            .creadoPor(SecurityUtils.getUsernameActual())
            .build();
        p = repo.save(p);
        auditoria.registrar("CREAR", "PRODUCTO", String.valueOf(p.getId()),
            "Producto creado: " + p.getCodigo() + " - " + p.getNombre());
        return ProductoDtos.Detalle.from(p);
    }

    @Transactional
    public ProductoDtos.Detalle editar(Long id, ProductoDtos.EditarRequest req) {
        Producto p = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Producto no encontrado"));

        if (req.codigoBarras() != null) p.setCodigoBarras(req.codigoBarras());
        if (req.codigoFabricante() != null) p.setCodigoFabricante(req.codigoFabricante());
        p.setNombre(req.nombre());
        if (req.descripcion() != null) p.setDescripcion(req.descripcion());
        if (req.marcaId() != null) p.setMarcaId(req.marcaId());
        if (req.categoriaId() != null) p.setCategoriaId(req.categoriaId());
        if (req.unidadMedidaId() != null) p.setUnidadMedidaId(req.unidadMedidaId());
        if (req.precioMinorista() != null) p.setPrecioMinorista(req.precioMinorista());
        if (req.precioMayorista() != null) p.setPrecioMayorista(req.precioMayorista());
        if (req.precioEspecial() != null) p.setPrecioEspecial(req.precioEspecial());
        if (req.ivaTarifaId() != null) p.setIvaTarifaId(req.ivaTarifaId());
        if (req.iceTarifaId() != null) p.setIceTarifaId(req.iceTarifaId());
        if (req.irbpnrTarifaId() != null) p.setIrbpnrTarifaId(req.irbpnrTarifaId());
        if (req.stockMinimo() != null) p.setStockMinimo(req.stockMinimo());
        if (req.stockMaximo() != null) p.setStockMaximo(req.stockMaximo());
        if (req.controlaStock() != null) p.setControlaStock(req.controlaStock());
        if (req.permiteDecimales() != null) p.setPermiteDecimales(req.permiteDecimales());
        if (req.observaciones() != null) p.setObservaciones(req.observaciones());
        if (req.activo() != null) p.setActivo(req.activo());

        p = repo.save(p);
        auditoria.registrar("ACTUALIZAR", "PRODUCTO", String.valueOf(p.getId()),
            "Producto actualizado: " + p.getCodigo());
        return ProductoDtos.Detalle.from(p);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto p = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Producto no encontrado"));
        try {
            repo.delete(p);
            auditoria.registrar("ELIMINAR", "PRODUCTO", String.valueOf(id), "Producto eliminado: " + p.getCodigo());
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: el producto tiene movimientos. Mejor desactivelo.");
        }
    }

    // ============ Codigos alternos ============

    @Transactional(readOnly = true)
    public List<ProductoDtos.CodigoAlternoDto> listarCodigosAlternos(Long productoId) {
        return codigoAlternoRepo.findByProductoId(productoId).stream()
            .map(ProductoDtos.CodigoAlternoDto::from).toList();
    }

    @Transactional
    public ProductoDtos.CodigoAlternoDto agregarCodigoAlterno(Long productoId, ProductoDtos.CrearCodigoAlternoRequest req) {
        if (!repo.existsById(productoId)) throw BusinessException.notFound("Producto no encontrado");
        if (codigoAlternoRepo.existsByProductoIdAndTipoAndCodigo(productoId, req.tipo(), req.codigo())) {
            throw BusinessException.conflict("Codigo alterno ya existe");
        }
        CodigoAlterno c = CodigoAlterno.builder()
            .productoId(productoId).tipo(req.tipo()).codigo(req.codigo())
            .descripcion(req.descripcion()).build();
        c = codigoAlternoRepo.save(c);
        auditoria.registrar("CREAR", "CODIGO_ALTERNO", String.valueOf(c.getId()),
            "Codigo alterno: " + c.getTipo() + "/" + c.getCodigo());
        return ProductoDtos.CodigoAlternoDto.from(c);
    }

    @Transactional
    public void eliminarCodigoAlterno(Long codigoId) {
        codigoAlternoRepo.deleteById(codigoId);
        auditoria.registrar("ELIMINAR", "CODIGO_ALTERNO", String.valueOf(codigoId), "Codigo alterno eliminado");
    }

    // ============ Compatibilidad vehicular ============

    @Transactional(readOnly = true)
    public List<ProductoDtos.CompatibilidadDto> listarCompatibilidad(Long productoId) {
        return compatRepo.findByProductoId(productoId).stream().map(c -> {
            ModeloVehiculo modelo = modeloRepo.findById(c.getModeloId()).orElse(null);
            String marcaNombre = "?";
            String modeloNombre = "?";
            if (modelo != null) {
                modeloNombre = modelo.getNombre();
                var marca = marcaVehRepo.findById(modelo.getMarcaId()).orElse(null);
                if (marca != null) marcaNombre = marca.getNombre();
            }
            return ProductoDtos.CompatibilidadDto.from(c, marcaNombre, modeloNombre);
        }).toList();
    }

    @Transactional
    public ProductoDtos.CompatibilidadDto agregarCompatibilidad(Long productoId, ProductoDtos.CrearCompatibilidadRequest req) {
        if (!repo.existsById(productoId)) throw BusinessException.notFound("Producto no encontrado");
        ModeloVehiculo modelo = modeloRepo.findById(req.modeloId())
            .orElseThrow(() -> BusinessException.notFound("Modelo no encontrado"));
        if (req.anioDesde() != null && req.anioHasta() != null && req.anioDesde() > req.anioHasta()) {
            throw new BusinessException("Año desde no puede ser mayor que año hasta");
        }

        CompatibilidadVehicular c = CompatibilidadVehicular.builder()
            .productoId(productoId).modeloId(req.modeloId())
            .anioDesde(req.anioDesde()).anioHasta(req.anioHasta())
            .observaciones(req.observaciones())
            .build();
        c = compatRepo.save(c);

        String marcaNombre = marcaVehRepo.findById(modelo.getMarcaId()).map(m -> m.getNombre()).orElse("?");
        auditoria.registrar("CREAR", "COMPATIBILIDAD", String.valueOf(c.getId()),
            "Compatibilidad agregada: " + marcaNombre + " " + modelo.getNombre());
        return ProductoDtos.CompatibilidadDto.from(c, marcaNombre, modelo.getNombre());
    }

    @Transactional
    public void eliminarCompatibilidad(Long compatId) {
        compatRepo.deleteById(compatId);
        auditoria.registrar("ELIMINAR", "COMPATIBILIDAD", String.valueOf(compatId), "Compatibilidad eliminada");
    }
}
