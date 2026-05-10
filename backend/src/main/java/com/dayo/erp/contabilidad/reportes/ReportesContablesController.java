package com.dayo.erp.contabilidad.reportes;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.contabilidad.reportes.dto.ReportesDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes-contables")
@RequiredArgsConstructor
@Tag(name = "Reportes contables")
public class ReportesContablesController {

    private final ReportesContablesService service;

    @GetMapping("/libro-diario")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<ReportesDtos.FilaLibroDiario>> libroDiario(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return ApiResponse.ok(service.libroDiario(desde, hasta));
    }

    @GetMapping("/libro-mayor")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<ReportesDtos.LibroMayor> libroMayor(
        @RequestParam Long cuentaId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return ApiResponse.ok(service.libroMayor(cuentaId, desde, hasta));
    }

    @GetMapping("/balance-comprobacion")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<List<ReportesDtos.FilaBalanceComprobacion>> balanceComprobacion(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return ApiResponse.ok(service.balanceComprobacion(desde, hasta));
    }

    @GetMapping("/estado-resultados")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<ReportesDtos.EstadoResultados> estadoResultados(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return ApiResponse.ok(service.estadoResultados(desde, hasta));
    }

    @GetMapping("/balance-general")
    @PreAuthorize("hasAuthority('PERM_CONTABILIDAD_VER')")
    public ApiResponse<ReportesDtos.BalanceGeneral> balanceGeneral(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaCorte
    ) {
        return ApiResponse.ok(service.balanceGeneral(fechaCorte));
    }
}
