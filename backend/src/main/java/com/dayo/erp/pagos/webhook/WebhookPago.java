package com.dayo.erp.pagos.webhook;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_webhook_pago", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WebhookPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "pasarela_id")
    private Long pasarelaId;
    @Column(name = "transaccion_id")
    private Long transaccionId;
    @Column(nullable = false, length = 30)
    private String proveedor;
    @Column(name = "evento_tipo", length = 50)
    private String eventoTipo;
    @Column(name = "headers_json", columnDefinition = "TEXT")
    private String headersJson;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;
    @Column(name = "firma_recibida", length = 500)
    private String firmaRecibida;
    @Column(name = "firma_valida", nullable = false)
    private Boolean firmaValida = false;
    @Column(name = "estado_procesamiento", nullable = false, length = 20)
    private String estadoProcesamiento = "PENDIENTE";
    @Column(name = "mensaje_procesamiento", length = 1000)
    private String mensajeProcesamiento;
    @Column(nullable = false)
    private Integer intentos = 0;
    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;
    @Column(name = "fecha_recepcion", nullable = false, updatable = false)
    private OffsetDateTime fechaRecepcion;
    @Column(name = "fecha_procesamiento")
    private OffsetDateTime fechaProcesamiento;

    @PrePersist
    void prePersist() {
        if (fechaRecepcion == null) fechaRecepcion = OffsetDateTime.now();
        if (estadoProcesamiento == null) estadoProcesamiento = "PENDIENTE";
        if (firmaValida == null) firmaValida = false;
        if (intentos == null) intentos = 0;
    }
}
