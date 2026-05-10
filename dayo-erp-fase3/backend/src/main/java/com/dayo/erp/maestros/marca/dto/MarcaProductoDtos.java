package com.dayo.erp.maestros.marca.dto;

import com.dayo.erp.maestros.marca.MarcaProducto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class MarcaProductoDtos {

    @Builder
    public record Detalle(Long id, String nombre, String descripcion, Boolean activo) {
        public static Detalle from(MarcaProducto m) {
            return Detalle.builder().id(m.getId()).nombre(m.getNombre())
                .descripcion(m.getDescripcion()).activo(m.getActivo()).build();
        }
    }

    public record GuardarRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String descripcion,
        Boolean activo
    ) {}

    private MarcaProductoDtos() {}
}
