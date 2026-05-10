package com.dayo.erp.security.usuario;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.rol.Rol;
import com.dayo.erp.security.rol.RolRepository;
import com.dayo.erp.security.usuario.dto.UsuarioDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String ROL_SUPER_ADMIN = "SUPER_ADMIN";

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<UsuarioDtos.Detalle> listar() {
        return usuarioRepo.findAll().stream().map(UsuarioDtos.Detalle::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDtos.Detalle obtener(Long id) {
        return UsuarioDtos.Detalle.from(usuarioRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Usuario no encontrado")));
    }

    @Transactional
    public UsuarioDtos.Detalle crear(UsuarioDtos.CrearRequest req) {
        if (usuarioRepo.existsByUsername(req.username()))
            throw BusinessException.conflict("El username ya existe");
        if (usuarioRepo.existsByEmail(req.email()))
            throw BusinessException.conflict("El email ya esta registrado");

        Usuario u = Usuario.builder()
            .username(req.username().toLowerCase())
            .passwordHash(passwordEncoder.encode(req.password()))
            .email(req.email().toLowerCase())
            .nombres(req.nombres()).apellidos(req.apellidos()).telefono(req.telefono())
            .activo(true).bloqueado(false).intentosFallidos(0)
            .debeCambiarPassword(true)
            .creadoPor(SecurityUtils.getUsernameActual())
            .roles(resolverRoles(req.rolIds()))
            .build();
        u = usuarioRepo.save(u);
        auditoria.registrar("CREAR", "USUARIO", String.valueOf(u.getId()), "Usuario creado: " + u.getUsername());
        return UsuarioDtos.Detalle.from(u);
    }

    @Transactional
    public UsuarioDtos.Detalle editar(Long id, UsuarioDtos.EditarRequest req) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));

        if (!u.getEmail().equalsIgnoreCase(req.email()) && usuarioRepo.existsByEmail(req.email())) {
            throw BusinessException.conflict("El email ya esta en uso por otro usuario");
        }

        boolean teniaSuperAdmin = u.getCodigosRoles().contains(ROL_SUPER_ADMIN);
        Set<Rol> nuevosRoles = req.rolIds() != null ? resolverRoles(req.rolIds()) : u.getRoles();
        boolean tendraSuperAdmin = nuevosRoles.stream().anyMatch(r -> ROL_SUPER_ADMIN.equals(r.getCodigo()));

        if (teniaSuperAdmin && !tendraSuperAdmin) {
            long count = usuarioRepo.countByRolesCodigo(ROL_SUPER_ADMIN);
            if (count <= 1) throw new BusinessException("No se puede quitar el rol SUPER_ADMIN al ultimo usuario que lo posee");
        }

        u.setEmail(req.email().toLowerCase());
        u.setNombres(req.nombres());
        u.setApellidos(req.apellidos());
        u.setTelefono(req.telefono());
        if (req.activo() != null) u.setActivo(req.activo());
        if (req.rolIds() != null) u.setRoles(nuevosRoles);
        u.setModificadoPor(SecurityUtils.getUsernameActual());
        u = usuarioRepo.save(u);
        auditoria.registrar("ACTUALIZAR", "USUARIO", String.valueOf(u.getId()), "Usuario actualizado: " + u.getUsername());
        return UsuarioDtos.Detalle.from(u);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
        if (u.getCodigosRoles().contains(ROL_SUPER_ADMIN)) {
            long count = usuarioRepo.countByRolesCodigo(ROL_SUPER_ADMIN);
            if (count <= 1) throw new BusinessException("No se puede eliminar al ultimo usuario SUPER_ADMIN");
        }
        usuarioRepo.delete(u);
        auditoria.registrar("ELIMINAR", "USUARIO", String.valueOf(id), "Usuario eliminado: " + u.getUsername());
    }

    @Transactional
    public void desbloquear(Long id) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
        u.setBloqueado(false);
        u.setIntentosFallidos(0);
        usuarioRepo.save(u);
        auditoria.registrar("DESBLOQUEAR", "USUARIO", String.valueOf(id), "Usuario desbloqueado: " + u.getUsername());
    }

    @Transactional
    public void resetearPassword(Long id, UsuarioDtos.ResetPasswordRequest req) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
        u.setPasswordHash(passwordEncoder.encode(req.nuevoPassword()));
        u.setDebeCambiarPassword(true);
        u.setIntentosFallidos(0);
        u.setBloqueado(false);
        usuarioRepo.save(u);
        auditoria.registrar("RESET_PASSWORD", "USUARIO", String.valueOf(id), "Password reseteado: " + u.getUsername());
    }

    private Set<Rol> resolverRoles(Set<Long> ids) {
        return (ids == null || ids.isEmpty()) ? new HashSet<>() : new HashSet<>(rolRepo.findAllById(ids));
    }
}
