package com.dayo.erp.security.rol;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.security.rol.dto.RolDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles")
public class RolController {

    private final RolService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_ROL_VER')")
    public ApiResponse<List<RolDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_ROL_VER')")
    public ApiResponse<RolDtos.Detalle> obtener(@PathVariable Long id) { return ApiResponse.ok(service.obtener(id)); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_ROL_GESTIONAR')")
    public ApiResponse<RolDtos.Detalle> crear(@Valid @RequestBody RolDtos.CrearRequest req) {
        return ApiResponse.ok("Rol creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_ROL_GESTIONAR')")
    public ApiResponse<RolDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody RolDtos.EditarRequest req) {
        return ApiResponse.ok("Rol actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_ROL_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Rol eliminado", null);
    }
}
