package com.dayo.erp.maestros.unidadmedida;

import com.dayo.erp.maestros.unidadmedida.dto.UnidadMedidaDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UnidadMedidaService {

    private final UnidadMedidaRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<UnidadMedidaDtos.Detalle> listar() {
        return repo.findAll().stream().map(UnidadMedidaDtos.Detalle::from).toList();
    }

    @Transactional
    public UnidadMedidaDtos.Detalle crear(UnidadMedidaDtos.GuardarRequest req) {
        if (repo.existsByCodigo(req.codigo())) throw BusinessException.conflict("Codigo en uso");
        UnidadMedida u = UnidadMedida.builder()
            .codigo(req.codigo()).nombre(req.nombre())
            .permiteDecimales(Boolean.TRUE.equals(req.permiteDecimales()))
            .activo(req.activo() == null ? true : req.activo())
            .build();
        u = repo.save(u);
        auditoria.registrar("CREAR", "UNIDAD_MEDIDA", String.valueOf(u.getId()), "Unidad creada: " + u.getCodigo());
        return UnidadMedidaDtos.Detalle.from(u);
    }

    @Transactional
    public UnidadMedidaDtos.Detalle editar(Long id, UnidadMedidaDtos.GuardarRequest req) {
        UnidadMedida u = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Unidad no encontrada"));
        u.setNombre(req.nombre());
        if (req.permiteDecimales() != null) u.setPermiteDecimales(req.permiteDecimales());
        if (req.activo() != null) u.setActivo(req.activo());
        u = repo.save(u);
        auditoria.registrar("ACTUALIZAR", "UNIDAD_MEDIDA", String.valueOf(u.getId()), "Unidad actualizada");
        return UnidadMedidaDtos.Detalle.from(u);
    }

    @Transactional
    public void eliminar(Long id) {
        UnidadMedida u = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Unidad no encontrada"));
        try {
            repo.delete(u);
            auditoria.registrar("ELIMINAR", "UNIDAD_MEDIDA", String.valueOf(id), "Unidad eliminada: " + u.getCodigo());
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: la unidad tiene productos asociados");
        }
    }
}
