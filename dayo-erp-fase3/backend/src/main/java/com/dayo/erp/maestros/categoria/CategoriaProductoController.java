package com.dayo.erp.maestros.categoria;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.categoria.dto.CategoriaProductoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categorias-producto")
@RequiredArgsConstructor
@Tag(name = "Categorias de producto")
public class CategoriaProductoController {

    private final CategoriaProductoService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<CategoriaProductoDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/arbol")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<CategoriaProductoDtos.Nodo>> arbol() { return ApiResponse.ok(service.arbol()); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<CategoriaProductoDtos.Detalle> crear(@Valid @RequestBody CategoriaProductoDtos.GuardarRequest req) {
        return ApiResponse.ok("Categoria creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<CategoriaProductoDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody CategoriaProductoDtos.GuardarRequest req) {
        return ApiResponse.ok("Categoria actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_MAESTRO_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Categoria eliminada", null);
    }
}
