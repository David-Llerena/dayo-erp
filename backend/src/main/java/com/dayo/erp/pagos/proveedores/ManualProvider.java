package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import org.springframework.stereotype.Component;

/**
 * Pasarela manual: la transaccion queda como "EN_PROCESO" y debe ser
 * confirmada manualmente por un usuario con permiso PAGOS_CONCILIAR
 * cuando llegue el comprobante de transferencia.
 */
@Component
public class ManualProvider implements PasarelaProvider {

    @Override
    public String codigoProveedor() { return "MANUAL"; }

    @Override
    public ResultadoIniciar iniciarPago(PasarelaPago pasarela, OrdenPago orden, TransaccionPago tx,
                                          String urlCallback, boolean modoSimulacion) {
        // No hay redireccion externa, el cliente sube comprobante manualmente
        String urlInterna = "/pagar/" + orden.getTokenPublico() + "?metodo=manual";
        return new ResultadoIniciar(true, urlInterna, "MANUAL-" + tx.getCodigo(),
            "Esperando confirmacion manual", null, null);
    }

    @Override
    public ResultadoWebhook procesarWebhook(PasarelaPago pasarela, String payload,
                                              String firmaRecibida, boolean modoSimulacion) {
        return new ResultadoWebhook(false, false, null, null, "Manual no acepta webhooks", null);
    }

    @Override
    public ResultadoConsulta consultarEstado(PasarelaPago pasarela, TransaccionPago tx, boolean modoSimulacion) {
        return new ResultadoConsulta(tx.getEstado(), "Estado actual interno", null);
    }
}
