package com.dayo.erp.sri.dto;

import com.dayo.erp.sri.firma.FirmaElectronica;
import lombok.Builder;
import java.time.OffsetDateTime;

public class FirmaDtos {

    @Builder
    public record InfoFirma(
        Long id, String nombreFirmante, String cedulaFirmante, String emisor,
        OffsetDateTime fechaEmision, OffsetDateTime fechaCaducidad,
        Boolean activo, Boolean caducada, Boolean caducaPronto, Long diasParaCaducar
    ) {
        public static InfoFirma from(FirmaElectronica f) {
            long dias = java.time.Duration.between(OffsetDateTime.now(), f.getFechaCaducidad()).toDays();
            return InfoFirma.builder()
                .id(f.getId())
                .nombreFirmante(f.getNombreFirmante())
                .cedulaFirmante(f.getCedulaFirmante())
                .emisor(f.getEmisor())
                .fechaEmision(f.getFechaEmision())
                .fechaCaducidad(f.getFechaCaducidad())
                .activo(f.getActivo())
                .caducada(f.estaCaducada())
                .caducaPronto(f.caducaPronto(30))
                .diasParaCaducar(dias)
                .build();
        }
    }

    private FirmaDtos() {}
}
