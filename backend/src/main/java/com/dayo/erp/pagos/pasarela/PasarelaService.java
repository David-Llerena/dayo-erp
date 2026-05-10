package com.dayo.erp.pagos.pasarela;

import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PasarelaService {

    private final PasarelaRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<PagosDtos.PasarelaDetalle> listar() {
        return repo.findAll().stream().map(PagosDtos.PasarelaDetalle::from).toList();
    }

    @Transactional(readOnly = true)
    public PagosDtos.PasarelaDetalle obtener(Long id) {
        return PagosDtos.PasarelaDetalle.from(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Pasarela no encontrada")));
    }

    @Transactional
    public PagosDtos.PasarelaDetalle crear(PagosDtos.PasarelaCrearRequest req) {
        if (repo.findByCodigo(req.codigo()).isPresent()) {
            throw BusinessException.conflict("Codigo ya existe: " + req.codigo());
        }
        PasarelaPago p = PasarelaPago.builder()
            .codigo(req.codigo()).nombre(req.nombre()).proveedor(req.proveedor())
            .ambiente(req.ambiente()).moneda(req.moneda())
            .activo(false)
            .build();
        p = repo.save(p);
        auditoria.registrar("CREAR", "PASARELA", String.valueOf(p.getId()), "Pasarela creada: " + p.getCodigo());
        return PagosDtos.PasarelaDetalle.from(p);
    }

    @Transactional
    public PagosDtos.PasarelaDetalle configurar(Long id, PagosDtos.PasarelaConfigurarRequest req) {
        PasarelaPago p = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Pasarela no encontrada"));

        if (req.activo() != null) p.setActivo(req.activo());
        if (req.ambiente() != null) p.setAmbiente(req.ambiente());
        if (req.apiKey() != null && !req.apiKey().isBlank()) p.setApiKey(req.apiKey());
        if (req.apiSecret() != null && !req.apiSecret().isBlank()) p.setApiSecret(req.apiSecret());
        if (req.merchantId() != null) p.setMerchantId(req.merchantId());
        if (req.webhookSecret() != null && !req.webhookSecret().isBlank()) p.setWebhookSecret(req.webhookSecret());
        if (req.urlBasePruebas() != null) p.setUrlBasePruebas(req.urlBasePruebas());
        if (req.urlBaseProduccion() != null) p.setUrlBaseProduccion(req.urlBaseProduccion());
        if (req.comisionPorcentaje() != null) p.setComisionPorcentaje(req.comisionPorcentaje());
        if (req.comisionFija() != null) p.setComisionFija(req.comisionFija());

        // Validar que si se activa, tenga credenciales (excepto MANUAL)
        if (Boolean.TRUE.equals(p.getActivo()) && !"MANUAL".equals(p.getProveedor())) {
            if (p.getApiKey() == null || p.getApiKey().isBlank()) {
                throw new BusinessException("No se puede activar la pasarela sin apiKey configurada");
            }
        }

        p.setFechaModificacion(OffsetDateTime.now());
        p = repo.save(p);
        auditoria.registrar("CONFIGURAR", "PASARELA", String.valueOf(id),
            "Pasarela " + p.getCodigo() + " - activa: " + p.getActivo() + " - amb: " + p.getAmbiente());
        return PagosDtos.PasarelaDetalle.from(p);
    }
}
