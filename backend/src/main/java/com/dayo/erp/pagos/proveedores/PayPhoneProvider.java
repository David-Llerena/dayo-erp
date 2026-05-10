package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * PayPhone (Ecuador) - botton de pago y link.
 * Documentacion oficial: https://docs.payphone.app
 *
 * Flujo real:
 *  1. POST a /api/Sale con apiKey, monto, clientTransactionId, reference
 *  2. PayPhone devuelve paymentId + paymentUrl
 *  3. Cliente paga en paymentUrl
 *  4. PayPhone redirige al callback con transactionId + clientTransactionId
 *  5. Confirmamos POST a /api/Sale/Confirm con transactionId
 */
@Component
@Slf4j
public class PayPhoneProvider implements PasarelaProvider {

    @Override
    public String codigoProveedor() { return "PAYPHONE"; }

    @Override
    public ResultadoIniciar iniciarPago(PasarelaPago pasarela, OrdenPago orden, TransaccionPago tx,
                                          String urlCallback, boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION/PayPhone] Iniciando pago de orden {} por ${}", orden.getCodigo(), orden.getMonto());
            String paymentId = "PP-SIM-" + System.currentTimeMillis();
            String urlSimulada = String.format("/pagar/%s?simulacion=true&paymentId=%s",
                orden.getTokenPublico(), paymentId);
            return new ResultadoIniciar(true, urlSimulada, paymentId,
                "Simulacion exitosa", "{\"simulado\":true}",
                "{\"paymentId\":\"" + paymentId + "\"}");
        }
        // INTEGRACION REAL pendiente:
        // - Construir request a https://pay.payphonetodoesposible.com/api/button/Prepare
        // - Enviar headers: Authorization: Bearer <apiKey>
        // - Body: { amount, amountWithoutTax, currency, clientTransactionId, reference, ... }
        return new ResultadoIniciar(false, null, null,
            "Modo real no implementado. Activa pagos.modo_simulacion=true.", null, null);
    }

    @Override
    public ResultadoWebhook procesarWebhook(PasarelaPago pasarela, String payload,
                                              String firmaRecibida, boolean modoSimulacion) {
        if (modoSimulacion) {
            return new ResultadoWebhook(true, true, "PP-SIM-WEBHOOK", "APROBADA",
                "Webhook simulado procesado", "payment.approved");
        }
        // INTEGRACION REAL pendiente:
        // - Verificar firma HMAC con webhookSecret
        // - Parsear payload JSON: { paymentId, status, transactionId, ... }
        // - Mapear status a APROBADA/RECHAZADA/REVERSADA
        return new ResultadoWebhook(false, false, null, null, "Modo real no implementado", null);
    }

    @Override
    public ResultadoConsulta consultarEstado(PasarelaPago pasarela, TransaccionPago tx, boolean modoSimulacion) {
        if (modoSimulacion) {
            return new ResultadoConsulta("APROBADA", "Estado simulado", "{\"status\":\"approved\"}");
        }
        return new ResultadoConsulta("DESCONOCIDO", "Modo real no implementado", null);
    }
}
