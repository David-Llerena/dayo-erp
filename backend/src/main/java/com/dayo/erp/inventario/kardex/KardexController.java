package com.dayo.erp.inventario.kardex;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.inventario.kardex.dto.KardexDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/kardex")
@RequiredArgsConstructor
@Tag(name = "Kardex")
public class KardexController {

    private final KardexService service;

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAuthority('PERM_INVENTARIO_VER')")
    public ApiResponse<Page<KardexDtos.KardexLinea>> consultar(
        @PathVariable Long productoId,
        @RequestParam(required = false) Long bodegaId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int size
    ) {
        return ApiResponse.ok(service.consultar(productoId, bodegaId, desde, hasta, page, size));
    }
}
