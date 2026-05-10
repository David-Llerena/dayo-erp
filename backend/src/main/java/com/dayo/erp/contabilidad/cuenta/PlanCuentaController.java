package com.dayo.erp.contabilidad.cuenta;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.contabilidad.cuenta.dto.CuentaContableDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/plan-cuentas")
@RequiredArgsConstructor
@Tag(name = "Plan de cuentas")
public class PlanCuentaController {

    private final PlanCuentaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<CuentaContableDtos.CuentaDetalle>> listar(
        @RequestParam(required = false) Boolean soloActivas
    ) {
        return ApiResponse.ok(service.listar(soloActivas));
    }

    @GetMapping("/arbol")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<CuentaContableDtos.CuentaArbol>> arbol() {
        return ApiResponse.ok(service.arbol());
    }

    @GetMapping("/movimiento")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<CuentaContableDtos.CuentaDetalle>> cuentasMovimiento() {
        return ApiResponse.ok(service.cuentasMovimiento());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PLAN_CUENTAS_GESTIONAR')")
    public ApiResponse<CuentaContableDtos.CuentaDetalle> crear(
        @Valid @RequestBody CuentaContableDtos.CuentaCrearRequest req
    ) {
        return ApiResponse.ok("Cuenta creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PLAN_CUENTAS_GESTIONAR')")
    public ApiResponse<CuentaContableDtos.CuentaDetalle> editar(
        @PathVariable Long id,
        @Valid @RequestBody CuentaContableDtos.CuentaEditarRequest req
    ) {
        return ApiResponse.ok("Cuenta editada", service.editar(id, req));
    }

    @GetMapping("/defaults")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<CuentaContableDtos.CuentaDefaultDetalle>> listarDefaults() {
        return ApiResponse.ok(service.listarDefaults());
    }

    @PostMapping("/defaults")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_CONFIG')")
    public ApiResponse<CuentaContableDtos.CuentaDefaultDetalle> asignarDefault(
        @Valid @RequestBody CuentaContableDtos.AsignarCuentaDefaultRequest req
    ) {
        return ApiResponse.ok("Cuenta default asignada", service.asignarDefault(req));
    }
}
