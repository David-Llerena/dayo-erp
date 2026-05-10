package com.dayo.erp.maestros.marca;

import com.dayo.erp.maestros.marca.dto.MarcaProductoDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarcaProductoService {

    private final MarcaProductoRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<MarcaProductoDtos.Detalle> listar() {
        return repo.findAll().stream().map(MarcaProductoDtos.Detalle::from).toList();
    }

    @Transactional
    public MarcaProductoDtos.Detalle crear(MarcaProductoDtos.GuardarRequest req) {
        if (repo.existsByNombre(req.nombre())) throw BusinessException.conflict("Ya existe una marca con ese nombre");
        MarcaProducto m = MarcaProducto.builder()
            .nombre(req.nombre()).descripcion(req.descripcion())
            .activo(req.activo() == null ? true : req.activo())
            .build();
        m = repo.save(m);
        auditoria.registrar("CREAR", "MARCA_PRODUCTO", String.valueOf(m.getId()), "Marca creada: " + m.getNombre());
        return MarcaProductoDtos.Detalle.from(m);
    }

    @Transactional
    public MarcaProductoDtos.Detalle editar(Long id, MarcaProductoDtos.GuardarRequest req) {
        MarcaProducto m = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Marca no encontrada"));
        if (!m.getNombre().equals(req.nombre()) && repo.existsByNombre(req.nombre())) {
            throw BusinessException.conflict("Nombre en uso");
        }
        m.setNombre(req.nombre());
        m.setDescripcion(req.descripcion());
        if (req.activo() != null) m.setActivo(req.activo());
        m = repo.save(m);
        auditoria.registrar("ACTUALIZAR", "MARCA_PRODUCTO", String.valueOf(m.getId()), "Marca actualizada");
        return MarcaProductoDtos.Detalle.from(m);
    }

    @Transactional
    public void eliminar(Long id) {
        MarcaProducto m = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Marca no encontrada"));
        try {
            repo.delete(m);
            auditoria.registrar("ELIMINAR", "MARCA_PRODUCTO", String.valueOf(id), "Marca eliminada: " + m.getNombre());
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: la marca tiene productos asociados");
        }
    }
}
