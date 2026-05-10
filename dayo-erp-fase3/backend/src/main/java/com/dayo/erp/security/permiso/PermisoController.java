package com.dayo.erp.security.permiso;

import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
@Tag(name = "Permisos")
public class PermisoController {
    private final PermisoRepository permisoRepo;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PERMISO_VER')")
    public ApiResponse<List<PermisoDto>> listar() {
        return ApiResponse.ok(permisoRepo.findAll().stream().map(PermisoDto::from).toList());
    }
}
