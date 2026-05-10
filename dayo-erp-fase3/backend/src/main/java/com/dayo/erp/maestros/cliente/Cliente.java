package com.dayo.erp.maestros.cliente;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_cliente", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "persona_id", nullable = false, unique = true)
    private Long personaId;
    @Column(name = "tipo_cliente", nullable = false, length = 20)
    private String tipoCliente = "FINAL";
    @Column(name = "limite_credito", nullable = false, precision = 14, scale = 2)
    private BigDecimal limiteCredito = BigDecimal.ZERO;
    @Column(name = "dias_credito", nullable = false)
    private Integer diasCredito = 0;
    @Column(name = "descuento_defecto", nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoDefecto = BigDecimal.ZERO;
    @Column(name = "vendedor_id")
    private Long vendedorId;
    @Column(length = 500)
    private String observaciones;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (tipoCliente == null) tipoCliente = "FINAL";
        if (limiteCredito == null) limiteCredito = BigDecimal.ZERO;
        if (diasCredito == null) diasCredito = 0;
        if (descuentoDefecto == null) descuentoDefecto = BigDecimal.ZERO;
    }
}
