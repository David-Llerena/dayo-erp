package com.dayo.erp.contabilidad.asiento;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.contabilidad.asiento.dto.AsientoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/asientos")
@RequiredArgsConstructor
@Tag(name = "Asientos contables")
public class AsientoController {

    private final AsientoService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<Page<AsientoDtos.AsientoDetalle>> buscar(
        @RequestParam(required = false) String tipo,
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(required = false) Long periodoId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(tipo, estado, desde, hasta, periodoId, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<AsientoDtos.AsientoDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_ASIENTO_MANUAL')")
    public ApiResponse<AsientoDtos.AsientoDetalle> crearManual(
        @Valid @RequestBody AsientoDtos.AsientoManualRequest req
    ) {
        return ApiResponse.ok("Asiento contabilizado", service.crearManual(req));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_ASIENTO_MANUAL')")
    public ApiResponse<AsientoDtos.AsientoDetalle> anular(
        @PathVariable Long id, @Valid @RequestBody AsientoDtos.AnularRequest req
    ) {
        return ApiResponse.ok("Asiento anulado", service.anular(id, req));
    }
}
