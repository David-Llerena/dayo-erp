package com.dayo.erp.common;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Endpoints de verificacion del sistema")
public class HealthController {

    @GetMapping
    @Operation(summary = "Verifica que el backend esta arriba")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok("Dayo ERP backend OK", Map.of(
            "service", "dayo-erp",
            "version", "0.1.0",
            "phase", "Fase 0 - Base tecnica"
        ));
    }
}
