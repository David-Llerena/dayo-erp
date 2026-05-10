package com.dayo.erp.ventas.venta;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.ventas.venta.dto.VentaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@Tag(name = "Ventas")
public class VentaController {

    private final VentaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<Page<VentaDtos.Detalle>> buscar(
        @RequestParam(required = false) Long clienteId,
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) Long aperturaCajaId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(clienteId, estado, aperturaCajaId, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<VentaDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_VENTA_GESTIONAR')")
    public ApiResponse<VentaDtos.Detalle> emitir(@Valid @RequestBody VentaDtos.CrearRequest req,
                                                   Authentication auth) {
        return ApiResponse.ok("Venta emitida", service.emitir(req, auth));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_VENTA_ANULAR')")
    public ApiResponse<VentaDtos.Detalle> anular(@PathVariable Long id,
                                                   @Valid @RequestBody VentaDtos.AnularRequest req) {
        return ApiResponse.ok("Venta anulada", service.anular(id, req.motivo()));
    }
}
