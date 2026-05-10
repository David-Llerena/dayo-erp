package com.dayo.erp.facturacion.sri;

import com.dayo.erp.facturacion.comprobante.ComprobanteElectronico;
import com.dayo.erp.facturacion.comprobante.RespuestaSri;
import com.dayo.erp.facturacion.comprobante.RespuestaSriRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;

/**
 * Cliente SOAP para los webservices del SRI Ecuador.
 *
 * En modo simulacion devuelve respuestas exitosas siempre, util para desarrollo.
 *
 * Para conectar realmente:
 *   - Generar clientes SOAP desde los WSDL con wsimport o jaxws-maven-plugin:
 *     - https://celcer.sri.gob.ec/comprobantes-electronicos-ws/RecepcionComprobantesOffline?wsdl
 *     - https://celcer.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline?wsdl
 *   - Llamar a validarComprobante(byte[] xmlFirmado)
 *   - Esperar 3-5 segundos
 *   - Llamar a autorizacionComprobante(String claveAcceso) con la clave de acceso
 *   - Procesar respuesta: AUTORIZADO / NO AUTORIZADO / DEVUELTA
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SriClientService {

    private final RespuestaSriRepository respuestaRepo;

    public record ResultadoEnvio(boolean exito, String estado, String mensaje, String xmlRespuesta) {}

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ResultadoEnvio enviarRecepcion(ComprobanteElectronico c, String urlServicio,
                                            boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION] Enviando comprobante {} a recepcion (URL: {})",
                c.getClaveAcceso(), urlServicio);
            String xmlRespuesta = "<respuestaRecepcionComprobante>" +
                "  <estado>RECIBIDA</estado>" +
                "  <comprobantes/>" +
                "</respuestaRecepcionComprobante>";
            registrarRespuesta(c.getId(), "RECEPCION", "RECIBIDA",
                "Comprobante recibido por el SRI (simulado)", xmlRespuesta);
            return new ResultadoEnvio(true, "RECIBIDA", "Comprobante recibido (simulacion)", xmlRespuesta);
        }

        // ENVIO REAL pendiente:
        // 1. Construir el cliente SOAP a partir del WSDL
        // 2. Llamar a validarComprobante(xmlFirmadoBase64)
        // 3. Procesar respuesta segun esquema XSD del SRI
        registrarRespuesta(c.getId(), "RECEPCION", "ERROR_CONFIGURACION",
            "Modo real no implementado. Configura modo_simulacion=true.", null);
        return new ResultadoEnvio(false, "ERROR",
            "Modo real no implementado. Activa simulacion en parametros.", null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ResultadoEnvio consultarAutorizacion(ComprobanteElectronico c, String urlServicio,
                                                  boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION] Consultando autorizacion del comprobante {}", c.getClaveAcceso());
            String numAutorizacion = c.getClaveAcceso(); // SRI usa la misma clave como num. autorizacion
            String xmlRespuesta = "<respuestaAutorizacion>" +
                "  <estado>AUTORIZADO</estado>" +
                "  <numeroAutorizacion>" + numAutorizacion + "</numeroAutorizacion>" +
                "  <fechaAutorizacion>" + OffsetDateTime.now() + "</fechaAutorizacion>" +
                "</respuestaAutorizacion>";
            registrarRespuesta(c.getId(), "AUTORIZACION", "AUTORIZADO",
                "Comprobante autorizado por el SRI (simulado)", xmlRespuesta);
            return new ResultadoEnvio(true, "AUTORIZADO",
                "Autorizado (simulacion). Numero: " + numAutorizacion, xmlRespuesta);
        }

        registrarRespuesta(c.getId(), "AUTORIZACION", "ERROR_CONFIGURACION",
            "Modo real no implementado.", null);
        return new ResultadoEnvio(false, "ERROR", "Modo real no implementado.", null);
    }

    private void registrarRespuesta(Long comprobanteId, String operacion, String estado,
                                      String mensaje, String detalleXml) {
        respuestaRepo.save(RespuestaSri.builder()
            .comprobanteId(comprobanteId).operacion(operacion).estadoRespuesta(estado)
            .mensaje(mensaje).detalleXml(detalleXml)
            .build());
    }
}
