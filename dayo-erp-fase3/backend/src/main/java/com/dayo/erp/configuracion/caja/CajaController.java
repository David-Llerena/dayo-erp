package com.dayo.erp.configuracion.caja;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.caja.dto.CajaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cajas")
@RequiredArgsConstructor
@Tag(name = "Cajas")
public class CajaController {

    private final CajaService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<CajaDtos.Detalle>> listar(@RequestParam(required = false) Long sucursalId) {
        return ApiResponse.ok(service.listar(sucursalId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_CAJA_GESTIONAR')")
    public ApiResponse<CajaDtos.Detalle> crear(@Valid @RequestBody CajaDtos.CrearRequest req) {
        return ApiResponse.ok("Caja creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CAJA_GESTIONAR')")
    public ApiResponse<CajaDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody CajaDtos.EditarRequest req) {
        return ApiResponse.ok("Caja actualizada", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CAJA_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Caja eliminada", null);
    }
}
