package com.dayo.erp.caja;

import com.dayo.erp.caja.dto.CajaDtos;
import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/caja")
@RequiredArgsConstructor
@Tag(name = "Caja")
public class CajaController {

    private final CajaService service;

    @GetMapping("/mi-apertura")
    @PreAuthorize("hasAuthority('PERM_CAJA_OPERAR')")
    public ApiResponse<CajaDtos.AperturaDetalle> miApertura() {
        return ApiResponse.ok(service.miAperturaActiva());
    }

    @GetMapping("/aperturas")
    @PreAuthorize("hasAuthority('PERM_CAJA_VER')")
    public ApiResponse<Page<CajaDtos.AperturaDetalle>> aperturas(
        @RequestParam(required = false) Long cajaId,
        @RequestParam(required = false) String estado,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(cajaId, estado, page, size));
    }

    @GetMapping("/apertura/{id}")
    @PreAuthorize("hasAuthority('PERM_CAJA_VER')")
    public ApiResponse<CajaDtos.AperturaDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/apertura/{id}/movimientos")
    @PreAuthorize("hasAuthority('PERM_CAJA_VER')")
    public ApiResponse<List<CajaDtos.MovimientoDetalle>> movimientos(@PathVariable Long id) {
        return ApiResponse.ok(service.listarMovimientos(id));
    }

    @PostMapping("/abrir")
    @PreAuthorize("hasAuthority('PERM_CAJA_OPERAR')")
    public ApiResponse<CajaDtos.AperturaDetalle> abrir(@Valid @RequestBody CajaDtos.AbrirRequest req) {
        return ApiResponse.ok("Caja abierta", service.abrir(req));
    }

    @PostMapping("/apertura/{id}/cerrar")
    @PreAuthorize("hasAuthority('PERM_CAJA_OPERAR')")
    public ApiResponse<CajaDtos.AperturaDetalle> cerrar(@PathVariable Long id,
                                                         @Valid @RequestBody CajaDtos.CerrarRequest req) {
        return ApiResponse.ok("Caja cerrada", service.cerrar(id, req));
    }

    @PostMapping("/apertura/{id}/movimiento")
    @PreAuthorize("hasAuthority('PERM_CAJA_OPERAR')")
    public ApiResponse<CajaDtos.MovimientoDetalle> movimiento(
        @PathVariable Long id, @Valid @RequestBody CajaDtos.MovimientoManualRequest req
    ) {
        return ApiResponse.ok("Movimiento registrado", service.movimientoManual(id, req));
    }
}
