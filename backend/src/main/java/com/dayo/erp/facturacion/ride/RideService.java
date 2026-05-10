package com.dayo.erp.facturacion.ride;

import com.dayo.erp.facturacion.comprobante.ComprobanteElectronico;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;

/**
 * Genera la Representacion Impresa del Documento Electronico (RIDE).
 *
 * En este build genera un HTML simple. Para PDF real usa OpenPDF o iText:
 *   - net.sf.jtidy:jtidy + com.openhtmltopdf:openhtmltopdf-core
 *   - Renderizar HTML/CSS a PDF con codigo de barras del numero de autorizacion
 *
 * El RIDE debe contener segun normativa SRI:
 *   - Numero de autorizacion (clave de acceso)
 *   - Fecha y hora de autorizacion
 *   - Ambiente y tipo de emision
 *   - Datos del emisor y receptor
 *   - Detalle de productos/servicios
 *   - Totales con impuestos desglosados
 *   - Codigo de barras de la clave de acceso (49 digitos)
 */
@Service
@Slf4j
public class RideService {

    public byte[] generarHtmlBytes(ComprobanteElectronico c) {
        StringBuilder h = new StringBuilder();
        h.append("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
        h.append("<title>RIDE ").append(c.getNumeroCompleto()).append("</title>");
        h.append("<style>");
        h.append("body{font-family:Arial,sans-serif;font-size:11px;padding:20px;}");
        h.append(".header{display:flex;justify-content:space-between;border-bottom:2px solid #000;padding-bottom:10px;}");
        h.append(".empresa h1{margin:0;font-size:16px;}");
        h.append(".doc{border:2px solid #000;padding:10px;text-align:center;min-width:280px;}");
        h.append(".doc h2{margin:0;color:#1677ff;}");
        h.append(".cliente{border:1px solid #ccc;padding:10px;margin:10px 0;}");
        h.append("table{width:100%;border-collapse:collapse;margin:10px 0;}");
        h.append("th,td{border:1px solid #ddd;padding:6px;text-align:left;}");
        h.append("th{background:#f5f5f5;}");
        h.append(".totales{width:300px;margin-left:auto;}");
        h.append(".totales td{padding:4px 8px;}");
        h.append(".clave{background:#f0f0f0;padding:8px;font-family:monospace;font-size:10px;text-align:center;word-break:break-all;}");
        h.append(".pie{margin-top:20px;font-size:9px;color:#666;text-align:center;}");
        h.append("</style></head><body>");

        h.append("<div class='header'>");
        h.append("<div class='empresa'>");
        h.append("<h1>").append(c.getRazonSocialEmisor()).append("</h1>");
        if (c.getNombreComercial() != null) h.append("<div>").append(c.getNombreComercial()).append("</div>");
        h.append("<div><b>RUC:</b> ").append(c.getRucEmisor()).append("</div>");
        if (c.getDireccionMatriz() != null) h.append("<div>").append(c.getDireccionMatriz()).append("</div>");
        h.append("</div>");
        h.append("<div class='doc'>");
        h.append("<h2>").append(tipoDocumentoTitulo(c.getTipoComprobante())).append("</h2>");
        h.append("<div><b>No.</b> ").append(c.getNumeroCompleto()).append("</div>");
        if (c.getNumeroAutorizacion() != null) {
            h.append("<div style='margin-top:8px;'><b>NUM. AUTORIZACION</b></div>");
            h.append("<div class='clave'>").append(c.getNumeroAutorizacion()).append("</div>");
        }
        h.append("<div><b>Ambiente:</b> ").append("1".equals(c.getAmbiente()) ? "PRUEBAS" : "PRODUCCION").append("</div>");
        h.append("<div><b>Emision:</b> ").append("1".equals(c.getTipoEmision()) ? "NORMAL" : "CONTINGENCIA").append("</div>");
        if (c.getFechaAutorizacion() != null) {
            h.append("<div><b>Fecha autorizacion:</b><br>")
             .append(c.getFechaAutorizacion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("</div>");
        }
        h.append("</div></div>");

        h.append("<div class='cliente'>");
        h.append("<b>Cliente:</b> ").append(c.getRazonSocialReceptor()).append("<br>");
        h.append("<b>Identificacion:</b> ").append(c.getIdentificacionReceptor()).append("<br>");
        if (c.getDireccionReceptor() != null) h.append("<b>Direccion:</b> ").append(c.getDireccionReceptor()).append("<br>");
        if (c.getEmailReceptor() != null)    h.append("<b>Email:</b> ").append(c.getEmailReceptor()).append("<br>");
        h.append("<b>Fecha emision:</b> ").append(c.getFechaEmision().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("<br>");
        h.append("</div>");

        h.append("<table class='totales'>");
        h.append("<tr><td>Subtotal sin impuestos:</td><td style='text-align:right'>$").append(c.getTotalSinImpuestos()).append("</td></tr>");
        h.append("<tr><td>Descuento:</td><td style='text-align:right'>$").append(c.getTotalDescuento()).append("</td></tr>");
        h.append("<tr><td>IVA:</td><td style='text-align:right'>$").append(c.getValorIva()).append("</td></tr>");
        if (c.getValorIce().signum() > 0)
            h.append("<tr><td>ICE:</td><td style='text-align:right'>$").append(c.getValorIce()).append("</td></tr>");
        h.append("<tr><td><b>VALOR TOTAL:</b></td><td style='text-align:right'><b>$").append(c.getImporteTotal()).append("</b></td></tr>");
        h.append("</table>");

        h.append("<div style='margin-top:20px;'>");
        h.append("<b>Clave de acceso:</b>");
        h.append("<div class='clave'>").append(c.getClaveAcceso()).append("</div>");
        h.append("</div>");

        h.append("<div class='pie'>");
        h.append("Documento generado por Dayo ERP - Para verificar autenticidad consulte en www.sri.gob.ec");
        h.append("</div>");

        h.append("</body></html>");
        return h.toString().getBytes();
    }

    private String tipoDocumentoTitulo(String tipo) {
        return switch (tipo) {
            case "FACTURA"        -> "FACTURA";
            case "NOTA_CREDITO"   -> "NOTA DE CREDITO";
            case "NOTA_DEBITO"    -> "NOTA DE DEBITO";
            case "GUIA_REMISION"  -> "GUIA DE REMISION";
            case "RETENCION"      -> "COMPROBANTE DE RETENCION";
            case "LIQUIDACION"    -> "LIQUIDACION DE COMPRA";
            default -> tipo;
        };
    }
}
