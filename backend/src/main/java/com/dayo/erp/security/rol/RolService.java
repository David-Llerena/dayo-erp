package com.dayo.erp.security.rol;

import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.permiso.Permiso;
import com.dayo.erp.security.permiso.PermisoRepository;
import com.dayo.erp.security.rol.dto.RolDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository rolRepo;
    private final PermisoRepository permisoRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<RolDtos.Detalle> listar() {
        return rolRepo.findAll().stream().map(RolDtos.Detalle::from).toList();
    }

    @Transactional(readOnly = true)
    public RolDtos.Detalle obtener(Long id) {
        return RolDtos.Detalle.from(rolRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Rol no encontrado")));
    }

    @Transactional
    public RolDtos.Detalle crear(RolDtos.CrearRequest req) {
        if (rolRepo.existsByCodigo(req.codigo())) {
            throw BusinessException.conflict("El codigo de rol ya existe");
        }
        Rol r = Rol.builder()
            .codigo(req.codigo().toUpperCase()).nombre(req.nombre())
            .descripcion(req.descripcion()).esSistema(false).activo(true)
            .permisos(resolverPermisos(req.permisoIds()))
            .build();
        r = rolRepo.save(r);
        auditoria.registrar("CREAR", "ROL", String.valueOf(r.getId()), "Rol creado: " + r.getCodigo());
        return RolDtos.Detalle.from(r);
    }

    @Transactional
    public RolDtos.Detalle editar(Long id, RolDtos.EditarRequest req) {
        Rol r = rolRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Rol no encontrado"));
        if (Boolean.TRUE.equals(r.getEsSistema()) && req.activo() != null && !req.activo()) {
            throw new BusinessException("No se puede desactivar un rol del sistema");
        }
        r.setNombre(req.nombre());
        r.setDescripcion(req.descripcion());
        if (req.activo() != null) r.setActivo(req.activo());
        if (req.permisoIds() != null) r.setPermisos(resolverPermisos(req.permisoIds()));
        r = rolRepo.save(r);
        auditoria.registrar("ACTUALIZAR", "ROL", String.valueOf(r.getId()), "Rol actualizado: " + r.getCodigo());
        return RolDtos.Detalle.from(r);
    }

    @Transactional
    public void eliminar(Long id) {
        Rol r = rolRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Rol no encontrado"));
        if (Boolean.TRUE.equals(r.getEsSistema())) {
            throw new BusinessException("No se puede eliminar un rol del sistema");
        }
        rolRepo.delete(r);
        auditoria.registrar("ELIMINAR", "ROL", String.valueOf(id), "Rol eliminado: " + r.getCodigo());
    }

    private Set<Permiso> resolverPermisos(Set<Long> ids) {
        return (ids == null || ids.isEmpty()) ? new HashSet<>() : new HashSet<>(permisoRepo.findAllById(ids));
    }
}
