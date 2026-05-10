package com.dayo.erp.configuracion.sucursal;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.sucursal.dto.SucursalDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sucursales")
@RequiredArgsConstructor
@Tag(name = "Sucursales")
public class SucursalController {

    private final SucursalService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<SucursalDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<SucursalDtos.Detalle> obtener(@PathVariable Long id) { return ApiResponse.ok(service.obtener(id)); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_SUCURSAL_GESTIONAR')")
    public ApiResponse<SucursalDtos.Detalle> crear(@Valid @RequestBody SucursalDtos.CrearRequest req) {
        return ApiResponse.ok("Sucursal creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_SUCURSAL_GESTIONAR')")
    public ApiResponse<SucursalDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody SucursalDtos.EditarRequest req) {
        return ApiResponse.ok("Sucursal actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_SUCURSAL_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Sucursal eliminada", null);
    }
}
