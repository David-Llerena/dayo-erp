package com.dayo.erp.maestros.vendedor;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.vendedor.dto.VendedorDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vendedores")
@RequiredArgsConstructor
@Tag(name = "Vendedores")
public class VendedorController {

    private final VendedorService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_VENDEDOR_VER')")
    public ApiResponse<List<VendedorDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_VENDEDOR_GESTIONAR')")
    public ApiResponse<VendedorDtos.Detalle> crear(@Valid @RequestBody VendedorDtos.CrearRequest req) {
        return ApiResponse.ok("Vendedor creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_VENDEDOR_GESTIONAR')")
    public ApiResponse<VendedorDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody VendedorDtos.EditarRequest req) {
        return ApiResponse.ok("Vendedor actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_VENDEDOR_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Vendedor eliminado", null);
    }
}
