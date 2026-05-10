package com.dayo.erp.maestros.unidadmedida.dto;

import com.dayo.erp.maestros.unidadmedida.UnidadMedida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class UnidadMedidaDtos {

    @Builder
    public record Detalle(Long id, String codigo, String nombre, Boolean permiteDecimales, Boolean activo) {
        public static Detalle from(UnidadMedida u) {
            return Detalle.builder().id(u.getId()).codigo(u.getCodigo()).nombre(u.getNombre())
                .permiteDecimales(u.getPermiteDecimales()).activo(u.getActivo()).build();
        }
    }

    public record GuardarRequest(
        @NotBlank @Size(max = 10) String codigo,
        @NotBlank @Size(max = 100) String nombre,
        Boolean permiteDecimales,
        Boolean activo
    ) {}

    private UnidadMedidaDtos() {}
}
