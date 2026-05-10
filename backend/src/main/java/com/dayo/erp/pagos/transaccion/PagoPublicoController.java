package com.dayo.erp.pagos.transaccion;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints publicos para clientes que acceden via link de pago.
 * NO requieren autenticacion: la seguridad la da el token publico de la orden.
 */
@RestController
@RequestMapping("/api/publico/pagos")
@RequiredArgsConstructor
@Tag(name = "Pago publico (cliente final)")
public class PagoPublicoController {

    private final OrdenPagoService service;

    @GetMapping("/{token}")
    public ApiResponse<PagosDtos.InfoPagoPublica> info(@PathVariable String token) {
        return ApiResponse.ok(service.obtenerInfoPublica(token));
    }

    @PostMapping("/{token}/iniciar")
    public ApiResponse<PagosDtos.IniciarPagoResultado> iniciar(@PathVariable String token,
                                                                  @Valid @RequestBody PagosDtos.IniciarPagoPublicoRequest req) {
        return ApiResponse.ok("Pago iniciado", service.iniciarPagoPublico(token, req.pasarelaId()));
    }

    @PostMapping("/{token}/manual")
    public ApiResponse<PagosDtos.TransaccionDetalle> reportarManual(@PathVariable String token,
                                                                       @Valid @RequestBody PagosDtos.ConfirmarManualRequest req) {
        return ApiResponse.ok("Pago manual reportado, esperando confirmacion del comercio",
            service.confirmarManual(token, req));
    }
}
