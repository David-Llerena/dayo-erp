package com.dayo.erp.facturacion.xml;

import com.dayo.erp.facturacion.comprobante.ComprobanteElectronico;
import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.ventas.notacredito.NotaCreditoCab;
import com.dayo.erp.ventas.notacredito.NotaCreditoDet;
import com.dayo.erp.ventas.notacredito.NotaCreditoDetRepository;
import com.dayo.erp.ventas.venta.VentaCab;
import com.dayo.erp.ventas.venta.VentaDet;
import com.dayo.erp.ventas.venta.VentaDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Genera el XML de comprobantes electronicos segun los esquemas del SRI v1.1.0.
 * - Factura: <factura version="1.1.0" id="comprobante">
 * - Nota credito: <notaCredito version="1.1.0" id="comprobante">
 * Otros tipos pueden agregarse siguiendo el mismo patron.
 */
@Service
@RequiredArgsConstructor
public class XmlGeneratorService {

    private final VentaDetRepository ventaDetRepo;
    private final NotaCreditoDetRepository ncDetRepo;
    private final ProductoRepository productoRepo;

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String generarFacturaXml(ComprobanteElectronico c, VentaCab venta, Persona personaCliente) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<factura id=\"comprobante\" version=\"1.1.0\">\n");

        // ===== infoTributaria =====
        sb.append("  <infoTributaria>\n");
        sb.append("    <ambiente>").append(c.getAmbiente()).append("</ambiente>\n");
        sb.append("    <tipoEmision>").append(c.getTipoEmision()).append("</tipoEmision>\n");
        sb.append("    <razonSocial>").append(esc(c.getRazonSocialEmisor())).append("</razonSocial>\n");
        if (c.getNombreComercial() != null) {
            sb.append("    <nombreComercial>").append(esc(c.getNombreComercial())).append("</nombreComercial>\n");
        }
        sb.append("    <ruc>").append(c.getRucEmisor()).append("</ruc>\n");
        sb.append("    <claveAcceso>").append(c.getClaveAcceso()).append("</claveAcceso>\n");
        sb.append("    <codDoc>01</codDoc>\n");
        sb.append("    <estab>").append(c.getEstablecimiento()).append("</estab>\n");
        sb.append("    <ptoEmi>").append(c.getPuntoEmision()).append("</ptoEmi>\n");
        sb.append("    <secuencial>").append(c.getSecuencial()).append("</secuencial>\n");
        sb.append("    <dirMatriz>").append(esc(c.getDireccionMatriz())).append("</dirMatriz>\n");
        if (Boolean.TRUE.toString().equalsIgnoreCase("true") && c.getContribuyenteEspecial() != null) {
            sb.append("    <contribuyenteEspecial>").append(c.getContribuyenteEspecial()).append("</contribuyenteEspecial>\n");
        }
        sb.append("  </infoTributaria>\n");

        // ===== infoFactura =====
        sb.append("  <infoFactura>\n");
        sb.append("    <fechaEmision>").append(c.getFechaEmision().format(FECHA_FMT)).append("</fechaEmision>\n");
        if (c.getDireccionEstablecimiento() != null) {
            sb.append("    <dirEstablecimiento>").append(esc(c.getDireccionEstablecimiento())).append("</dirEstablecimiento>\n");
        }
        sb.append("    <obligadoContabilidad>").append(c.getObligadoContabilidad()).append("</obligadoContabilidad>\n");
        sb.append("    <tipoIdentificacionComprador>").append(c.getTipoIdentificacionReceptor()).append("</tipoIdentificacionComprador>\n");
        sb.append("    <razonSocialComprador>").append(esc(c.getRazonSocialReceptor())).append("</razonSocialComprador>\n");
        sb.append("    <identificacionComprador>").append(c.getIdentificacionReceptor()).append("</identificacionComprador>\n");
        if (c.getDireccionReceptor() != null) {
            sb.append("    <direccionComprador>").append(esc(c.getDireccionReceptor())).append("</direccionComprador>\n");
        }
        sb.append("    <totalSinImpuestos>").append(fmt(c.getTotalSinImpuestos())).append("</totalSinImpuestos>\n");
        sb.append("    <totalDescuento>").append(fmt(c.getTotalDescuento())).append("</totalDescuento>\n");

        // Total con impuestos por tarifa
        sb.append("    <totalConImpuestos>\n");
        var detalles = ventaDetRepo.findByVentaId(venta.getId());
        appendTotalesPorTarifaVenta(sb, detalles);
        sb.append("    </totalConImpuestos>\n");

        sb.append("    <propina>0.00</propina>\n");
        sb.append("    <importeTotal>").append(fmt(c.getImporteTotal())).append("</importeTotal>\n");
        sb.append("    <moneda>DOLAR</moneda>\n");

        // Pagos
        sb.append("    <pagos>\n");
        sb.append("      <pago>\n");
        sb.append("        <formaPago>").append(mapFormaPagoSri(venta.getFormaPago())).append("</formaPago>\n");
        sb.append("        <total>").append(fmt(c.getImporteTotal())).append("</total>\n");
        if ("CREDITO".equals(venta.getFormaPago()) && venta.getPlazoDias() != null && venta.getPlazoDias() > 0) {
            sb.append("        <plazo>").append(venta.getPlazoDias()).append("</plazo>\n");
            sb.append("        <unidadTiempo>dias</unidadTiempo>\n");
        }
        sb.append("      </pago>\n");
        sb.append("    </pagos>\n");
        sb.append("  </infoFactura>\n");

        // ===== detalles =====
        sb.append("  <detalles>\n");
        for (VentaDet d : detalles) {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            sb.append("    <detalle>\n");
            sb.append("      <codigoPrincipal>").append(esc(p != null ? p.getCodigo() : "?")).append("</codigoPrincipal>\n");
            sb.append("      <descripcion>").append(esc(p != null ? p.getNombre() : "?")).append("</descripcion>\n");
            sb.append("      <cantidad>").append(fmtCantidad(d.getCantidad())).append("</cantidad>\n");
            sb.append("      <precioUnitario>").append(fmtCantidad(d.getPrecioUnitario())).append("</precioUnitario>\n");
            sb.append("      <descuento>").append(fmt(d.getDescuentoValor())).append("</descuento>\n");
            sb.append("      <precioTotalSinImpuesto>").append(fmt(d.getSubtotal())).append("</precioTotalSinImpuesto>\n");
            sb.append("      <impuestos>\n");
            sb.append("        <impuesto>\n");
            sb.append("          <codigo>2</codigo>\n");  // IVA
            sb.append("          <codigoPorcentaje>").append(codigoPorcentajeIva(d.getIvaPorcentaje())).append("</codigoPorcentaje>\n");
            sb.append("          <tarifa>").append(fmt(d.getIvaPorcentaje())).append("</tarifa>\n");
            sb.append("          <baseImponible>").append(fmt(d.getSubtotal())).append("</baseImponible>\n");
            sb.append("          <valor>").append(fmt(d.getIva())).append("</valor>\n");
            sb.append("        </impuesto>\n");
            sb.append("      </impuestos>\n");
            sb.append("    </detalle>\n");
        }
        sb.append("  </detalles>\n");

        sb.append("</factura>\n");
        return sb.toString();
    }

    public String generarNotaCreditoXml(ComprobanteElectronico c, NotaCreditoCab nc, VentaCab venta,
                                          Persona personaCliente, String claveAccesoFactura) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<notaCredito id=\"comprobante\" version=\"1.1.0\">\n");

        sb.append("  <infoTributaria>\n");
        sb.append("    <ambiente>").append(c.getAmbiente()).append("</ambiente>\n");
        sb.append("    <tipoEmision>").append(c.getTipoEmision()).append("</tipoEmision>\n");
        sb.append("    <razonSocial>").append(esc(c.getRazonSocialEmisor())).append("</razonSocial>\n");
        if (c.getNombreComercial() != null)
            sb.append("    <nombreComercial>").append(esc(c.getNombreComercial())).append("</nombreComercial>\n");
        sb.append("    <ruc>").append(c.getRucEmisor()).append("</ruc>\n");
        sb.append("    <claveAcceso>").append(c.getClaveAcceso()).append("</claveAcceso>\n");
        sb.append("    <codDoc>04</codDoc>\n");
        sb.append("    <estab>").append(c.getEstablecimiento()).append("</estab>\n");
        sb.append("    <ptoEmi>").append(c.getPuntoEmision()).append("</ptoEmi>\n");
        sb.append("    <secuencial>").append(c.getSecuencial()).append("</secuencial>\n");
        sb.append("    <dirMatriz>").append(esc(c.getDireccionMatriz())).append("</dirMatriz>\n");
        sb.append("  </infoTributaria>\n");

        sb.append("  <infoNotaCredito>\n");
        sb.append("    <fechaEmision>").append(c.getFechaEmision().format(FECHA_FMT)).append("</fechaEmision>\n");
        if (c.getDireccionEstablecimiento() != null)
            sb.append("    <dirEstablecimiento>").append(esc(c.getDireccionEstablecimiento())).append("</dirEstablecimiento>\n");
        sb.append("    <tipoIdentificacionComprador>").append(c.getTipoIdentificacionReceptor()).append("</tipoIdentificacionComprador>\n");
        sb.append("    <razonSocialComprador>").append(esc(c.getRazonSocialReceptor())).append("</razonSocialComprador>\n");
        sb.append("    <identificacionComprador>").append(c.getIdentificacionReceptor()).append("</identificacionComprador>\n");
        sb.append("    <obligadoContabilidad>").append(c.getObligadoContabilidad()).append("</obligadoContabilidad>\n");
        sb.append("    <codDocModificado>01</codDocModificado>\n");
        // Numero de la factura modificada (formato 001-001-000000001)
        sb.append("    <numDocModificado>").append(formatNumeroFactura(venta.getNumero(), venta)).append("</numDocModificado>\n");
        sb.append("    <fechaEmisionDocSustento>").append(venta.getFechaEmision().format(FECHA_FMT)).append("</fechaEmisionDocSustento>\n");
        if (claveAccesoFactura != null) {
            sb.append("    <numAutorizacionDocSustento>").append(claveAccesoFactura).append("</numAutorizacionDocSustento>\n");
        }
        sb.append("    <totalSinImpuestos>").append(fmt(c.getTotalSinImpuestos())).append("</totalSinImpuestos>\n");
        sb.append("    <valorModificacion>").append(fmt(c.getImporteTotal())).append("</valorModificacion>\n");
        sb.append("    <moneda>DOLAR</moneda>\n");

        sb.append("    <totalConImpuestos>\n");
        var detalles = ncDetRepo.findByNotaCreditoId(nc.getId());
        appendTotalesPorTarifaNc(sb, detalles);
        sb.append("    </totalConImpuestos>\n");

        sb.append("    <motivo>").append(esc(nc.getMotivo())).append("</motivo>\n");
        sb.append("  </infoNotaCredito>\n");

        sb.append("  <detalles>\n");
        for (NotaCreditoDet d : detalles) {
            Producto p = productoRepo.findById(d.getProductoId()).orElse(null);
            sb.append("    <detalle>\n");
            sb.append("      <codigoInterno>").append(esc(p != null ? p.getCodigo() : "?")).append("</codigoInterno>\n");
            sb.append("      <descripcion>").append(esc(p != null ? p.getNombre() : "?")).append("</descripcion>\n");
            sb.append("      <cantidad>").append(fmtCantidad(d.getCantidad())).append("</cantidad>\n");
            sb.append("      <precioUnitario>").append(fmtCantidad(d.getPrecioUnitario())).append("</precioUnitario>\n");
            sb.append("      <descuento>0.00</descuento>\n");
            sb.append("      <precioTotalSinImpuesto>").append(fmt(d.getSubtotal())).append("</precioTotalSinImpuesto>\n");
            sb.append("      <impuestos>\n");
            sb.append("        <impuesto>\n");
            sb.append("          <codigo>2</codigo>\n");
            sb.append("          <codigoPorcentaje>").append(codigoPorcentajeIva(d.getIvaPorcentaje())).append("</codigoPorcentaje>\n");
            sb.append("          <tarifa>").append(fmt(d.getIvaPorcentaje())).append("</tarifa>\n");
            sb.append("          <baseImponible>").append(fmt(d.getSubtotal())).append("</baseImponible>\n");
            sb.append("          <valor>").append(fmt(d.getIva())).append("</valor>\n");
            sb.append("        </impuesto>\n");
            sb.append("      </impuestos>\n");
            sb.append("    </detalle>\n");
        }
        sb.append("  </detalles>\n");

        sb.append("</notaCredito>\n");
        return sb.toString();
    }

    private void appendTotalesPorTarifaVenta(StringBuilder sb, List<VentaDet> detalles) {
        // Agrupar por porcentaje IVA
        java.util.Map<BigDecimal, BigDecimal[]> porTarifa = new java.util.LinkedHashMap<>();
        for (VentaDet d : detalles) {
            BigDecimal porc = d.getIvaPorcentaje();
            porTarifa.computeIfAbsent(porc, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            porTarifa.get(porc)[0] = porTarifa.get(porc)[0].add(d.getSubtotal());
            porTarifa.get(porc)[1] = porTarifa.get(porc)[1].add(d.getIva());
        }
        for (var e : porTarifa.entrySet()) {
            sb.append("      <totalImpuesto>\n");
            sb.append("        <codigo>2</codigo>\n");
            sb.append("        <codigoPorcentaje>").append(codigoPorcentajeIva(e.getKey())).append("</codigoPorcentaje>\n");
            sb.append("        <baseImponible>").append(fmt(e.getValue()[0])).append("</baseImponible>\n");
            sb.append("        <valor>").append(fmt(e.getValue()[1])).append("</valor>\n");
            sb.append("      </totalImpuesto>\n");
        }
    }

    private void appendTotalesPorTarifaNc(StringBuilder sb, List<NotaCreditoDet> detalles) {
        java.util.Map<BigDecimal, BigDecimal[]> porTarifa = new java.util.LinkedHashMap<>();
        for (NotaCreditoDet d : detalles) {
            BigDecimal porc = d.getIvaPorcentaje();
            porTarifa.computeIfAbsent(porc, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            porTarifa.get(porc)[0] = porTarifa.get(porc)[0].add(d.getSubtotal());
            porTarifa.get(porc)[1] = porTarifa.get(porc)[1].add(d.getIva());
        }
        for (var e : porTarifa.entrySet()) {
            sb.append("      <totalImpuesto>\n");
            sb.append("        <codigo>2</codigo>\n");
            sb.append("        <codigoPorcentaje>").append(codigoPorcentajeIva(e.getKey())).append("</codigoPorcentaje>\n");
            sb.append("        <baseImponible>").append(fmt(e.getValue()[0])).append("</baseImponible>\n");
            sb.append("        <valor>").append(fmt(e.getValue()[1])).append("</valor>\n");
            sb.append("      </totalImpuesto>\n");
        }
    }

    /**
     * Codigos de porcentaje IVA segun catalogo SRI:
     * 0 = 0%, 2 = 12%, 3 = 14%, 4 = 15%, 6 = no objeto, 7 = exento, 8 = 8%, 5 = 5%
     */
    private String codigoPorcentajeIva(BigDecimal porcentaje) {
        if (porcentaje == null) return "0";
        int p = porcentaje.setScale(0, RoundingMode.HALF_UP).intValue();
        return switch (p) {
            case 0  -> "0";
            case 5  -> "5";
            case 8  -> "8";
            case 12 -> "2";
            case 14 -> "3";
            case 15 -> "4";
            default -> "0";
        };
    }

    private String mapFormaPagoSri(String formaPago) {
        // Catalogo SRI de formas de pago (parcial)
        return switch (formaPago) {
            case "EFECTIVO"      -> "01"; // sin utilizacion del sistema financiero
            case "CHEQUE"        -> "20";
            case "TARJETA"       -> "19"; // tarjeta de credito
            case "TRANSFERENCIA" -> "20"; // otros con utilizacion del sistema financiero
            case "CREDITO"       -> "01"; // a credito = sin utilizacion (se reporta plazo)
            default              -> "01";
        };
    }

    private String formatNumeroFactura(String numero, VentaCab venta) {
        // Si la venta tiene serie+numero, usarlos; si no, usar el numero interno
        if (venta.getSerieDocumento() != null && venta.getNumeroDocumento() != null) {
            String serie = venta.getSerieDocumento();
            String num = venta.getNumeroDocumento();
            // Esperado: 001-001-000000001
            String[] partes = serie.split("-");
            if (partes.length == 2 && num.length() <= 9) {
                return String.format("%s-%s-%09d", partes[0], partes[1], Long.parseLong(num));
            }
            return serie + "-" + num;
        }
        return numero;
    }

    private String fmt(BigDecimal v) {
        if (v == null) return "0.00";
        return v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String fmtCantidad(BigDecimal v) {
        if (v == null) return "0.00";
        return v.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
