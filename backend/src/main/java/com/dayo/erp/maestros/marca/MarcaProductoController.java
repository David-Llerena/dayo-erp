package com.dayo.erp.maestros.marca;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.marca.dto.MarcaProductoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/marcas-producto")
@RequiredArgsConstructor
@Tag(name = "Marcas de producto")
public class MarcaProductoController {

    private final MarcaProductoService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MarcaProductoDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<MarcaProductoDtos.Detalle> crear(@Valid @RequestBody MarcaProductoDtos.GuardarRequest req) {
        return ApiResponse.ok("Marca creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<MarcaProductoDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody MarcaProductoDtos.GuardarRequest req) {
        return ApiResponse.ok("Marca actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Marca eliminada", null);
    }
}
