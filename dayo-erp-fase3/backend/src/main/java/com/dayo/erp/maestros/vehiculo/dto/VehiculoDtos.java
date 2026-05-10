package com.dayo.erp.maestros.vehiculo.dto;

import com.dayo.erp.maestros.vehiculo.MarcaVehiculo;
import com.dayo.erp.maestros.vehiculo.ModeloVehiculo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import java.util.List;

public class VehiculoDtos {

    @Builder
    public record ModeloDto(Long id, Long marcaId, String nombre, Boolean activo) {
        public static ModeloDto from(ModeloVehiculo m) {
            return ModeloDto.builder().id(m.getId()).marcaId(m.getMarcaId())
                .nombre(m.getNombre()).activo(m.getActivo()).build();
        }
    }

    @Builder
    public record MarcaDto(Long id, String nombre, String paisOrigen, Boolean activo, List<ModeloDto> modelos) {
        public static MarcaDto from(MarcaVehiculo m, List<ModeloVehiculo> modelos) {
            return MarcaDto.builder()
                .id(m.getId()).nombre(m.getNombre()).paisOrigen(m.getPaisOrigen())
                .activo(m.getActivo())
                .modelos(modelos.stream().map(ModeloDto::from).toList())
                .build();
        }
    }

    public record CrearMarcaRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 80) String paisOrigen,
        Boolean activo
    ) {}

    public record CrearModeloRequest(
        @NotNull Long marcaId,
        @NotBlank @Size(max = 100) String nombre,
        Boolean activo
    ) {}

    public record EditarModeloRequest(
        @NotBlank @Size(max = 100) String nombre,
        Boolean activo
    ) {}

    private VehiculoDtos() {}
}
