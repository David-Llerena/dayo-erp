package com.dayo.erp.maestros.proveedor.dto;

import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.dto.PersonaDtos;
import com.dayo.erp.maestros.proveedor.Proveedor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;

public class ProveedorDtos {

    @Builder
    public record Detalle(
        Long id, Long personaId, String tipoIdentificacion, String identificacion,
        String razonSocial, String nombreComercial, String email, String telefono, String celular,
        String direccion, String ciudad, String provincia,
        String contactoComercial, String telefonoContacto, String emailContacto,
        Integer plazoPagoDias, String cuentaContable, String observaciones, Boolean activo
    ) {
        public static Detalle from(Proveedor pr, Persona p) {
            return Detalle.builder()
                .id(pr.getId()).personaId(p.getId())
                .tipoIdentificacion(p.getTipoIdentificacion()).identificacion(p.getIdentificacion())
                .razonSocial(p.getRazonSocial()).nombreComercial(p.getNombreComercial())
                .email(p.getEmail()).telefono(p.getTelefono()).celular(p.getCelular())
                .direccion(p.getDireccion()).ciudad(p.getCiudad()).provincia(p.getProvincia())
                .contactoComercial(pr.getContactoComercial()).telefonoContacto(pr.getTelefonoContacto())
                .emailContacto(pr.getEmailContacto()).plazoPagoDias(pr.getPlazoPagoDias())
                .cuentaContable(pr.getCuentaContable()).observaciones(pr.getObservaciones())
                .activo(p.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @Valid @NotNull PersonaDtos.CrearRequest persona,
        @Size(max = 200) String contactoComercial,
        @Size(max = 50) String telefonoContacto,
        @Email @Size(max = 150) String emailContacto,
        @PositiveOrZero Integer plazoPagoDias,
        @Size(max = 20) String cuentaContable,
        @Size(max = 500) String observaciones
    ) {}

    public record EditarRequest(
        @Valid PersonaDtos.EditarRequest persona,
        @Size(max = 200) String contactoComercial,
        @Size(max = 50) String telefonoContacto,
        @Email @Size(max = 150) String emailContacto,
        @PositiveOrZero Integer plazoPagoDias,
        @Size(max = 20) String cuentaContable,
        @Size(max = 500) String observaciones
    ) {}

    private ProveedorDtos() {}
}
