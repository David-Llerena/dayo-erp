package com.dayo.erp.pagos.webhook;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.pasarela.PasarelaRepository;
import com.dayo.erp.pagos.proveedores.PasarelaProvider;
import com.dayo.erp.pagos.proveedores.PasarelaProviderFactory;
import com.dayo.erp.pagos.transaccion.OrdenPagoService;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import com.dayo.erp.pagos.transaccion.TransaccionRepository;
import com.dayo.erp.configuracion.parametro.ParametroRepository;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookRepository webhookRepo;
    private final PasarelaRepository pasarelaRepo;
    private final TransaccionRepository txRepo;
    private final PasarelaProviderFactory providerFactory;
    private final OrdenPagoService ordenService;
    private final ParametroRepository paramRepo;

    /**
     * Recibe un webhook entrante. Lo persiste, valida firma, y procesa.
     * Esta llamada NO requiere autenticacion (la valida la firma del proveedor).
     */
    @Transactional
    public void recibir(String proveedor, String payload, Map<String, String> headers, String ip) {
        // Persistir SIEMPRE primero el webhook crudo (auditoria)
        WebhookPago w = WebhookPago.builder()
            .proveedor(proveedor)
            .payload(payload)
            .firmaRecibida(extraerFirma(headers, proveedor))
            .headersJson(headersToJson(headers))
            .ipOrigen(ip)
            .estadoProcesamiento("PENDIENTE")
            .build();

        // Buscar la pasarela activa para este proveedor
        var pasarelas = pasarelaRepo.findByActivoOrderByNombre(true);
        PasarelaPago pasarela = pasarelas.stream()
            .filter(p -> proveedor.equalsIgnoreCase(p.getProveedor()))
            .findFirst().orElse(null);
        if (pasarela != null) w.setPasarelaId(pasarela.getId());

        w = webhookRepo.save(w);

        if (pasarela == null) {
            w.setEstadoProcesamiento("IGNORADO");
            w.setMensajeProcesamiento("No hay pasarela activa para proveedor " + proveedor);
            w.setFechaProcesamiento(OffsetDateTime.now());
            webhookRepo.save(w);
            return;
        }

        boolean modoSimulacion = "true".equalsIgnoreCase(paramValor("pagos.modo_simulacion", "true"));
        try {
            PasarelaProvider provider = providerFactory.obtener(pasarela.getProveedor());
            var res = provider.procesarWebhook(pasarela, payload, w.getFirmaRecibida(), modoSimulacion);

            w.setFirmaValida(res.firmaValida());
            w.setEventoTipo(res.eventoTipo());

            if (!res.firmaValida()) {
                w.setEstadoProcesamiento("FIRMA_INVALIDA");
                w.setMensajeProcesamiento("Firma del webhook invalida");
            } else if (!res.exito()) {
                w.setEstadoProcesamiento("ERROR");
                w.setMensajeProcesamiento(res.mensaje());
            } else {
                // Buscar transaccion por paymentId
                TransaccionPago tx = txRepo.findByPaymentId(res.paymentId()).orElse(null);
                if (tx == null) {
                    w.setEstadoProcesamiento("IGNORADO");
                    w.setMensajeProcesamiento("No se encontro transaccion con paymentId: " + res.paymentId());
                } else {
                    aplicarEstadoTransaccion(tx, res.estadoTransaccion(), res.mensaje());
                    w.setTransaccionId(tx.getId());
                    w.setEstadoProcesamiento("PROCESADO");
                    w.setMensajeProcesamiento("Aplicado estado " + res.estadoTransaccion()
                        + " a tx " + tx.getCodigo());
                }
            }
        } catch (Exception e) {
            log.error("Error procesando webhook", e);
            w.setEstadoProcesamiento("ERROR");
            w.setMensajeProcesamiento("Excepcion: " + e.getMessage());
        }

        w.setIntentos(w.getIntentos() + 1);
        w.setFechaProcesamiento(OffsetDateTime.now());
        webhookRepo.save(w);
    }

    @Transactional
    public void aplicarEstadoTransaccion(TransaccionPago tx, String nuevoEstado, String mensaje) {
        tx.setEstado(nuevoEstado);
        tx.setMensajePasarela(mensaje);
        if ("APROBADA".equals(nuevoEstado)) {
            tx.setFechaAprobacion(OffsetDateTime.now());
        }
        txRepo.save(tx);
        if ("APROBADA".equals(nuevoEstado)) {
            ordenService.marcarOrdenAprobada(tx);
        }
    }

    @Transactional
    public WebhookPago reintentar(Long webhookId) {
        WebhookPago w = webhookRepo.findById(webhookId)
            .orElseThrow(() -> BusinessException.notFound("Webhook no encontrado"));
        if (w.getPasarelaId() == null) throw new BusinessException("Webhook sin pasarela asociada");

        PasarelaPago pasarela = pasarelaRepo.findById(w.getPasarelaId())
            .orElseThrow(() -> BusinessException.notFound("Pasarela no encontrada"));
        boolean modoSimulacion = "true".equalsIgnoreCase(paramValor("pagos.modo_simulacion", "true"));

        try {
            PasarelaProvider provider = providerFactory.obtener(pasarela.getProveedor());
            var res = provider.procesarWebhook(pasarela, w.getPayload(), w.getFirmaRecibida(), modoSimulacion);

            if (res.exito() && res.firmaValida()) {
                TransaccionPago tx = txRepo.findByPaymentId(res.paymentId()).orElse(null);
                if (tx != null) {
                    aplicarEstadoTransaccion(tx, res.estadoTransaccion(), res.mensaje());
                    w.setTransaccionId(tx.getId());
                    w.setEstadoProcesamiento("PROCESADO");
                } else {
                    w.setEstadoProcesamiento("IGNORADO");
                }
            }
            w.setMensajeProcesamiento("Reintento: " + res.mensaje());
        } catch (Exception e) {
            w.setEstadoProcesamiento("ERROR");
            w.setMensajeProcesamiento("Reintento fallo: " + e.getMessage());
        }

        w.setIntentos(w.getIntentos() + 1);
        w.setFechaProcesamiento(OffsetDateTime.now());
        return webhookRepo.save(w);
    }

    private String extraerFirma(Map<String, String> headers, String proveedor) {
        if (headers == null) return null;
        // Headers comunes de firma por proveedor
        return switch (proveedor.toUpperCase()) {
            case "PAYPHONE" -> headers.get("X-Payphone-Signature");
            case "DATAFAST" -> headers.get("X-Datafast-Signature");
            case "KUSHKI"   -> headers.get("X-Kushki-Signature");
            default         -> headers.getOrDefault("X-Signature",
                                  headers.getOrDefault("Signature", null));
        };
    }

    private String headersToJson(Map<String, String> headers) {
        if (headers == null) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (var e : headers.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":\"")
              .append(e.getValue() == null ? "" : e.getValue().replace("\"", "\\\"")).append("\"");
            first = false;
        }
        return sb.append("}").toString();
    }

    private String paramValor(String clave, String defaultV) {
        return paramRepo.findByClave(clave).map(p -> p.getValor()).orElse(defaultV);
    }
}
