package com.dayo.erp.configuracion.bodega;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.bodega.dto.BodegaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bodegas")
@RequiredArgsConstructor
@Tag(name = "Bodegas")
public class BodegaController {

    private final BodegaService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<BodegaDtos.Detalle>> listar(@RequestParam(required = false) Long sucursalId) {
        return ApiResponse.ok(service.listar(sucursalId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BODEGA_GESTIONAR')")
    public ApiResponse<BodegaDtos.Detalle> crear(@Valid @RequestBody BodegaDtos.CrearRequest req) {
        return ApiResponse.ok("Bodega creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BODEGA_GESTIONAR')")
    public ApiResponse<BodegaDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody BodegaDtos.EditarRequest req) {
        return ApiResponse.ok("Bodega actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BODEGA_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Bodega eliminada", null);
    }
}
