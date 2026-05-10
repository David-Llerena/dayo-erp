package com.dayo.erp.facturacion.comprobante.dto;

import com.dayo.erp.facturacion.comprobante.ComprobanteElectronico;
import com.dayo.erp.facturacion.comprobante.RespuestaSri;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class ComprobanteDtos {

    @Builder
    public record Detalle(
        Long id, String tipoComprobante,
        String documentoTipo, Long documentoId, String documentoNumero,
        String establecimiento, String puntoEmision, String secuencial,
        String numeroCompleto, String claveAcceso,
        String ambiente, String tipoEmision,
        String rucEmisor, String razonSocialEmisor,
        String tipoIdentificacionReceptor, String identificacionReceptor,
        String razonSocialReceptor, String emailReceptor,
        LocalDate fechaEmision,
        BigDecimal totalSinImpuestos, BigDecimal totalDescuento,
        BigDecimal valorIva, BigDecimal valorIce, BigDecimal importeTotal,
        String estado, String motivoRechazo, Integer intentosEnvio,
        String numeroAutorizacion, OffsetDateTime fechaAutorizacion,
        Boolean emailEnviado, OffsetDateTime fechaEmail,
        OffsetDateTime fechaCreacion
    ) {
        public static Detalle from(ComprobanteElectronico c) {
            return Detalle.builder()
                .id(c.getId()).tipoComprobante(c.getTipoComprobante())
                .documentoTipo(c.getDocumentoTipo()).documentoId(c.getDocumentoId())
                .documentoNumero(c.getDocumentoNumero())
                .establecimiento(c.getEstablecimiento()).puntoEmision(c.getPuntoEmision())
                .secuencial(c.getSecuencial()).numeroCompleto(c.getNumeroCompleto())
                .claveAcceso(c.getClaveAcceso())
                .ambiente(c.getAmbiente()).tipoEmision(c.getTipoEmision())
                .rucEmisor(c.getRucEmisor()).razonSocialEmisor(c.getRazonSocialEmisor())
                .tipoIdentificacionReceptor(c.getTipoIdentificacionReceptor())
                .identificacionReceptor(c.getIdentificacionReceptor())
                .razonSocialReceptor(c.getRazonSocialReceptor())
                .emailReceptor(c.getEmailReceptor())
                .fechaEmision(c.getFechaEmision())
                .totalSinImpuestos(c.getTotalSinImpuestos())
                .totalDescuento(c.getTotalDescuento())
                .valorIva(c.getValorIva()).valorIce(c.getValorIce())
                .importeTotal(c.getImporteTotal())
                .estado(c.getEstado()).motivoRechazo(c.getMotivoRechazo())
                .intentosEnvio(c.getIntentosEnvio())
                .numeroAutorizacion(c.getNumeroAutorizacion())
                .fechaAutorizacion(c.getFechaAutorizacion())
                .emailEnviado(c.getEmailEnviado())
                .fechaEmail(c.getFechaEmail())
                .fechaCreacion(c.getFechaCreacion())
                .build();
        }
    }

    @Builder
    public record RespuestaDetalle(
        Long id, String operacion, String estadoRespuesta, String mensaje,
        OffsetDateTime fecha
    ) {
        public static RespuestaDetalle from(RespuestaSri r) {
            return RespuestaDetalle.builder()
                .id(r.getId()).operacion(r.getOperacion())
                .estadoRespuesta(r.getEstadoRespuesta()).mensaje(r.getMensaje())
                .fecha(r.getFecha())
                .build();
        }
    }

    public record EmitirRequest(
        @NotNull String tipoComprobante,   // FACTURA, NOTA_CREDITO
        @NotNull String documentoTipo,     // VENTA, NOTA_CREDITO
        @NotNull Long documentoId
    ) {}

    private ComprobanteDtos() {}
}
