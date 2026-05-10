package com.dayo.erp.maestros.vendedor.dto;

import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.dto.PersonaDtos;
import com.dayo.erp.maestros.vendedor.Vendedor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;

public class VendedorDtos {

    @Builder
    public record Detalle(
        Long id, Long personaId, String tipoIdentificacion, String identificacion,
        String razonSocial, String email, String telefono, String celular,
        String codigo, Long sucursalId, BigDecimal porcentajeComision, BigDecimal metaMensual, Boolean activo
    ) {
        public static Detalle from(Vendedor v, Persona p) {
            return Detalle.builder()
                .id(v.getId()).personaId(p.getId())
                .tipoIdentificacion(p.getTipoIdentificacion()).identificacion(p.getIdentificacion())
                .razonSocial(p.getRazonSocial()).email(p.getEmail())
                .telefono(p.getTelefono()).celular(p.getCelular())
                .codigo(v.getCodigo()).sucursalId(v.getSucursalId())
                .porcentajeComision(v.getPorcentajeComision()).metaMensual(v.getMetaMensual())
                .activo(v.getActivo())
                .build();
        }
    }

    public record CrearRequest(
        @Valid @NotNull PersonaDtos.CrearRequest persona,
        @NotBlank @Size(max = 20) String codigo,
        Long sucursalId,
        @DecimalMin("0") @DecimalMax("100") BigDecimal porcentajeComision,
        @PositiveOrZero BigDecimal metaMensual
    ) {}

    public record EditarRequest(
        @Valid PersonaDtos.EditarRequest persona,
        Long sucursalId,
        @DecimalMin("0") @DecimalMax("100") BigDecimal porcentajeComision,
        @PositiveOrZero BigDecimal metaMensual,
        Boolean activo
    ) {}

    private VendedorDtos() {}
}
