package com.dayo.erp.security.auth;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.security.auth.dto.LoginRequest;
import com.dayo.erp.security.auth.dto.LoginResponse;
import com.dayo.erp.security.auth.dto.RefreshRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login con username y password")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login exitoso", authService.login(req));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar access token")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ApiResponse.ok("Token renovado", authService.refresh(req));
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado")
    public ApiResponse<LoginResponse.UsuarioSesionDto> me(Authentication auth) {
        return ApiResponse.ok(authService.me(auth.getName()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesion")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok("Sesion cerrada", null);
    }
}
