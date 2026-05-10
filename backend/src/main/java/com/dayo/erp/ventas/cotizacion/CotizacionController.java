package com.dayo.erp.ventas.cotizacion;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.ventas.cotizacion.dto.CotizacionDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cotizaciones")
@RequiredArgsConstructor
@Tag(name = "Cotizaciones")
public class CotizacionController {

    private final CotizacionService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<Page<CotizacionDtos.Detalle>> buscar(
        @RequestParam(required = false) Long clienteId,
        @RequestParam(required = false) String estado,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(clienteId, estado, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<CotizacionDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_VENTA_GESTIONAR')")
    public ApiResponse<CotizacionDtos.Detalle> crear(@Valid @RequestBody CotizacionDtos.CrearRequest req) {
        return ApiResponse.ok("Cotizacion creada", service.crear(req));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_VENTA_GESTIONAR')")
    public ApiResponse<CotizacionDtos.Detalle> anular(@PathVariable Long id) {
        return ApiResponse.ok("Cotizacion anulada", service.anular(id));
    }
}
