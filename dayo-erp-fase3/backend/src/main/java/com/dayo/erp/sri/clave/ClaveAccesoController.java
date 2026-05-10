package com.dayo.erp.sri.clave;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.configuracion.empresa.EmpresaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/sri/clave-acceso")
@RequiredArgsConstructor
@Tag(name = "Clave de acceso SRI")
public class ClaveAccesoController {

    private final ClaveAccesoGenerator generator;
    private final EmpresaService empresaService;

    public record GenerarRequest(
        @NotBlank @Pattern(regexp = "\\d{2}") String tipoComprobante,
        @NotBlank @Pattern(regexp = "\\d{3}") String establecimiento,
        @NotBlank @Pattern(regexp = "\\d{3}") String puntoEmision,
        @NotNull Long secuencial,
        String fecha
    ) {}

    @PostMapping("/generar")
    @PreAuthorize("hasAuthority('PERM_SECUENCIAL_VER')")
    public ApiResponse<Map<String, String>> generar(@RequestBody GenerarRequest req) {
        var empresa = empresaService.getEmpresaActual();
        LocalDate fecha = req.fecha() != null ? LocalDate.parse(req.fecha()) : LocalDate.now();

        String clave = generator.generar(
            fecha, req.tipoComprobante(), empresa.getRuc(), empresa.getAmbienteSri(),
            req.establecimiento(), req.puntoEmision(), req.secuencial(), empresa.getTipoEmision()
        );

        return ApiResponse.ok("Clave generada", Map.of(
            "claveAcceso", clave,
            "longitud", String.valueOf(clave.length())
        ));
    }

    @GetMapping("/validar/{clave}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Map<String, Boolean>> validar(@PathVariable String clave) {
        return ApiResponse.ok(Map.of("valida", generator.validarClaveAcceso(clave)));
    }
}
