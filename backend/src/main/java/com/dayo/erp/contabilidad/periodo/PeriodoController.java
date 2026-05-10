package com.dayo.erp.contabilidad.periodo;

import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/periodos-contables")
@RequiredArgsConstructor
@Tag(name = "Periodos contables")
public class PeriodoController {

    private final PeriodoService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<PeriodoContable>> listar() {
        return ApiResponse.ok(service.listar());
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAuthority('PERM_PERIODO_CERRAR')")
    public ApiResponse<PeriodoContable> cerrar(@PathVariable Long id) {
        return ApiResponse.ok("Periodo cerrado", service.cerrar(id));
    }

    @PostMapping("/{id}/reabrir")
    @PreAuthorize("hasAuthority('PERM_PERIODO_CERRAR')")
    public ApiResponse<PeriodoContable> reabrir(@PathVariable Long id) {
        return ApiResponse.ok("Periodo reabierto", service.reabrir(id));
    }
}
