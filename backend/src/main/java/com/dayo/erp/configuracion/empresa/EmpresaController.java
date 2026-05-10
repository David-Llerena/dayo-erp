package com.dayo.erp.configuracion.empresa;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.empresa.dto.EmpresaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empresa")
@RequiredArgsConstructor
@Tag(name = "Empresa", description = "Datos fiscales de la empresa")
public class EmpresaController {

    private final EmpresaService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<EmpresaDtos.Detalle> obtener() {
        return ApiResponse.ok(service.obtener());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('PERM_EMPRESA_CONFIGURAR')")
    public ApiResponse<EmpresaDtos.Detalle> guardar(@Valid @RequestBody EmpresaDtos.GuardarRequest req) {
        return ApiResponse.ok("Datos de empresa guardados", service.guardar(req));
    }
}
