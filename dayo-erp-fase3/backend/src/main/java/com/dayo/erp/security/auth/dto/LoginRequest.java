package com.dayo.erp.security.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "El usuario es obligatorio") @Size(min = 3, max = 50) String username,
    @NotBlank(message = "La contrasena es obligatoria") @Size(min = 6, max = 100) String password
) {}
