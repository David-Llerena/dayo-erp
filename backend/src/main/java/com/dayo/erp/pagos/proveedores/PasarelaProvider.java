package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;

/**
 * Abstraccion comun para todas las pasarelas de pago.
 *
 * Cada proveedor (PayPhone, Datafast, Kushki, etc.) implementa esta interfaz
 * con su propia logica de comunicacion. La aplicacion solo conoce esta interfaz.
 */
public interface PasarelaProvider {

    /** Codigo del proveedor (PAYPHONE, DATAFAST, KUSHKI, MANUAL...) */
    String codigoProveedor();

    /**
     * Inicia un pago contra la pasarela. Devuelve la URL externa donde el cliente
     * debe ser redirigido para completar el pago, o un identificador para uso interno.
     */
    ResultadoIniciar iniciarPago(PasarelaPago pasarela, OrdenPago orden, TransaccionPago tx,
                                   String urlCallback, boolean modoSimulacion);

    /**
     * Procesa un evento de webhook recibido del proveedor.
     * Debe verificar la firma cuando aplique.
     */
    ResultadoWebhook procesarWebhook(PasarelaPago pasarela, String payload,
                                       String firmaRecibida, boolean modoSimulacion);

    /** Verifica el estado actual de una transaccion contra la pasarela (consulta). */
    ResultadoConsulta consultarEstado(PasarelaPago pasarela, TransaccionPago tx, boolean modoSimulacion);

    record ResultadoIniciar(boolean exito, String urlRedireccion, String paymentId,
                              String mensaje, String requestPayload, String responsePayload) {}

    record ResultadoWebhook(boolean exito, boolean firmaValida, String paymentId,
                              String estadoTransaccion, String mensaje, String eventoTipo) {}

    record ResultadoConsulta(String estado, String mensaje, String responsePayload) {}
}
