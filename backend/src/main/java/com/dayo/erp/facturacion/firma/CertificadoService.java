package com.dayo.erp.facturacion.firma;

import com.dayo.erp.configuracion.empresa.EmpresaRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Enumeration;

@Service
@Slf4j
@RequiredArgsConstructor
public class CertificadoService {

    private final CertificadoRepository repo;
    private final EmpresaRepository empresaRepo;
    private final AuditoriaService auditoria;

    public record CertificadoInfo(
        Long id, String nombreArchivo, String razonSocial, String serial,
        LocalDate fechaEmision, LocalDate fechaExpiracion, Boolean activo,
        Boolean expirado, Integer diasParaVencer
    ) {
        public static CertificadoInfo from(CertificadoDigital c) {
            boolean expirado = c.getFechaExpiracion() != null && c.getFechaExpiracion().isBefore(LocalDate.now());
            int diasParaVencer = c.getFechaExpiracion() != null
                ? (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), c.getFechaExpiracion())
                : 0;
            return new CertificadoInfo(c.getId(), c.getNombreArchivo(), c.getRazonSocial(), c.getSerial(),
                c.getFechaEmision(), c.getFechaExpiracion(), c.getActivo(), expirado, diasParaVencer);
        }
    }

    @Transactional(readOnly = true)
    public CertificadoInfo obtenerActual() {
        var empresa = empresaRepo.findAll().stream().findFirst()
            .orElseThrow(() -> new BusinessException("No hay empresa configurada"));
        return repo.findByEmpresaId(empresa.getId()).map(CertificadoInfo::from).orElse(null);
    }

    @Transactional
    public CertificadoInfo cargar(MultipartFile archivo, String password) {
        if (archivo == null || archivo.isEmpty()) throw new BusinessException("Archivo vacio");
        if (!archivo.getOriginalFilename().toLowerCase().endsWith(".p12") &&
            !archivo.getOriginalFilename().toLowerCase().endsWith(".pfx")) {
            throw new BusinessException("Solo se aceptan archivos .p12 o .pfx");
        }

        try {
            byte[] contenido = archivo.getBytes();
            // Validar que se puede abrir el keystore
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(new java.io.ByteArrayInputStream(contenido), password.toCharArray());

            // Extraer el primer certificado para metadata
            String alias = null;
            Enumeration<String> aliases = ks.aliases();
            if (aliases.hasMoreElements()) alias = aliases.nextElement();
            if (alias == null) throw new BusinessException("El certificado no contiene alias validos");

            X509Certificate x509 = (X509Certificate) ks.getCertificate(alias);
            String razonSocial = x509.getSubjectX500Principal().getName();
            String serial = x509.getSerialNumber().toString();
            LocalDate fechaEmision = x509.getNotBefore().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaExpiracion = x509.getNotAfter().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            var empresa = empresaRepo.findAll().stream().findFirst()
                .orElseThrow(() -> new BusinessException("No hay empresa configurada"));

            // Cifrar password (en produccion usar Vault o similar; aqui base64 simple)
            String passwordCifrado = Base64.getEncoder().encodeToString(password.getBytes());

            CertificadoDigital cert = repo.findByEmpresaId(empresa.getId()).orElse(
                CertificadoDigital.builder().empresaId(empresa.getId()).build());
            cert.setNombreArchivo(archivo.getOriginalFilename());
            cert.setContenidoP12(contenido);
            cert.setPasswordCifrado(passwordCifrado);
            cert.setRazonSocial(razonSocial);
            cert.setSerial(serial);
            cert.setFechaEmision(fechaEmision);
            cert.setFechaExpiracion(fechaExpiracion);
            cert.setActivo(true);
            cert = repo.save(cert);

            auditoria.registrar("CARGAR", "CERTIFICADO", String.valueOf(cert.getId()),
                "Certificado cargado: " + archivo.getOriginalFilename() + " - vence " + fechaExpiracion);
            return CertificadoInfo.from(cert);
        } catch (BusinessException e) { throw e; }
        catch (Exception e) {
            log.error("Error cargando certificado", e);
            throw new BusinessException("No se pudo abrir el certificado: " + e.getMessage());
        }
    }

    @Transactional
    public void eliminar() {
        var empresa = empresaRepo.findAll().stream().findFirst()
            .orElseThrow(() -> new BusinessException("No hay empresa"));
        var cert = repo.findByEmpresaId(empresa.getId()).orElse(null);
        if (cert == null) throw BusinessException.notFound("No hay certificado cargado");
        repo.delete(cert);
        auditoria.registrar("ELIMINAR", "CERTIFICADO", String.valueOf(cert.getId()), "Certificado eliminado");
    }
}
