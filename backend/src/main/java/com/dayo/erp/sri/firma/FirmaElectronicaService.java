package com.dayo.erp.sri.firma;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.configuracion.empresa.EmpresaService;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.sri.dto.FirmaDtos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Enumeration;
import java.util.List;

/**
 * Servicio que valida y guarda el certificado .p12 (PKCS12).
 * Extrae los metadatos (firmante, emisor, fechas) y cifra el archivo + password
 * antes de persistir.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirmaElectronicaService {

    private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

    private final FirmaElectronicaRepository repo;
    private final EmpresaService empresaService;
    private final CryptoService crypto;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public FirmaDtos.InfoFirma obtenerActiva() {
        Long empresaId = empresaService.getEmpresaActual().getId();
        FirmaElectronica f = repo.findFirstByEmpresaIdAndActivoTrueOrderByFechaCreacionDesc(empresaId)
            .orElseThrow(() -> BusinessException.notFound("No hay firma electronica configurada"));
        return FirmaDtos.InfoFirma.from(f);
    }

    @Transactional(readOnly = true)
    public List<FirmaDtos.InfoFirma> listar() {
        Long empresaId = empresaService.getEmpresaActual().getId();
        return repo.findByEmpresaIdAndActivoTrue(empresaId).stream()
            .map(FirmaDtos.InfoFirma::from).toList();
    }

    @Transactional
    public FirmaDtos.InfoFirma subir(MultipartFile archivo, String password) {
        if (archivo == null || archivo.isEmpty()) throw new BusinessException("Archivo requerido");
        if (archivo.getSize() > MAX_SIZE_BYTES) throw new BusinessException("Archivo excede 5 MB");
        if (password == null || password.isBlank()) throw new BusinessException("Password de la firma es requerido");

        byte[] bytes;
        try { bytes = archivo.getBytes(); }
        catch (Exception e) { throw new BusinessException("No se pudo leer el archivo"); }

        // Validar que sea un PKCS12 valido
        InfoCertificado info = validarCertificado(bytes, password);

        Long empresaId = empresaService.getEmpresaActual().getId();

        // Desactivar firmas anteriores
        repo.findByEmpresaIdAndActivoTrue(empresaId).forEach(f -> {
            f.setActivo(false); repo.save(f);
        });

        FirmaElectronica nueva = FirmaElectronica.builder()
            .empresaId(empresaId)
            .nombreFirmante(info.nombre)
            .cedulaFirmante(info.cedula)
            .emisor(info.emisor)
            .archivoCifrado(crypto.encryptBytes(bytes))
            .passwordCifrado(crypto.encryptString(password))
            .fechaEmision(info.emision)
            .fechaCaducidad(info.caducidad)
            .activo(true)
            .creadoPor(SecurityUtils.getUsernameActual())
            .build();
        nueva = repo.save(nueva);

        auditoria.registrar("SUBIR", "FIRMA", String.valueOf(nueva.getId()),
            "Firma electronica cargada. Firmante: " + info.nombre + ", caduca: " + info.caducidad);
        return FirmaDtos.InfoFirma.from(nueva);
    }

    /**
     * Devuelve los bytes del .p12 descifrado. Util para el modulo de facturacion
     * electronica (Fase 7) que firmara los XML.
     */
    @Transactional(readOnly = true)
    public DescifradoFirma obtenerCertificadoDescifrado(Long firmaId) {
        FirmaElectronica f = repo.findById(firmaId)
            .orElseThrow(() -> BusinessException.notFound("Firma no encontrada"));
        if (f.estaCaducada()) throw new BusinessException("La firma esta caducada");
        return new DescifradoFirma(crypto.decryptBytes(f.getArchivoCifrado()),
                                    crypto.decryptString(f.getPasswordCifrado()));
    }

    @Transactional
    public void eliminar(Long id) {
        FirmaElectronica f = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Firma no encontrada"));
        f.setActivo(false);
        repo.save(f);
        auditoria.registrar("DESACTIVAR", "FIRMA", String.valueOf(id), "Firma desactivada");
    }

    private InfoCertificado validarCertificado(byte[] bytes, String password) {
        try {
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(new ByteArrayInputStream(bytes), password.toCharArray());

            String aliasFirmante = null;
            Enumeration<String> aliases = ks.aliases();
            while (aliases.hasMoreElements()) {
                String a = aliases.nextElement();
                if (ks.isKeyEntry(a)) { aliasFirmante = a; break; }
            }
            if (aliasFirmante == null) throw new BusinessException("El certificado no contiene una clave privada");

            X509Certificate cert = (X509Certificate) ks.getCertificate(aliasFirmante);

            String subject = cert.getSubjectX500Principal().getName();
            String issuer = cert.getIssuerX500Principal().getName();

            String nombre = extraerCN(subject);
            String emisor = extraerCN(issuer);
            String cedula = extraerCedula(subject);

            OffsetDateTime emision = cert.getNotBefore().toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime();
            OffsetDateTime caducidad = cert.getNotAfter().toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime();

            if (OffsetDateTime.now().isAfter(caducidad)) {
                throw new BusinessException("El certificado ya esta caducado");
            }

            return new InfoCertificado(nombre, cedula, emisor, emision, caducidad);
        } catch (BusinessException be) { throw be; }
        catch (java.io.IOException ioe) {
            log.warn("Password incorrecto o archivo invalido: {}", ioe.getMessage());
            throw new BusinessException("Password incorrecto o archivo invalido");
        }
        catch (Exception e) {
            log.error("Error validando certificado", e);
            throw new BusinessException("No se pudo validar el certificado: " + e.getMessage());
        }
    }

    private String extraerCN(String dn) {
        if (dn == null) return null;
        for (String part : dn.split(",")) {
            String t = part.trim();
            if (t.startsWith("CN=")) return t.substring(3);
        }
        return dn;
    }

    private String extraerCedula(String dn) {
        if (dn == null) return null;
        for (String part : dn.split(",")) {
            String t = part.trim();
            if (t.startsWith("SERIALNUMBER=") || t.startsWith("OID.2.5.4.5=")) {
                return t.substring(t.indexOf('=') + 1);
            }
        }
        return null;
    }

    private record InfoCertificado(String nombre, String cedula, String emisor,
                                    OffsetDateTime emision, OffsetDateTime caducidad) {}

    public record DescifradoFirma(byte[] archivo, String password) {}
}
