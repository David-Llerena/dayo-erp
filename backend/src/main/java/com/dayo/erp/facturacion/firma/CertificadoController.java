package com.dayo.erp.facturacion.firma;

import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/certificado")
@RequiredArgsConstructor
@Tag(name = "Certificado digital")
public class CertificadoController {

    private final CertificadoService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CERTIFICADO_GESTIONAR')")
    public ApiResponse<CertificadoService.CertificadoInfo> obtener() {
        return ApiResponse.ok(service.obtenerActual());
    }

    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('PERM_CERTIFICADO_GESTIONAR')")
    public ApiResponse<CertificadoService.CertificadoInfo> cargar(
        @RequestParam("archivo") MultipartFile archivo,
        @RequestParam("password") String password
    ) {
        return ApiResponse.ok("Certificado cargado", service.cargar(archivo, password));
    }

    @DeleteMapping
    @PreAuthorize("hasAuthority('PERM_CERTIFICADO_GESTIONAR')")
    public ApiResponse<Void> eliminar() {
        service.eliminar();
        return ApiResponse.ok("Certificado eliminado", null);
    }
}
