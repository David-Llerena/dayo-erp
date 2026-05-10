package com.dayo.erp.pagos.webhook;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Webhooks de pasarelas")
public class WebhookController {

    private final WebhookService service;
    private final WebhookRepository repo;

    /**
     * Endpoint publico al que las pasarelas envian eventos. NO requiere autenticacion.
     * La validacion se hace por firma del payload.
     */
    @PostMapping("/{proveedor}")
    public ApiResponse<Void> recibir(@PathVariable String proveedor,
                                       @RequestBody String payload,
                                       HttpServletRequest req) {
        Map<String, String> headers = new HashMap<>();
        var names = req.getHeaderNames();
        while (names.hasMoreElements()) {
            String n = names.nextElement();
            headers.put(n, req.getHeader(n));
        }
        String ip = req.getRemoteAddr();
        log.info("Webhook entrante de {} desde IP {}", proveedor, ip);
        try {
            service.recibir(proveedor.toUpperCase(), payload, headers, ip);
            return ApiResponse.ok("Webhook procesado", null);
        } catch (Exception e) {
            log.error("Error procesando webhook", e);
            // Responder 200 igual para que la pasarela no reintente eternamente,
            // ya quedo registrado el webhook para reintento manual
            return ApiResponse.ok("Webhook recibido", null);
        }
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<Page<PagosDtos.WebhookDetalle>> listar(
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) String proveedor,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        var pag = repo.buscar(estado, proveedor, PageRequest.of(page, Math.min(size, 100)))
            .map(PagosDtos.WebhookDetalle::from);
        return ApiResponse.ok(pag);
    }

    @PostMapping("/{id}/reintentar")
    @PreAuthorize("hasAuthority('PERM_PAGOS_CONCILIAR')")
    public ApiResponse<PagosDtos.WebhookDetalle> reintentar(@PathVariable Long id) {
        return ApiResponse.ok("Webhook reintentado",
            PagosDtos.WebhookDetalle.from(service.reintentar(id)));
    }
}
