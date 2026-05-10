package com.dayo.erp.security.usuario;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.security.usuario.dto.UsuarioDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_USUARIO_VER')")
    public ApiResponse<List<UsuarioDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_USUARIO_VER')")
    public ApiResponse<UsuarioDtos.Detalle> obtener(@PathVariable Long id) { return ApiResponse.ok(service.obtener(id)); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_USUARIO_CREAR')")
    public ApiResponse<UsuarioDtos.Detalle> crear(@Valid @RequestBody UsuarioDtos.CrearRequest req) {
        return ApiResponse.ok("Usuario creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_USUARIO_EDITAR')")
    public ApiResponse<UsuarioDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody UsuarioDtos.EditarRequest req) {
        return ApiResponse.ok("Usuario actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_USUARIO_ELIMINAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Usuario eliminado", null);
    }

    @PostMapping("/{id}/desbloquear")
    @PreAuthorize("hasAuthority('PERM_USUARIO_BLOQUEAR')")
    public ApiResponse<Void> desbloquear(@PathVariable Long id) {
        service.desbloquear(id);
        return ApiResponse.ok("Usuario desbloqueado", null);
    }

    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('PERM_USUARIO_EDITAR')")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody UsuarioDtos.ResetPasswordRequest req) {
        service.resetearPassword(id, req);
        return ApiResponse.ok("Password reseteado", null);
    }
}
