package com.dayo.erp.maestros.persona.dto;

import com.dayo.erp.maestros.persona.Persona;
import jakarta.validation.constraints.*;
import lombok.Builder;

public class PersonaDtos {

    @Builder
    public record Detalle(
        Long id, String tipoIdentificacion, String identificacion, String razonSocial,
        String nombreComercial, String email, String telefono, String celular,
        String direccion, String ciudad, String provincia, Boolean activo
    ) {
        public static Detalle from(Persona p) {
            return Detalle.builder()
                .id(p.getId()).tipoIdentificacion(p.getTipoIdentificacion())
                .identificacion(p.getIdentificacion()).razonSocial(p.getRazonSocial())
                .nombreComercial(p.getNombreComercial()).email(p.getEmail())
                .telefono(p.getTelefono()).celular(p.getCelular()).direccion(p.getDireccion())
                .ciudad(p.getCiudad()).provincia(p.getProvincia()).activo(p.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Pattern(regexp = "\\d{2}") String tipoIdentificacion,
        @NotBlank @Size(max = 20) String identificacion,
        @NotBlank @Size(max = 300) String razonSocial,
        @Size(max = 300) String nombreComercial,
        @Email @Size(max = 150) String email,
        @Size(max = 50) String telefono,
        @Size(max = 50) String celular,
        @Size(max = 300) String direccion,
        @Size(max = 100) String ciudad,
        @Size(max = 100) String provincia
    ) {}

    public record EditarRequest(
        @NotBlank @Size(max = 300) String razonSocial,
        @Size(max = 300) String nombreComercial,
        @Email @Size(max = 150) String email,
        @Size(max = 50) String telefono,
        @Size(max = 50) String celular,
        @Size(max = 300) String direccion,
        @Size(max = 100) String ciudad,
        @Size(max = 100) String provincia,
        Boolean activo
    ) {}

    private PersonaDtos() {}
}
