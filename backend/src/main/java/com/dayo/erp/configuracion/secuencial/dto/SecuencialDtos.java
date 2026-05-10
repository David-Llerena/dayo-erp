package com.dayo.erp.configuracion.secuencial.dto;

import com.dayo.erp.configuracion.secuencial.Secuencial;
import jakarta.validation.constraints.*;
import lombok.Builder;

public class SecuencialDtos {

    @Builder
    public record Detalle(
        Long id, Long empresaId, String establecimiento, String puntoEmision,
        String tipoComprobante, String ambiente, Long secuenciaActual, Boolean activo,
        String siguienteNumero
    ) {
        public static Detalle from(Secuencial s) {
            return Detalle.builder()
                .id(s.getId()).empresaId(s.getEmpresaId())
                .establecimiento(s.getEstablecimiento()).puntoEmision(s.getPuntoEmision())
                .tipoComprobante(s.getTipoComprobante()).ambiente(s.getAmbiente())
                .secuenciaActual(s.getSecuenciaActual()).activo(s.getActivo())
                .siguienteNumero(s.numeroFormateado(s.getSecuenciaActual() + 1))
                .build();
        }
    }

    public record CrearRequest(
        @NotBlank @Pattern(regexp = "\\d{3}") String establecimiento,
        @NotBlank @Pattern(regexp = "\\d{3}") String puntoEmision,
        @NotBlank @Pattern(regexp = "\\d{2}") String tipoComprobante,
        @NotBlank @Pattern(regexp = "[12]") String ambiente,
        @NotNull @Min(0) Long secuenciaInicial
    ) {}

    public record AjustarRequest(
        @NotNull @Min(0) Long nuevaSecuencia,
        @NotBlank String motivo
    ) {}

    public record SiguienteResponse(
        Long secuencialId, Long secuencia, String numeroFormateado
    ) {}

    private SecuencialDtos() {}
}
