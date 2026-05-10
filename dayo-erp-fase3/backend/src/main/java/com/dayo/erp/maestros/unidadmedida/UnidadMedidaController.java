package com.dayo.erp.maestros.unidadmedida;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.unidadmedida.dto.UnidadMedidaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/unidades-medida")
@RequiredArgsConstructor
@Tag(name = "Unidades de medida")
public class UnidadMedidaController {

    private final UnidadMedidaService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<UnidadMedidaDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<UnidadMedidaDtos.Detalle> crear(@Valid @RequestBody UnidadMedidaDtos.GuardarRequest req) {
        return ApiResponse.ok("Unidad creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<UnidadMedidaDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody UnidadMedidaDtos.GuardarRequest req) {
        return ApiResponse.ok("Unidad actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Unidad eliminada", null);
    }
}
