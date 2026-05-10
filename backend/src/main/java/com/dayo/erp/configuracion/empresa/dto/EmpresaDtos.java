package com.dayo.erp.configuracion.empresa.dto;

import com.dayo.erp.configuracion.empresa.Empresa;
import jakarta.validation.constraints.*;
import lombok.Builder;

public class EmpresaDtos {

    @Builder
    public record Detalle(
        Long id, String ruc, String razonSocial, String nombreComercial,
        String direccionMatriz, String telefono, String email, String sitioWeb,
        Boolean obligadoContabilidad, String contribuyenteEspecial, String agenteRetencion,
        Boolean regimenRimpe, String logoPath, String ambienteSri, String tipoEmision, Boolean activo
    ) {
        public static Detalle from(Empresa e) {
            return Detalle.builder()
                .id(e.getId()).ruc(e.getRuc()).razonSocial(e.getRazonSocial())
                .nombreComercial(e.getNombreComercial()).direccionMatriz(e.getDireccionMatriz())
                .telefono(e.getTelefono()).email(e.getEmail()).sitioWeb(e.getSitioWeb())
                .obligadoContabilidad(e.getObligadoContabilidad())
                .contribuyenteEspecial(e.getContribuyenteEspecial())
                .agenteRetencion(e.getAgenteRetencion()).regimenRimpe(e.getRegimenRimpe())
                .logoPath(e.getLogoPath()).ambienteSri(e.getAmbienteSri())
                .tipoEmision(e.getTipoEmision()).activo(e.getActivo())
                .build();
        }
    }

    public record GuardarRequest(
        @NotBlank @Pattern(regexp = "\\d{13}", message = "RUC debe tener 13 digitos") String ruc,
        @NotBlank @Size(max = 300) String razonSocial,
        @Size(max = 300) String nombreComercial,
        @NotBlank @Size(max = 300) String direccionMatriz,
        @Size(max = 50) String telefono,
        @Email @Size(max = 150) String email,
        @Size(max = 150) String sitioWeb,
        Boolean obligadoContabilidad,
        @Size(max = 20) String contribuyenteEspecial,
        @Size(max = 20) String agenteRetencion,
        Boolean regimenRimpe,
        @Pattern(regexp = "[12]", message = "Ambiente debe ser 1 o 2") String ambienteSri,
        @Pattern(regexp = "[12]", message = "Tipo emision debe ser 1 o 2") String tipoEmision
    ) {}

    private EmpresaDtos() {}
}
