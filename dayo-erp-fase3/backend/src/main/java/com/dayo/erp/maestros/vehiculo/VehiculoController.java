package com.dayo.erp.maestros.vehiculo;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.vehiculo.dto.VehiculoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
@Tag(name = "Catalogo vehicular")
public class VehiculoController {

    private final VehiculoService service;

    @GetMapping("/marcas")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<VehiculoDtos.MarcaDto>> listarMarcas() { return ApiResponse.ok(service.listarMarcas()); }

    @GetMapping("/marcas/{id}/modelos")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<VehiculoDtos.ModeloDto>> listarModelos(@PathVariable Long id) {
        return ApiResponse.ok(service.listarModelos(id));
    }

    @PostMapping("/marcas")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<VehiculoDtos.MarcaDto> crearMarca(@Valid @RequestBody VehiculoDtos.CrearMarcaRequest req) {
        return ApiResponse.ok("Marca creada", service.crearMarca(req));
    }

    @PutMapping("/marcas/{id}")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<VehiculoDtos.MarcaDto> editarMarca(@PathVariable Long id, @Valid @RequestBody VehiculoDtos.CrearMarcaRequest req) {
        return ApiResponse.ok("Marca actualizada", service.editarMarca(id, req));
    }

    @DeleteMapping("/marcas/{id}")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<Void> eliminarMarca(@PathVariable Long id) {
        service.eliminarMarca(id);
        return ApiResponse.ok("Marca eliminada", null);
    }

    @PostMapping("/modelos")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<VehiculoDtos.ModeloDto> crearModelo(@Valid @RequestBody VehiculoDtos.CrearModeloRequest req) {
        return ApiResponse.ok("Modelo creado", service.crearModelo(req));
    }

    @PutMapping("/modelos/{id}")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<VehiculoDtos.ModeloDto> editarModelo(@PathVariable Long id, @Valid @RequestBody VehiculoDtos.EditarModeloRequest req) {
        return ApiResponse.ok("Modelo actualizado", service.editarModelo(id, req));
    }

    @DeleteMapping("/modelos/{id}")
    @PreAuthorize("hasAuthority('PERM_VEHICULO_GESTIONAR')")
    public ApiResponse<Void> eliminarModelo(@PathVariable Long id) {
        service.eliminarModelo(id);
        return ApiResponse.ok("Modelo eliminado", null);
    }
}
