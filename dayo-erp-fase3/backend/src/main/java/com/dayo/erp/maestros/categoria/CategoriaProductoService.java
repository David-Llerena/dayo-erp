package com.dayo.erp.maestros.categoria;

import com.dayo.erp.maestros.categoria.dto.CategoriaProductoDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaProductoService {

    private final CategoriaProductoRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CategoriaProductoDtos.Detalle> listar() {
        return repo.findAll().stream().map(CategoriaProductoDtos.Detalle::from).toList();
    }

    /** Devuelve la jerarquia como arbol. */
    @Transactional(readOnly = true)
    public List<CategoriaProductoDtos.Nodo> arbol() {
        List<CategoriaProducto> todas = repo.findAll();
        Map<Long, List<CategoriaProducto>> byParent = todas.stream()
            .filter(c -> c.getPadreId() != null)
            .collect(Collectors.groupingBy(CategoriaProducto::getPadreId));

        return todas.stream()
            .filter(c -> c.getPadreId() == null)
            .map(c -> construir(c, byParent))
            .toList();
    }

    private CategoriaProductoDtos.Nodo construir(CategoriaProducto c, Map<Long, List<CategoriaProducto>> byParent) {
        List<CategoriaProductoDtos.Nodo> hijos = byParent.getOrDefault(c.getId(), List.of()).stream()
            .map(h -> construir(h, byParent)).toList();
        return CategoriaProductoDtos.Nodo.builder()
            .id(c.getId()).nombre(c.getNombre()).descripcion(c.getDescripcion())
            .activo(c.getActivo()).hijos(hijos).build();
    }

    @Transactional
    public CategoriaProductoDtos.Detalle crear(CategoriaProductoDtos.GuardarRequest req) {
        if (repo.existsByNombreAndPadreId(req.nombre(), req.padreId())) {
            throw BusinessException.conflict("Ya existe una categoria con ese nombre en el mismo nivel");
        }
        if (req.padreId() != null && !repo.existsById(req.padreId())) {
            throw BusinessException.notFound("Categoria padre no encontrada");
        }
        CategoriaProducto c = CategoriaProducto.builder()
            .nombre(req.nombre()).padreId(req.padreId()).descripcion(req.descripcion())
            .activo(req.activo() == null ? true : req.activo())
            .build();
        c = repo.save(c);
        auditoria.registrar("CREAR", "CATEGORIA_PRODUCTO", String.valueOf(c.getId()), "Categoria creada: " + c.getNombre());
        return CategoriaProductoDtos.Detalle.from(c);
    }

    @Transactional
    public CategoriaProductoDtos.Detalle editar(Long id, CategoriaProductoDtos.GuardarRequest req) {
        CategoriaProducto c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Categoria no encontrada"));
        if (req.padreId() != null && req.padreId().equals(id)) {
            throw new BusinessException("Una categoria no puede ser hija de si misma");
        }
        c.setNombre(req.nombre());
        c.setPadreId(req.padreId());
        c.setDescripcion(req.descripcion());
        if (req.activo() != null) c.setActivo(req.activo());
        c = repo.save(c);
        auditoria.registrar("ACTUALIZAR", "CATEGORIA_PRODUCTO", String.valueOf(c.getId()), "Categoria actualizada");
        return CategoriaProductoDtos.Detalle.from(c);
    }

    @Transactional
    public void eliminar(Long id) {
        CategoriaProducto c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Categoria no encontrada"));
        if (!repo.findByPadreId(id).isEmpty()) {
            throw new BusinessException("No se puede eliminar: tiene subcategorias");
        }
        try {
            repo.delete(c);
            auditoria.registrar("ELIMINAR", "CATEGORIA_PRODUCTO", String.valueOf(id), "Categoria eliminada: " + c.getNombre());
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: la categoria tiene productos asociados");
        }
    }
}
