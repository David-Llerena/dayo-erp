package com.dayo.erp.ventas.notacredito;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.ventas.notacredito.dto.NotaCreditoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notas-credito")
@RequiredArgsConstructor
@Tag(name = "Notas de credito")
public class NotaCreditoController {

    private final NotaCreditoService service;

    @GetMapping("/venta/{ventaId}")
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<List<NotaCreditoDtos.Detalle>> porVenta(@PathVariable Long ventaId) {
        return ApiResponse.ok(service.listarPorVenta(ventaId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_VENTA_VER')")
    public ApiResponse<NotaCreditoDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_NOTA_CREDITO_GESTIONAR')")
    public ApiResponse<NotaCreditoDtos.Detalle> crear(@Valid @RequestBody NotaCreditoDtos.CrearRequest req) {
        return ApiResponse.ok("Nota de credito emitida", service.crear(req));
    }
}
