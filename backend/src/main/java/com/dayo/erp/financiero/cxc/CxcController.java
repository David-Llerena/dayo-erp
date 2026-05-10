package com.dayo.erp.financiero.cxc;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.financiero.cxc.dto.CxcDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cxc")
@RequiredArgsConstructor
@Tag(name = "Cuentas por cobrar")
public class CxcController {

    private final CxcService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CXC_VER')")
    public ApiResponse<List<CxcDtos.CxcDetalle>> buscar(
        @RequestParam(required = false) Long clienteId,
        @RequestParam(required = false) String estado
    ) {
        return ApiResponse.ok(service.buscar(clienteId, estado));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CXC_VER')")
    public ApiResponse<CxcDtos.CxcDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/{id}/cobros")
    @PreAuthorize("hasAuthority('PERM_CXC_VER')")
    public ApiResponse<List<CxcDtos.CobroDetalle>> cobros(@PathVariable Long id) {
        return ApiResponse.ok(service.listarCobros(id));
    }

    @PostMapping("/{id}/cobro")
    @PreAuthorize("hasAuthority('PERM_CXC_COBRAR')")
    public ApiResponse<CxcDtos.CobroDetalle> registrarCobro(
        @PathVariable Long id, @Valid @RequestBody CxcDtos.RegistrarCobroRequest req
    ) {
        return ApiResponse.ok("Cobro registrado", service.registrarCobro(id, req));
    }
}
