package com.dayo.erp.maestros.proveedor;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.proveedor.dto.ProveedorDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proveedores")
@RequiredArgsConstructor
@Tag(name = "Proveedores")
public class ProveedorController {

    private final ProveedorService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PROVEEDOR_VER')")
    public ApiResponse<Page<ProveedorDtos.Detalle>> buscar(
        @RequestParam(required = false) String q,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(q, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PROVEEDOR_VER')")
    public ApiResponse<ProveedorDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PROVEEDOR_GESTIONAR')")
    public ApiResponse<ProveedorDtos.Detalle> crear(@Valid @RequestBody ProveedorDtos.CrearRequest req) {
        return ApiResponse.ok("Proveedor creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PROVEEDOR_GESTIONAR')")
    public ApiResponse<ProveedorDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody ProveedorDtos.EditarRequest req) {
        return ApiResponse.ok("Proveedor actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PROVEEDOR_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Proveedor eliminado", null);
    }
}
