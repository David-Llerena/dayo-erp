package com.dayo.erp.configuracion.parametro.dto;

import com.dayo.erp.configuracion.parametro.Parametro;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class ParametroDtos {

    @Builder
    public record Detalle(Long id, String clave, String valor, String descripcion,
                          String tipoDato, String grupo, Boolean editable) {
        public static Detalle from(Parametro p) {
            return Detalle.builder()
                .id(p.getId()).clave(p.getClave()).valor(p.getValor())
                .descripcion(p.getDescripcion()).tipoDato(p.getTipoDato())
                .grupo(p.getGrupo()).editable(p.getEditable())
                .build();
        }
    }

    public record ActualizarRequest(@Size(max = 500) String valor) {}

    private ParametroDtos() {}
}
