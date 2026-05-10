package com.dayo.erp.compras;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.compras.dto.CompraDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
@Tag(name = "Compras")
public class CompraController {

    private final CompraService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_COMPRA_VER')")
    public ApiResponse<Page<CompraDtos.Detalle>> buscar(
        @RequestParam(required = false) Long proveedorId,
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) Long bodegaId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(proveedorId, estado, bodegaId, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_COMPRA_VER')")
    public ApiResponse<CompraDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_COMPRA_GESTIONAR')")
    public ApiResponse<CompraDtos.Detalle> crear(@Valid @RequestBody CompraDtos.CrearRequest req) {
        return ApiResponse.ok("Compra creada", service.crear(req));
    }

    @PostMapping("/{id}/aplicar")
    @PreAuthorize("hasAuthority('PERM_COMPRA_GESTIONAR')")
    public ApiResponse<CompraDtos.Detalle> aplicar(@PathVariable Long id) {
        return ApiResponse.ok("Compra aplicada", service.aplicar(id));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_COMPRA_GESTIONAR')")
    public ApiResponse<CompraDtos.Detalle> anular(@PathVariable Long id,
                                                    @Valid @RequestBody CompraDtos.AnularRequest req) {
        return ApiResponse.ok("Compra anulada", service.anular(id, req.motivo()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_COMPRA_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminarBorrador(id);
        return ApiResponse.ok("Borrador eliminado", null);
    }
}
