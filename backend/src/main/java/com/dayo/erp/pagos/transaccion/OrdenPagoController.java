package com.dayo.erp.pagos.transaccion;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ordenes-pago")
@RequiredArgsConstructor
@Tag(name = "Ordenes de pago")
public class OrdenPagoController {

    private final OrdenPagoService ordenService;
    private final ConciliacionService conciliacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<Page<PagosDtos.OrdenDetalle>> buscar(
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) Long clienteId,
        @RequestParam(required = false) String documentoTipo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(ordenService.buscar(estado, clienteId, documentoTipo, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<PagosDtos.OrdenDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(ordenService.obtener(id));
    }

    @GetMapping("/{id}/transacciones")
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<List<PagosDtos.TransaccionDetalle>> transacciones(@PathVariable Long id) {
        return ApiResponse.ok(ordenService.transaccionesPorOrden(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PAGOS_GENERAR')")
    public ApiResponse<PagosDtos.OrdenDetalle> crear(@Valid @RequestBody PagosDtos.CrearOrdenRequest req) {
        return ApiResponse.ok("Orden creada", ordenService.crear(req));
    }

    @PostMapping("/desde-cxc")
    @PreAuthorize("hasAuthority('PERM_PAGOS_GENERAR')")
    public ApiResponse<PagosDtos.OrdenDetalle> crearDesdeCxc(@Valid @RequestBody PagosDtos.CrearDesdeCxcRequest req) {
        return ApiResponse.ok("Orden creada desde CxC", ordenService.crearDesdeCxc(req));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('PERM_PAGOS_ANULAR')")
    public ApiResponse<PagosDtos.OrdenDetalle> anular(@PathVariable Long id) {
        return ApiResponse.ok("Orden anulada", ordenService.anular(id));
    }

    @PostMapping("/transaccion/{id}/simular-confirmacion")
    @PreAuthorize("hasAuthority('PERM_PAGOS_CONCILIAR')")
    public ApiResponse<PagosDtos.TransaccionDetalle> simular(@PathVariable Long id,
                                                                @RequestParam boolean aprobar) {
        return ApiResponse.ok(aprobar ? "Aprobada (simulada)" : "Rechazada (simulada)",
            ordenService.simularConfirmacion(id, aprobar));
    }

    // ===== Conciliacion =====
    @GetMapping("/conciliacion/pendientes")
    @PreAuthorize("hasAuthority('PERM_PAGOS_VER')")
    public ApiResponse<List<PagosDtos.TransaccionDetalle>> pendientes() {
        return ApiResponse.ok(conciliacionService.pendientesConciliar());
    }

    @PostMapping("/conciliacion/{transaccionId}")
    @PreAuthorize("hasAuthority('PERM_PAGOS_CONCILIAR')")
    public ApiResponse<PagosDtos.TransaccionDetalle> conciliar(@PathVariable Long transaccionId) {
        return ApiResponse.ok("Transaccion conciliada",
            conciliacionService.conciliar(transaccionId));
    }

    @PostMapping("/conciliacion/{transaccionId}/confirmar-manual")
    @PreAuthorize("hasAuthority('PERM_PAGOS_CONCILIAR')")
    public ApiResponse<PagosDtos.TransaccionDetalle> confirmarManual(@PathVariable Long transaccionId) {
        return ApiResponse.ok("Confirmada y conciliada",
            conciliacionService.confirmarYConciliarManual(transaccionId));
    }
}
