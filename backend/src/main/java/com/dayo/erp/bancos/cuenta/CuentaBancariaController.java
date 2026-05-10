package com.dayo.erp.bancos.cuenta;

import com.dayo.erp.bancos.cuenta.dto.CuentaDtos;
import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cuentas-bancarias")
@RequiredArgsConstructor
@Tag(name = "Cuentas bancarias")
public class CuentaBancariaController {

    private final CuentaBancariaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<List<CuentaDtos.CuentaDetalle>> listar() {
        return ApiResponse.ok(service.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<CuentaDtos.CuentaDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_GESTIONAR')")
    public ApiResponse<CuentaDtos.CuentaDetalle> crear(@Valid @RequestBody CuentaDtos.CuentaCrearRequest req) {
        return ApiResponse.ok("Cuenta creada", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BANCO_GESTIONAR')")
    public ApiResponse<CuentaDtos.CuentaDetalle> editar(@PathVariable Long id,
                                                          @Valid @RequestBody CuentaDtos.CuentaEditarRequest req) {
        return ApiResponse.ok("Cuenta actualizada", service.editar(id, req));
    }
}
