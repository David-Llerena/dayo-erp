package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Kushki (regional Latam). Documentacion: https://docs.kushkipagos.com
 *
 * Flujo:
 *  1. Tokenizar tarjeta en frontend con publicMerchantId (Kushki.js)
 *  2. POST /v1/charges con token + amount + email
 *  3. Recibir transactionId y status
 */
@Component
@Slf4j
public class KushkiProvider implements PasarelaProvider {

    @Override
    public String codigoProveedor() { return "KUSHKI"; }

    @Override
    public ResultadoIniciar iniciarPago(PasarelaPago pasarela, OrdenPago orden, TransaccionPago tx,
                                          String urlCallback, boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION/Kushki] Iniciando pago de orden {}", orden.getCodigo());
            String paymentId = "KS-SIM-" + System.currentTimeMillis();
            String urlSimulada = "/pagar/" + orden.getTokenPublico() + "?simulacion=true&paymentId=" + paymentId;
            return new ResultadoIniciar(true, urlSimulada, paymentId,
                "Simulacion exitosa", null, null);
        }
        return new ResultadoIniciar(false, null, null,
            "Modo real no implementado para Kushki.", null, null);
    }

    @Override
    public ResultadoWebhook procesarWebhook(PasarelaPago pasarela, String payload,
                                              String firmaRecibida, boolean modoSimulacion) {
        if (modoSimulacion) {
            return new ResultadoWebhook(true, true, "KS-SIM", "APROBADA", "Webhook simulado", "approved");
        }
        return new ResultadoWebhook(false, false, null, null, "Modo real no implementado", null);
    }

    @Override
    public ResultadoConsulta consultarEstado(PasarelaPago pasarela, TransaccionPago tx, boolean modoSimulacion) {
        if (modoSimulacion) return new ResultadoConsulta("APROBADA", "Estado simulado", null);
        return new ResultadoConsulta("DESCONOCIDO", "Modo real no implementado", null);
    }
}
