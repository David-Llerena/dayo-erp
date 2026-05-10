package com.dayo.erp.inventario.tomafisica;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.inventario.tomafisica.dto.TomaFisicaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventario/toma-fisica")
@RequiredArgsConstructor
@Tag(name = "Toma fisica")
public class TomaFisicaController {

    private final TomaFisicaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<List<TomaFisicaDtos.TomaDetalle>> listar(@RequestParam(required = false) String estado) {
        return ApiResponse.ok(service.listar(estado));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<TomaFisicaDtos.TomaDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/{id}/lineas")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<List<TomaFisicaDtos.LineaDetalle>> lineas(@PathVariable Long id) {
        return ApiResponse.ok(service.obtenerLineas(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_TOMA_FISICA_GESTIONAR')")
    public ApiResponse<TomaFisicaDtos.TomaDetalle> abrir(@Valid @RequestBody TomaFisicaDtos.AbrirRequest req) {
        return ApiResponse.ok("Toma abierta", service.abrir(req));
    }

    @PostMapping("/{id}/conteo")
    @PreAuthorize("hasAuthority('PERM_TOMA_FISICA_GESTIONAR')")
    public ApiResponse<TomaFisicaDtos.LineaDetalle> conteo(
        @PathVariable Long id, @Valid @RequestBody TomaFisicaDtos.RegistrarConteoRequest req
    ) {
        return ApiResponse.ok("Conteo registrado", service.registrarConteo(id, req));
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAuthority('PERM_TOMA_FISICA_GESTIONAR')")
    public ApiResponse<TomaFisicaDtos.TomaDetalle> cerrar(@PathVariable Long id) {
        return ApiResponse.ok("Toma cerrada", service.cerrar(id));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_TOMA_FISICA_GESTIONAR')")
    public ApiResponse<Void> anular(@PathVariable Long id) {
        service.anular(id);
        return ApiResponse.ok("Toma anulada", null);
    }
}
