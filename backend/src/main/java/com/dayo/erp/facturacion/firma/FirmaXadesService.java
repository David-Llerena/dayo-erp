package com.dayo.erp.facturacion.firma;

import com.dayo.erp.facturacion.firma.CertificadoRepository;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Servicio de firma XAdES-BES de los XML del SRI.
 *
 * IMPORTANTE: La implementacion real requiere:
 *   - Certificado .p12 con clave privada
 *   - Bibliotecas Apache Santuario (xmlsec) y BouncyCastle
 *   - Construccion de Object/SignedProperties/QualifyingProperties segun XAdES-BES
 *
 * En este modo SIMULACION agregamos un comentario placeholder al XML para mostrar
 * que pasaria por aqui. La integracion real se conecta cuando hay certificado disponible.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FirmaXadesService {

    private final CertificadoRepository certificadoRepo;

    public String firmar(String xml, Long empresaId, boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION] Firmando XML para empresa {} (modo simulacion)", empresaId);
            // Simular firma agregando un placeholder
            return xml.replace("</factura>",
                "  <!-- FIRMA SIMULADA - requiere certificado .p12 real para firma XAdES-BES -->\n</factura>")
                .replace("</notaCredito>",
                "  <!-- FIRMA SIMULADA - requiere certificado .p12 real para firma XAdES-BES -->\n</notaCredito>");
        }

        var cert = certificadoRepo.findByEmpresaIdAndActivo(empresaId, true)
            .orElseThrow(() -> new BusinessException(
                "No hay certificado digital activo para la empresa. Carga uno en Configuracion."));

        // INTEGRACION REAL pendiente:
        // 1. Cargar el .p12 desde cert.getContenidoP12() con la password descifrada
        // 2. Extraer la clave privada y certificado X509
        // 3. Construir el XML firmado con XAdES-BES siguiendo la especificacion del SRI:
        //    - URI de referencia "#comprobante"
        //    - Algoritmo SHA1 (requerido por SRI)
        //    - SignedProperties con SigningTime, SigningCertificate, SignaturePolicyIdentifier
        //    - Object Description con la firma
        // Bibliotecas recomendadas:
        //   - org.apache.santuario:xmlsec
        //   - org.bouncycastle:bcpkix-jdk18on
        // Implementaciones de referencia open-source:
        //   - github.com/Mafalda-Software/Mafalda
        //   - github.com/EmilioPasquale/firma-xades-ec

        throw new BusinessException(
            "Firma XAdES real no esta disponible en este build. " +
            "Requiere implementacion completa con xmlsec + BouncyCastle. " +
            "Para uso en desarrollo, activa el modo simulacion en parametros.sri.modo_simulacion=true");
    }
}
