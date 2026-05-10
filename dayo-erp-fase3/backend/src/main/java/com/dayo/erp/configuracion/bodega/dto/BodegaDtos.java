package com.dayo.erp.configuracion.bodega.dto;

import com.dayo.erp.configuracion.bodega.Bodega;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class BodegaDtos {

    @Builder
    public record Detalle(Long id, Long sucursalId, String codigo, String nombre,
                          String direccion, Boolean esPrincipal, Boolean activo) {
        public static Detalle from(Bodega b) {
            return Detalle.builder()
                .id(b.getId()).sucursalId(b.getSucursalId()).codigo(b.getCodigo())
                .nombre(b.getNombre()).direccion(b.getDireccion())
                .esPrincipal(b.getEsPrincipal()).activo(b.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @NotNull Long sucursalId,
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String direccion,
        Boolean esPrincipal
    ) {}

    public record EditarRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String direccion,
        Boolean esPrincipal,
        Boolean activo
    ) {}

    private BodegaDtos() {}
}
