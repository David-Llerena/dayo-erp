package com.dayo.erp.inventario.movimiento;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.inventario.movimiento.dto.MovimientoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventario/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos de inventario")
public class MovimientoInventarioController {

    private final MovimientoInventarioService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<Page<MovimientoDtos.MovimientoDetalle>> buscar(
        @RequestParam(required = false) String tipo,
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) Long bodegaId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(tipo, estado, bodegaId, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<MovimientoDtos.MovimientoDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping("/ajuste")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_AJUSTAR')")
    public ApiResponse<MovimientoDtos.MovimientoDetalle> ajuste(
        @Valid @RequestBody MovimientoDtos.CrearAjusteRequest req, Authentication auth
    ) {
        boolean permitirNeg = auth.getAuthorities().stream()
            .anyMatch(a -> "PERM_STOCK_NEGATIVO_PERMITIR".equals(a.getAuthority()));
        return ApiResponse.ok("Ajuste aplicado", service.aplicarAjuste(req, permitirNeg));
    }

    @PostMapping("/transferencia")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_TRANSFERIR')")
    public ApiResponse<MovimientoDtos.MovimientoDetalle> transferencia(
        @Valid @RequestBody MovimientoDtos.CrearTransferenciaRequest req, Authentication auth
    ) {
        boolean permitirNeg = auth.getAuthorities().stream()
            .anyMatch(a -> "PERM_STOCK_NEGATIVO_PERMITIR".equals(a.getAuthority()));
        return ApiResponse.ok("Transferencia aplicada", service.aplicarTransferencia(req, permitirNeg));
    }
}
