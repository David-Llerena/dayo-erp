package com.dayo.erp.security.rol.dto;

import com.dayo.erp.security.permiso.PermisoDto;
import com.dayo.erp.security.rol.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import java.util.List;
import java.util.Set;

public class RolDtos {

    @Builder
    public record Detalle(Long id, String codigo, String nombre, String descripcion,
                          Boolean esSistema, Boolean activo, List<PermisoDto> permisos) {
        public static Detalle from(Rol r) {
            return Detalle.builder()
                .id(r.getId()).codigo(r.getCodigo()).nombre(r.getNombre())
                .descripcion(r.getDescripcion()).esSistema(r.getEsSistema()).activo(r.getActivo())
                .permisos(r.getPermisos().stream().map(PermisoDto::from).toList())
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 300) String descripcion,
        Set<Long> permisoIds
    ) {}

    public record EditarRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 300) String descripcion,
        Boolean activo,
        Set<Long> permisoIds
    ) {}

    private RolDtos() {}
}
