package com.dayo.erp.configuracion.parametro;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.parametro.dto.ParametroDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
@Tag(name = "Parametros del sistema")
public class ParametroController {

    private final ParametroService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PARAMETRO_VER')")
    public ApiResponse<List<ParametroDtos.Detalle>> listar(@RequestParam(required = false) String grupo) {
        return ApiResponse.ok(service.listar(grupo));
    }

    @GetMapping("/{clave}")
    @PreAuthorize("hasAuthority('PERM_PARAMETRO_VER')")
    public ApiResponse<ParametroDtos.Detalle> obtener(@PathVariable String clave) {
        return ApiResponse.ok(service.obtener(clave));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PARAMETRO_GESTIONAR')")
    public ApiResponse<ParametroDtos.Detalle> actualizar(@PathVariable Long id,
                                                          @Valid @RequestBody ParametroDtos.ActualizarRequest req) {
        return ApiResponse.ok("Parametro actualizado", service.actualizar(id, req));
    }
}
