package com.dayo.erp.security.permiso;

import lombok.Builder;

@Builder
public record PermisoDto(Long id, String codigo, String nombre, String modulo, String descripcion, Boolean activo) {
    public static PermisoDto from(Permiso p) {
        return PermisoDto.builder()
            .id(p.getId()).codigo(p.getCodigo()).nombre(p.getNombre())
            .modulo(p.getModulo()).descripcion(p.getDescripcion()).activo(p.getActivo())
            .build();
    }
}
