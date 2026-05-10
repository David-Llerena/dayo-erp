package com.dayo.erp.pagos.transaccion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_transaccion_pago", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransaccionPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String codigo;
    @Column(name = "orden_pago_id", nullable = false)
    private Long ordenPagoId;
    @Column(name = "pasarela_id", nullable = false)
    private Long pasarelaId;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(nullable = false, length = 3)
    private String moneda = "USD";

    @Column(name = "referencia_pasarela", length = 150)
    private String referenciaPasarela;
    @Column(name = "payment_id", length = 150)
    private String paymentId;
    @Column(name = "authorization_code", length = 60)
    private String authorizationCode;
    @Column(name = "metodo_pago", length = 40)
    private String metodoPago;
    @Column(name = "ultimos_4_tarjeta", length = 4)
    private String ultimos4Tarjeta;
    @Column(name = "marca_tarjeta", length = 20)
    private String marcaTarjeta;

    @Column(nullable = false, length = 20)
    private String estado = "INICIADA";
    @Column(name = "mensaje_pasarela", length = 1000)
    private String mensajePasarela;

    @Column(name = "request_payload", columnDefinition = "TEXT")
    private String requestPayload;
    @Column(name = "response_payload", columnDefinition = "TEXT")
    private String responsePayload;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_aprobacion")
    private OffsetDateTime fechaAprobacion;

    @Column(name = "cobro_id")
    private Long cobroId;
    @Column(nullable = false)
    private Boolean conciliada = false;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "INICIADA";
        if (conciliada == null) conciliada = false;
    }
}
