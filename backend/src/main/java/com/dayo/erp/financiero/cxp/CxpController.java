package com.dayo.erp.financiero.cxp;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.financiero.cxp.dto.CxpDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cxp")
@RequiredArgsConstructor
@Tag(name = "Cuentas por pagar")
public class CxpController {

    private final CxpService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CXP_VER')")
    public ApiResponse<List<CxpDtos.CxpDetalle>> buscar(
        @RequestParam(required = false) Long proveedorId,
        @RequestParam(required = false) String estado
    ) {
        return ApiResponse.ok(service.buscar(proveedorId, estado));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CXP_VER')")
    public ApiResponse<CxpDtos.CxpDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/{id}/pagos")
    @PreAuthorize("hasAuthority('PERM_CXP_VER')")
    public ApiResponse<List<CxpDtos.PagoDetalle>> pagos(@PathVariable Long id) {
        return ApiResponse.ok(service.listarPagos(id));
    }

    @PostMapping("/{id}/pago")
    @PreAuthorize("hasAuthority('PERM_CXP_PAGAR')")
    public ApiResponse<CxpDtos.PagoDetalle> registrarPago(@PathVariable Long id,
                                                            @Valid @RequestBody CxpDtos.RegistrarPagoRequest req) {
        return ApiResponse.ok("Pago registrado", service.registrarPago(id, req));
    }
}
