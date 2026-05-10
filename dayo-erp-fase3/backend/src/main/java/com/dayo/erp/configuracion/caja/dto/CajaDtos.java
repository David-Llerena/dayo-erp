package com.dayo.erp.configuracion.caja.dto;

import com.dayo.erp.configuracion.caja.Caja;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class CajaDtos {

    @Builder
    public record Detalle(Long id, Long sucursalId, String codigo, String nombre,
                          String descripcion, Boolean activo) {
        public static Detalle from(Caja c) {
            return Detalle.builder()
                .id(c.getId()).sucursalId(c.getSucursalId()).codigo(c.getCodigo())
                .nombre(c.getNombre()).descripcion(c.getDescripcion()).activo(c.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @NotNull Long sucursalId,
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String descripcion
    ) {}

    public record EditarRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String descripcion,
        Boolean activo
    ) {}

    private CajaDtos() {}
}
