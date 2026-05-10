package com.dayo.erp.configuracion.sucursal.dto;

import com.dayo.erp.configuracion.sucursal.Sucursal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class SucursalDtos {

    @Builder
    public record Detalle(
        Long id, Long empresaId, String codigo, String nombre, String direccion,
        String telefono, Boolean esMatriz, Boolean activo
    ) {
        public static Detalle from(Sucursal s) {
            return Detalle.builder()
                .id(s.getId()).empresaId(s.getEmpresaId()).codigo(s.getCodigo())
                .nombre(s.getNombre()).direccion(s.getDireccion()).telefono(s.getTelefono())
                .esMatriz(s.getEsMatriz()).activo(s.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String direccion,
        @Size(max = 50) String telefono,
        Boolean esMatriz
    ) {}

    public record EditarRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 300) String direccion,
        @Size(max = 50) String telefono,
        Boolean esMatriz,
        Boolean activo
    ) {}

    private SucursalDtos() {}
}
