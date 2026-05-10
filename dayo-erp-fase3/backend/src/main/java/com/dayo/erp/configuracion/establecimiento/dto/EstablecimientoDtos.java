package com.dayo.erp.configuracion.establecimiento.dto;

import com.dayo.erp.configuracion.establecimiento.Establecimiento;
import com.dayo.erp.configuracion.puntoemision.PuntoEmision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import java.util.List;

public class EstablecimientoDtos {

    @Builder
    public record PuntoEmisionDto(Long id, Long establecimientoId, String codigo, String descripcion, Boolean activo) {
        public static PuntoEmisionDto from(PuntoEmision p) {
            return PuntoEmisionDto.builder()
                .id(p.getId()).establecimientoId(p.getEstablecimientoId())
                .codigo(p.getCodigo()).descripcion(p.getDescripcion()).activo(p.getActivo())
                .build();
        }
    }

    @Builder
    public record Detalle(
        Long id, Long empresaId, Long sucursalId, String codigo, String nombre,
        String direccion, Boolean activo, List<PuntoEmisionDto> puntosEmision
    ) {
        public static Detalle from(Establecimiento e, List<PuntoEmision> puntos) {
            return Detalle.builder()
                .id(e.getId()).empresaId(e.getEmpresaId()).sucursalId(e.getSucursalId())
                .codigo(e.getCodigo()).nombre(e.getNombre()).direccion(e.getDireccion())
                .activo(e.getActivo())
                .puntosEmision(puntos.stream().map(PuntoEmisionDto::from).toList())
                .build();
        }
    }

    public record CrearEstablecimientoRequest(
        @NotBlank @Pattern(regexp = "\\d{3}", message = "Codigo debe ser 3 digitos") String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @NotBlank @Size(max = 300) String direccion,
        Long sucursalId
    ) {}

    public record EditarEstablecimientoRequest(
        @NotBlank @Size(max = 150) String nombre,
        @NotBlank @Size(max = 300) String direccion,
        Long sucursalId,
        Boolean activo
    ) {}

    public record CrearPuntoEmisionRequest(
        @NotBlank @Pattern(regexp = "\\d{3}", message = "Codigo debe ser 3 digitos") String codigo,
        @NotBlank @Size(max = 150) String descripcion
    ) {}

    public record EditarPuntoEmisionRequest(
        @NotBlank @Size(max = 150) String descripcion,
        Boolean activo
    ) {}

    private EstablecimientoDtos() {}
}
