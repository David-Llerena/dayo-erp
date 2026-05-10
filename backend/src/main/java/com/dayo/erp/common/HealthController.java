package com.dayo.erp.common;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health checks separados por proposito.
 *
 * Patron Kubernetes / load balancers modernos:
 * - /api/health/liveness  -> "estoy vivo, no me reinicies". Solo responde 200 si la JVM
 *                              esta corriendo. NO toca DB ni recursos externos.
 * - /api/health/readiness -> "estoy listo para recibir trafico". Verifica DB y recursos.
 *                              Si esto falla, el LB deja de mandar trafico hasta que se recupere.
 * - /api/health           -> endpoint legacy compatible con monitoring que ya consultaba esta ruta.
 *
 * Por que separados:
 * - Si /readiness falla porque la DB se reinicio, NO queremos que k8s mate el pod
 *   (sigue vivo, solo necesita esperar). Solo dejamos de enviarle trafico.
 * - Si /liveness falla, si queremos reiniciar el pod (algo grave pasa).
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Health", description = "Verificacion de estado del sistema")
public class HealthController {

    @PersistenceContext
    private EntityManager em;

    @Value("${app.version:unknown}")
    private String appVersion;

    @Value("${app.phase:unknown}")
    private String appPhase;

    /**
     * Liveness: la JVM esta corriendo y respondiendo. No hace I/O.
     * Si responde 200, el orquestador NO reinicia el pod.
     */
    @GetMapping("/liveness")
    @Operation(summary = "Liveness probe - la JVM esta viva")
    public ApiResponse<Map<String, Object>> liveness() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("timestamp", OffsetDateTime.now().toString());
        return ApiResponse.ok(data);
    }

    /**
     * Readiness: la app puede atender requests reales. Verifica recursos criticos.
     * Si falla, devuelve 503 y el LB deja de mandar trafico hasta que se recupere.
     */
    @GetMapping("/readiness")
    @Operation(summary = "Readiness probe - la app puede atender trafico")
    public ResponseEntity<ApiResponse<Map<String, Object>>> readiness() {
        Map<String, Object> checks = new LinkedHashMap<>();
        boolean allOk = true;

        // Check 1: Base de datos responde a un SELECT 1
        try {
            long start = System.currentTimeMillis();
            em.createNativeQuery("SELECT 1").getSingleResult();
            long elapsed = System.currentTimeMillis() - start;
            checks.put("database", Map.of("status", "UP", "latencyMs", elapsed));
            if (elapsed > 1000) {
                log.warn("Readiness: DB lenta ({} ms)", elapsed);
            }
        } catch (Exception e) {
            log.error("Readiness: DB no responde", e);
            checks.put("database", Map.of("status", "DOWN", "error", e.getClass().getSimpleName()));
            allOk = false;
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", allOk ? "UP" : "DOWN");
        data.put("timestamp", OffsetDateTime.now().toString());
        data.put("checks", checks);

        if (allOk) {
            return ResponseEntity.ok(ApiResponse.ok(data));
        } else {
            // 503 Service Unavailable es la respuesta correcta para readiness fallida
            return ResponseEntity.status(503).body(ApiResponse.error("Readiness failed", data));
        }
    }

    /**
     * Endpoint legacy que ya estaba en uso. Equivale a liveness con info adicional.
     */
    @GetMapping
    @Operation(summary = "Health basico (legacy, equivalente a liveness con info)")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok("Dayo ERP backend OK", Map.of(
            "service", "dayo-erp",
            "version", appVersion,
            "phase", appPhase,
            "timestamp", OffsetDateTime.now().toString()
        ));
    }
}
