package com.dayo.erp.security.usuario.dto;

import com.dayo.erp.security.usuario.Usuario;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.time.OffsetDateTime;
import java.util.Set;

public class UsuarioDtos {

    @Builder
    public record Detalle(
        Long id, String username, String email, String nombres, String apellidos, String telefono,
        Boolean activo, Boolean bloqueado, Boolean debeCambiarPassword, Integer intentosFallidos,
        OffsetDateTime ultimoLogin, OffsetDateTime fechaCreacion, Set<String> roles
    ) {
        public static Detalle from(Usuario u) {
            return Detalle.builder()
                .id(u.getId()).username(u.getUsername()).email(u.getEmail())
                .nombres(u.getNombres()).apellidos(u.getApellidos()).telefono(u.getTelefono())
                .activo(u.getActivo()).bloqueado(u.getBloqueado())
                .debeCambiarPassword(u.getDebeCambiarPassword())
                .intentosFallidos(u.getIntentosFallidos())
                .ultimoLogin(u.getUltimoLogin()).fechaCreacion(u.getFechaCreacion())
                .roles(u.getCodigosRoles())
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @Size(max = 20) String telefono,
        Set<Long> rolIds
    ) {}

    public record EditarRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @Size(max = 20) String telefono,
        Boolean activo,
        Set<Long> rolIds
    ) {}

    public record ResetPasswordRequest(@NotBlank @Size(min = 8, max = 100) String nuevoPassword) {}

    private UsuarioDtos() {}
}
