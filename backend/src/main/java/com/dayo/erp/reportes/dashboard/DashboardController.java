package com.dayo.erp.reportes.dashboard;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.reportes.dashboard.dto.DashboardDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_DASHBOARD_VER')")
    public ApiResponse<DashboardDtos.DashboardCompleto> obtener() {
        return ApiResponse.ok(service.obtener());
    }
}
