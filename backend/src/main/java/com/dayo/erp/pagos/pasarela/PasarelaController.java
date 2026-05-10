package com.dayo.erp.pagos.pasarela;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pasarelas")
@RequiredArgsConstructor
@Tag(name = "Pasarelas de pago")
public class PasarelaController {

    private final PasarelaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<List<PagosDtos.PasarelaDetalle>> listar() {
        return ApiResponse.ok(service.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<PagosDtos.PasarelaDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PASARELAS_GESTIONAR')")
    public ApiResponse<PagosDtos.PasarelaDetalle> crear(@Valid @RequestBody PagosDtos.PasarelaCrearRequest req) {
        return ApiResponse.ok("Pasarela creada", service.crear(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PASARELAS_GESTIONAR')")
    public ApiResponse<PagosDtos.PasarelaDetalle> configurar(@PathVariable Long id,
                                                                @Valid @RequestBody PagosDtos.PasarelaConfigurarRequest req) {
        return ApiResponse.ok("Pasarela configurada", service.configurar(id, req));
    }
}
