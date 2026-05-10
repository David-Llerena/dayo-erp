package com.dayo.erp.bancos.conciliacion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_extracto_linea", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExtractoLinea {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "conciliacion_id", nullable = false)
    private Long conciliacionId;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false, length = 500)
    private String descripcion;
    @Column(length = 100)
    private String referencia;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(nullable = false, length = 15)
    private String tipo;
    @Column(name = "movimiento_matched_id")
    private Long movimientoMatchedId;
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";
    @Column(length = 500)
    private String observacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "PENDIENTE";
    }
}
