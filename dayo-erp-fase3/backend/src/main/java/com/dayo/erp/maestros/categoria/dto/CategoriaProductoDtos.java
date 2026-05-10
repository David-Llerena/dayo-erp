package com.dayo.erp.maestros.categoria.dto;

import com.dayo.erp.maestros.categoria.CategoriaProducto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import java.util.List;

public class CategoriaProductoDtos {

    @Builder
    public record Detalle(Long id, String nombre, Long padreId, String descripcion, Boolean activo) {
        public static Detalle from(CategoriaProducto c) {
            return Detalle.builder().id(c.getId()).nombre(c.getNombre()).padreId(c.getPadreId())
                .descripcion(c.getDescripcion()).activo(c.getActivo()).build();
        }
    }

    @Builder
    public record Nodo(Long id, String nombre, String descripcion, Boolean activo, List<Nodo> hijos) {}

    public record GuardarRequest(
        @NotBlank @Size(max = 150) String nombre,
        Long padreId,
        @Size(max = 300) String descripcion,
        Boolean activo
    ) {}

    private CategoriaProductoDtos() {}
}
