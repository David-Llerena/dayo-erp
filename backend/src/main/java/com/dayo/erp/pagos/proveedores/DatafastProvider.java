package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Datafast (Ecuador). Documentacion: https://www.datafast.com.ec/
 *
 * Flujo real (Datafast Hosted Checkout):
 *  1. POST /v1/checkouts con merchantTransactionId, amount, currency, paymentType=DB
 *  2. Datafast devuelve checkoutId
 *  3. Cliente abre URL con widget JS embebido o redireccion
 *  4. Datafast notifica via webhook con result.code
 */
@Component
@Slf4j
public class DatafastProvider implements PasarelaProvider {

    @Override
    public String codigoProveedor() { return "DATAFAST"; }

    @Override
    public ResultadoIniciar iniciarPago(PasarelaPago pasarela, OrdenPago orden, TransaccionPago tx,
                                          String urlCallback, boolean modoSimulacion) {
        if (modoSimulacion) {
            log.info("[SIMULACION/Datafast] Iniciando pago de orden {}", orden.getCodigo());
            String checkoutId = "DF-SIM-" + System.currentTimeMillis();
            String urlSimulada = "/pagar/" + orden.getTokenPublico() + "?simulacion=true&checkoutId=" + checkoutId;
            return new ResultadoIniciar(true, urlSimulada, checkoutId,
                "Simulacion exitosa", "{\"simulado\":true}",
                "{\"id\":\"" + checkoutId + "\"}");
        }
        return new ResultadoIniciar(false, null, null,
            "Modo real no implementado para Datafast.", null, null);
    }

    @Override
    public ResultadoWebhook procesarWebhook(PasarelaPago pasarela, String payload,
                                              String firmaRecibida, boolean modoSimulacion) {
        if (modoSimulacion) {
            return new ResultadoWebhook(true, true, "DF-SIM-PAYMENT", "APROBADA",
                "Webhook simulado", "payment.success");
        }
        // INTEGRACION REAL: Datafast usa codigos del estandar OPP (000.100.110 = success)
        return new ResultadoWebhook(false, false, null, null, "Modo real no implementado", null);
    }

    @Override
    public ResultadoConsulta consultarEstado(PasarelaPago pasarela, TransaccionPago tx, boolean modoSimulacion) {
        if (modoSimulacion) return new ResultadoConsulta("APROBADA", "Estado simulado", null);
        return new ResultadoConsulta("DESCONOCIDO", "Modo real no implementado", null);
    }
}
