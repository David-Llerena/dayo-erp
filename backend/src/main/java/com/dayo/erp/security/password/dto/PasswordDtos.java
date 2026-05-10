package com.dayo.erp.security.password.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordDtos {

    public record CambiarRequest(
        @NotBlank String passwordActual,
        @NotBlank @Size(min = 8, max = 100) String passwordNuevo
    ) {}

    public record SolicitarRecuperacionRequest(@NotBlank @Email String email) {}

    public record ResetRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 8, max = 100) String passwordNuevo
    ) {}

    private PasswordDtos() {}
}
