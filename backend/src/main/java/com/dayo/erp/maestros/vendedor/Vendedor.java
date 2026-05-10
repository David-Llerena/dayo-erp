package com.dayo.erp.maestros.vendedor;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_vendedor", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vendedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "persona_id", nullable = false, unique = true)
    private Long personaId;
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;
    @Column(name = "sucursal_id")
    private Long sucursalId;
    @Column(name = "porcentaje_comision", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeComision = BigDecimal.ZERO;
    @Column(name = "meta_mensual", nullable = false, precision = 14, scale = 2)
    private BigDecimal metaMensual = BigDecimal.ZERO;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (porcentajeComision == null) porcentajeComision = BigDecimal.ZERO;
        if (metaMensual == null) metaMensual = BigDecimal.ZERO;
        if (activo == null) activo = true;
    }
}
