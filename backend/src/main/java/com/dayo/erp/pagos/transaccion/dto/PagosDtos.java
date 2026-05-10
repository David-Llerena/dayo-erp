package com.dayo.erp.pagos.transaccion.dto;

import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.transaccion.OrdenPago;
import com.dayo.erp.pagos.transaccion.TransaccionPago;
import com.dayo.erp.pagos.webhook.WebhookPago;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class PagosDtos {

    // ===== Pasarela =====

    @Builder
    public record PasarelaDetalle(
        Long id, String codigo, String nombre, String proveedor,
        Boolean activo, String ambiente, String moneda,
        BigDecimal comisionPorcentaje, BigDecimal comisionFija,
        Boolean credencialesConfiguradas, String merchantId,
        String urlBasePruebas, String urlBaseProduccion
    ) {
        public static PasarelaDetalle from(PasarelaPago p) {
            boolean credenciales = p.getApiKey() != null && !p.getApiKey().isBlank();
            return PasarelaDetalle.builder()
                .id(p.getId()).codigo(p.getCodigo()).nombre(p.getNombre()).proveedor(p.getProveedor())
                .activo(p.getActivo()).ambiente(p.getAmbiente()).moneda(p.getMoneda())
                .comisionPorcentaje(p.getComisionPorcentaje()).comisionFija(p.getComisionFija())
                .credencialesConfiguradas(credenciales).merchantId(p.getMerchantId())
                .urlBasePruebas(p.getUrlBasePruebas()).urlBaseProduccion(p.getUrlBaseProduccion())
                .build();
        }
    }

    public record PasarelaCrearRequest(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @NotBlank String proveedor,
        @NotBlank String ambiente,
        @NotBlank String moneda
    ) {}

    public record PasarelaConfigurarRequest(
        Boolean activo,
        String ambiente,
        String apiKey,
        String apiSecret,
        String merchantId,
        String webhookSecret,
        String urlBasePruebas,
        String urlBaseProduccion,
        BigDecimal comisionPorcentaje,
        BigDecimal comisionFija
    ) {}

    // ===== Orden de pago =====

    @Builder
    public record OrdenDetalle(
        Long id, String codigo, String tokenPublico,
        String documentoTipo, Long documentoId, String documentoNumero,
        Long clienteId, String clienteEmail, String clienteNombre, String clienteIdentif,
        BigDecimal monto, String moneda, String descripcion, String referenciaExterna,
        OffsetDateTime fechaExpiracion, String estado,
        OffsetDateTime fechaCreacion, String urlPago,
        Integer intentos, Boolean tieneAprobada
    ) {
        public static OrdenDetalle from(OrdenPago o, String urlBase, int intentos, boolean tieneAprobada) {
            String urlPago = urlBase + "/pagar/" + o.getTokenPublico();
            return OrdenDetalle.builder()
                .id(o.getId()).codigo(o.getCodigo()).tokenPublico(o.getTokenPublico())
                .documentoTipo(o.getDocumentoTipo()).documentoId(o.getDocumentoId())
                .documentoNumero(o.getDocumentoNumero())
                .clienteId(o.getClienteId()).clienteEmail(o.getClienteEmail())
                .clienteNombre(o.getClienteNombre()).clienteIdentif(o.getClienteIdentif())
                .monto(o.getMonto()).moneda(o.getMoneda())
                .descripcion(o.getDescripcion()).referenciaExterna(o.getReferenciaExterna())
                .fechaExpiracion(o.getFechaExpiracion()).estado(o.getEstado())
                .fechaCreacion(o.getFechaCreacion()).urlPago(urlPago)
                .intentos(intentos).tieneAprobada(tieneAprobada)
                .build();
        }
    }

    public record CrearOrdenRequest(
        String documentoTipo,
        Long documentoId,
        Long clienteId,
        @Email String clienteEmail,
        String clienteNombre,
        String clienteIdentif,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank @Size(max = 300) String descripcion,
        String referenciaExterna,
        Integer horasExpiracion
    ) {}

    public record CrearDesdeCxcRequest(
        @NotNull Long cxcId,
        Integer horasExpiracion
    ) {}

    public record InfoPagoPublica(
        String tokenPublico,
        BigDecimal monto, String moneda, String descripcion,
        String clienteNombre, String documentoNumero,
        String estado, OffsetDateTime fechaExpiracion,
        List<PasarelaPublica> pasarelasDisponibles,
        Boolean expirada
    ) {}

    public record PasarelaPublica(Long id, String codigo, String nombre, String proveedor, String ambiente) {}

    public record IniciarPagoPublicoRequest(@NotNull Long pasarelaId) {}

    public record IniciarPagoResultado(String urlRedireccion, String paymentId, Long transaccionId) {}

    public record ConfirmarManualRequest(
        @NotBlank String referencia,
        @Size(max = 1000) String observacion
    ) {}

    // ===== Transaccion =====

    @Builder
    public record TransaccionDetalle(
        Long id, String codigo, Long ordenPagoId, Long pasarelaId, String pasarelaNombre,
        BigDecimal monto, String moneda,
        String referenciaPasarela, String paymentId, String authorizationCode,
        String metodoPago, String ultimos4Tarjeta, String marcaTarjeta,
        String estado, String mensajePasarela,
        OffsetDateTime fechaCreacion, OffsetDateTime fechaAprobacion,
        Long cobroId, Boolean conciliada
    ) {
        public static TransaccionDetalle from(TransaccionPago t, String pasarelaNombre) {
            return TransaccionDetalle.builder()
                .id(t.getId()).codigo(t.getCodigo()).ordenPagoId(t.getOrdenPagoId())
                .pasarelaId(t.getPasarelaId()).pasarelaNombre(pasarelaNombre)
                .monto(t.getMonto()).moneda(t.getMoneda())
                .referenciaPasarela(t.getReferenciaPasarela()).paymentId(t.getPaymentId())
                .authorizationCode(t.getAuthorizationCode())
                .metodoPago(t.getMetodoPago()).ultimos4Tarjeta(t.getUltimos4Tarjeta())
                .marcaTarjeta(t.getMarcaTarjeta())
                .estado(t.getEstado()).mensajePasarela(t.getMensajePasarela())
                .fechaCreacion(t.getFechaCreacion()).fechaAprobacion(t.getFechaAprobacion())
                .cobroId(t.getCobroId()).conciliada(t.getConciliada())
                .build();
        }
    }

    // ===== Webhook =====

    @Builder
    public record WebhookDetalle(
        Long id, String proveedor, String eventoTipo,
        Long pasarelaId, Long transaccionId,
        Boolean firmaValida, String estadoProcesamiento, String mensajeProcesamiento,
        Integer intentos, String ipOrigen,
        OffsetDateTime fechaRecepcion, OffsetDateTime fechaProcesamiento
    ) {
        public static WebhookDetalle from(WebhookPago w) {
            return WebhookDetalle.builder()
                .id(w.getId()).proveedor(w.getProveedor()).eventoTipo(w.getEventoTipo())
                .pasarelaId(w.getPasarelaId()).transaccionId(w.getTransaccionId())
                .firmaValida(w.getFirmaValida())
                .estadoProcesamiento(w.getEstadoProcesamiento())
                .mensajeProcesamiento(w.getMensajeProcesamiento())
                .intentos(w.getIntentos()).ipOrigen(w.getIpOrigen())
                .fechaRecepcion(w.getFechaRecepcion()).fechaProcesamiento(w.getFechaProcesamiento())
                .build();
        }
    }

    private PagosDtos() {}
}
