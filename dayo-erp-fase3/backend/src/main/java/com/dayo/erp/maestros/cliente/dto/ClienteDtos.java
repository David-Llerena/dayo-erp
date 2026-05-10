package com.dayo.erp.maestros.cliente.dto;

import com.dayo.erp.maestros.cliente.Cliente;
import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.dto.PersonaDtos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;

public class ClienteDtos {

    @Builder
    public record Detalle(
        Long id, Long personaId, String tipoIdentificacion, String identificacion,
        String razonSocial, String nombreComercial, String email, String telefono, String celular,
        String direccion, String ciudad, String provincia,
        String tipoCliente, BigDecimal limiteCredito, Integer diasCredito,
        BigDecimal descuentoDefecto, Long vendedorId, String observaciones,
        Boolean activo
    ) {
        public static Detalle from(Cliente c, Persona p) {
            return Detalle.builder()
                .id(c.getId()).personaId(p.getId())
                .tipoIdentificacion(p.getTipoIdentificacion()).identificacion(p.getIdentificacion())
                .razonSocial(p.getRazonSocial()).nombreComercial(p.getNombreComercial())
                .email(p.getEmail()).telefono(p.getTelefono()).celular(p.getCelular())
                .direccion(p.getDireccion()).ciudad(p.getCiudad()).provincia(p.getProvincia())
                .tipoCliente(c.getTipoCliente()).limiteCredito(c.getLimiteCredito())
                .diasCredito(c.getDiasCredito()).descuentoDefecto(c.getDescuentoDefecto())
                .vendedorId(c.getVendedorId()).observaciones(c.getObservaciones())
                .activo(p.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @Valid @NotNull PersonaDtos.CrearRequest persona,
        @NotBlank String tipoCliente,
        @PositiveOrZero BigDecimal limiteCredito,
        @PositiveOrZero Integer diasCredito,
        @DecimalMin("0") @DecimalMax("100") BigDecimal descuentoDefecto,
        Long vendedorId,
        @Size(max = 500) String observaciones
    ) {}

    public record EditarRequest(
        @Valid PersonaDtos.EditarRequest persona,
        String tipoCliente,
        @PositiveOrZero BigDecimal limiteCredito,
        @PositiveOrZero Integer diasCredito,
        @DecimalMin("0") @DecimalMax("100") BigDecimal descuentoDefecto,
        Long vendedorId,
        @Size(max = 500) String observaciones
    ) {}

    private ClienteDtos() {}
}
