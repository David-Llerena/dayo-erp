package com.dayo.erp.bancos.conciliacion;

import com.dayo.erp.bancos.conciliacion.dto.ConciliacionDtos;
import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/conciliaciones-bancarias")
@RequiredArgsConstructor
@Tag(name = "Conciliacion bancaria")
public class ConciliacionBancariaController {

    private final ConciliacionBancariaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<Page<ConciliacionDtos.ConciliacionDetalle>> buscar(
        @RequestParam(required = false) Long cuentaId,
        @RequestParam(required = false) String estado,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(cuentaId, estado, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<ConciliacionDtos.ConciliacionDetalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/{id}/lineas")
    @PreAuthorize("hasAuthority('PERM_BANCO_VER')")
    public ApiResponse<List<ConciliacionDtos.LineaExtracto>> lineas(@PathVariable Long id) {
        return ApiResponse.ok(service.lineas(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<ConciliacionDtos.ConciliacionDetalle> crear(
        @Valid @RequestBody ConciliacionDtos.CrearConciliacionRequest req
    ) {
        return ApiResponse.ok("Conciliacion creada", service.crear(req));
    }

    @PostMapping("/{id}/lineas")
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<List<ConciliacionDtos.LineaExtracto>> agregarLineas(
        @PathVariable Long id,
        @Valid @RequestBody ConciliacionDtos.AgregarLineasBatchRequest req
    ) {
        return ApiResponse.ok("Lineas agregadas", service.agregarLineas(id, req));
    }

    @PostMapping("/{id}/auto-match")
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<ConciliacionDtos.ConciliacionDetalle> autoMatch(@PathVariable Long id) {
        return ApiResponse.ok("Auto-match ejecutado", service.autoMatch(id));
    }

    @PostMapping("/{id}/match")
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<ConciliacionDtos.LineaExtracto> matchearManual(
        @PathVariable Long id,
        @Valid @RequestBody ConciliacionDtos.MatchearRequest req
    ) {
        return ApiResponse.ok("Linea matcheada", service.matchearManual(id, req));
    }

    @PostMapping("/{id}/lineas/{lineaId}/no-encontrado")
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<ConciliacionDtos.LineaExtracto> noEncontrado(
        @PathVariable Long id, @PathVariable Long lineaId,
        @RequestParam(defaultValue = "false") boolean ignorar
    ) {
        return ApiResponse.ok(service.marcarLineaNoEncontrada(id, lineaId, ignorar));
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAuthority('PERM_BANCO_CONCILIAR')")
    public ApiResponse<ConciliacionDtos.ConciliacionDetalle> cerrar(
        @PathVariable Long id, @Valid @RequestBody ConciliacionDtos.CerrarRequest req
    ) {
        return ApiResponse.ok("Conciliacion cerrada", service.cerrar(id, req));
    }
}
