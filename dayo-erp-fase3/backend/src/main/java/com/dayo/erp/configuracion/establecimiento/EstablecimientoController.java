package com.dayo.erp.configuracion.establecimiento;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.establecimiento.dto.EstablecimientoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/establecimientos")
@RequiredArgsConstructor
@Tag(name = "Establecimientos SRI")
public class EstablecimientoController {

    private final EstablecimientoService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<EstablecimientoDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<EstablecimientoDtos.Detalle> obtener(@PathVariable Long id) { return ApiResponse.ok(service.obtener(id)); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<EstablecimientoDtos.Detalle> crear(@Valid @RequestBody EstablecimientoDtos.CrearEstablecimientoRequest req) {
        return ApiResponse.ok("Establecimiento creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<EstablecimientoDtos.Detalle> editar(@PathVariable Long id,
                                                            @Valid @RequestBody EstablecimientoDtos.EditarEstablecimientoRequest req) {
        return ApiResponse.ok("Establecimiento actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Establecimiento eliminado", null);
    }

    // Puntos de emision
    @PostMapping("/{id}/puntos-emision")
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<EstablecimientoDtos.PuntoEmisionDto> agregarPunto(@PathVariable Long id,
                                                                          @Valid @RequestBody EstablecimientoDtos.CrearPuntoEmisionRequest req) {
        return ApiResponse.ok("Punto de emision creado", service.agregarPuntoEmision(id, req));
    }

    @PutMapping("/puntos-emision/{puntoId}")
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<EstablecimientoDtos.PuntoEmisionDto> editarPunto(@PathVariable Long puntoId,
                                                                          @Valid @RequestBody EstablecimientoDtos.EditarPuntoEmisionRequest req) {
        return ApiResponse.ok("Punto de emision actualizado", service.editarPuntoEmision(puntoId, req));
    }

    @DeleteMapping("/puntos-emision/{puntoId}")
    @PreAuthorize("hasAuthority('PERM_ESTABLECIMIENTO_GESTIONAR')")
    public ApiResponse<Void> eliminarPunto(@PathVariable Long puntoId) {
        service.eliminarPuntoEmision(puntoId);
        return ApiResponse.ok("Punto de emision eliminado", null);
    }
}
