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
@RequestMapping("/api/bancos")
@RequiredArgsConstructor
@Tag(name = "Bancos (catalogo)")
public class BancoController {

    private final BancoService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<List<CuentaDtos.BancoDetalle>> listar() {
        return ApiResponse.ok(service.listar());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_GESTIONAR')")
    public ApiResponse<CuentaDtos.BancoDetalle> crear(@Valid @RequestBody CuentaDtos.BancoCrearRequest req) {
        return ApiResponse.ok("Banco creado", service.crear(req));
    }
}
