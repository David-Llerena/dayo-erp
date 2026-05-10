package com.dayo.erp.bancos.movimiento;

import com.dayo.erp.bancos.movimiento.dto.MovimientoDtos;
import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos-bancarios")
@RequiredArgsConstructor
@Tag(name = "Movimientos bancarios")
public class MovimientoBancarioController {

    private final MovimientoBancarioService movService;
    private final TransferenciaService transfService;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<Page<MovimientoDtos.MovimientoDetalle>> buscar(
        @RequestParam Long cuentaId,
        @RequestParam(required = false) String tipo,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(defaultValue = "false") boolean soloNoConciliados,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "30") int size
    ) {
        return ApiResponse.ok(movService.buscar(cuentaId, tipo, desde, hasta, soloNoConciliados, page, size));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_MOVIMIENTO')")
    public ApiResponse<MovimientoDtos.MovimientoDetalle> crear(
        @Valid @RequestBody MovimientoDtos.MovimientoCrearRequest req
    ) {
        return ApiResponse.ok("Movimiento registrado", movService.crearManual(req));
    }

    @GetMapping("/transferencias")
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<List<MovimientoDtos.TransferenciaDetalle>> transferencias() {
        return ApiResponse.ok(transfService.recientes());
    }

    @PostMapping("/transferencias")
    @PreAuthorize("hasAuthority('PERM_BANCO_MOVIMIENTO')")
    public ApiResponse<MovimientoDtos.TransferenciaDetalle> crearTransferencia(
        @Valid @RequestBody MovimientoDtos.TransferenciaCrearRequest req
    ) {
        return ApiResponse.ok("Transferencia creada", transfService.crear(req));
    }
}
