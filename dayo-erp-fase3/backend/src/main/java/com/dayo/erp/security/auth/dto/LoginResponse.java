package com.dayo.erp.security.auth.dto;

import lombok.Builder;
import java.util.Set;

@Builder
public record LoginResponse(
    String accessToken, String refreshToken, String tokenType,
    long expiresIn, UsuarioSesionDto usuario
) {
    @Builder
    public record UsuarioSesionDto(
        Long id, String username, String nombres, String apellidos, String email,
        Boolean debeCambiarPassword, Set<String> roles, Set<String> permisos
    ) {}
}
