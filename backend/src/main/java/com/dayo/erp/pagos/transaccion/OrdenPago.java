package com.dayo.erp.pagos.transaccion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_orden_pago", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrdenPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String codigo;
    @Column(name = "token_publico", nullable = false, unique = true, length = 60)
    private String tokenPublico;

    @Column(name = "documento_tipo", length = 30)
    private String documentoTipo;
    @Column(name = "documento_id")
    private Long documentoId;
    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;

    @Column(name = "cliente_id")
    private Long clienteId;
    @Column(name = "cliente_email", length = 150)
    private String clienteEmail;
    @Column(name = "cliente_nombre", length = 300)
    private String clienteNombre;
    @Column(name = "cliente_identif", length = 20)
    private String clienteIdentif;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(nullable = false, length = 3)
    private String moneda = "USD";
    @Column(nullable = false, length = 300)
    private String descripcion;
    @Column(name = "referencia_externa", length = 100)
    private String referenciaExterna;

    @Column(name = "fecha_expiracion")
    private OffsetDateTime fechaExpiracion;
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "PENDIENTE";
        if (moneda == null) moneda = "USD";
    }

    public boolean expirada() {
        return fechaExpiracion != null && fechaExpiracion.isBefore(OffsetDateTime.now());
    }
}
