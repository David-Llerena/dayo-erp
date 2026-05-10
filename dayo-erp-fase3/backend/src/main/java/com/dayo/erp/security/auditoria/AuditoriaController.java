package com.dayo.erp.security.auditoria;

import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@Tag(name = "Auditoria")
public class AuditoriaController {

    private final AuditoriaRepository auditoriaRepo;
    private final LoginHistoriaRepository loginRepo;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_AUDITORIA_VER')")
    public ApiResponse<Page<Auditoria>> listar(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(auditoriaRepo.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fecha"))));
    }

    @GetMapping("/logins")
    @PreAuthorize("hasAuthority('PERM_AUDITORIA_VER')")
    public ApiResponse<Page<LoginHistoria>> logins(@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(loginRepo.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fecha"))));
    }
}
