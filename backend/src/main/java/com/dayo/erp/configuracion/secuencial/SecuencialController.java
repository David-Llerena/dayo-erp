package com.dayo.erp.configuracion.secuencial;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.secuencial.dto.SecuencialDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/secuenciales")
@RequiredArgsConstructor
@Tag(name = "Secuenciales SRI")
public class SecuencialController {

    private final SecuencialService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_VER')")
    public ApiResponse<List<SecuencialDtos.Detalle>> listar() { return ApiResponse.ok(service.listar()); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_VER')")
    public ApiResponse<SecuencialDtos.Detalle> obtener(@PathVariable Long id) { return ApiResponse.ok(service.obtener(id)); }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_GESTIONAR')")
    public ApiResponse<SecuencialDtos.Detalle> crear(@Valid @RequestBody SecuencialDtos.CrearRequest req) {
        return ApiResponse.ok("Secuencial creado", service.crear(req));
    }

    @PutMapping("/{id}/ajustar")
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_GESTIONAR')")
    public ApiResponse<SecuencialDtos.Detalle> ajustar(@PathVariable Long id,
                                                        @Valid @RequestBody SecuencialDtos.AjustarRequest req) {
        return ApiResponse.ok("Secuencial ajustado", service.ajustar(id, req));
    }

    @PostMapping("/{id}/siguiente")
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_VER')")
    public ApiResponse<SecuencialDtos.SiguienteResponse> siguiente(@PathVariable Long id) {
        return ApiResponse.ok("Secuencial reservado", service.siguiente(id));
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_VER')")
    public ApiResponse<List<HistorialSecuencial>> historial(@PathVariable Long id) {
        return ApiResponse.ok(service.historial(id));
    }
}
