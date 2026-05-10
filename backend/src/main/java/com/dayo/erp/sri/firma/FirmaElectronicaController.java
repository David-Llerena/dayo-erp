package com.dayo.erp.sri.firma;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.sri.dto.FirmaDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/firma")
@RequiredArgsConstructor
@Tag(name = "Firma electronica")
public class FirmaElectronicaController {

    private final FirmaElectronicaService service;

    @GetMapping("/info")
    @PreAuthorize("hasAuthority('PERM_FIRMA_GESTIONAR')")
    public ApiResponse<FirmaDtos.InfoFirma> info() { return ApiResponse.ok(service.obtenerActiva()); }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_FIRMA_GESTIONAR')")
    public ApiResponse<List<FirmaDtos.InfoFirma>> listar() { return ApiResponse.ok(service.listar()); }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PERM_FIRMA_GESTIONAR')")
    public ApiResponse<FirmaDtos.InfoFirma> subir(@RequestParam("archivo") MultipartFile archivo,
                                                   @RequestParam("password") String password) {
        return ApiResponse.ok("Firma cargada exitosamente", service.subir(archivo, password));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_FIRMA_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Firma desactivada", null);
    }
}
