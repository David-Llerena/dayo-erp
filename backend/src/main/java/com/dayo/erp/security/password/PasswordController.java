package com.dayo.erp.security.password;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.security.password.dto.PasswordDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
@Tag(name = "Password")
public class PasswordController {

    private final PasswordService service;

    @PostMapping("/cambiar")
    public ApiResponse<Void> cambiar(@Valid @RequestBody PasswordDtos.CambiarRequest req, Authentication auth) {
        service.cambiarPassword(auth.getName(), req);
        return ApiResponse.ok("Password actualizado", null);
    }

    @PostMapping("/recuperar")
    public ApiResponse<Void> recuperar(@Valid @RequestBody PasswordDtos.SolicitarRecuperacionRequest req) {
        service.solicitarRecuperacion(req);
        return ApiResponse.ok("Si el email existe, recibira instrucciones para recuperar su contrasena", null);
    }

    @PostMapping("/reset")
    public ApiResponse<Void> reset(@Valid @RequestBody PasswordDtos.ResetRequest req) {
        service.resetearConToken(req);
        return ApiResponse.ok("Password actualizado", null);
    }
}
