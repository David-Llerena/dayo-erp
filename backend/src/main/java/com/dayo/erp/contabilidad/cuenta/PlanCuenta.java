package com.dayo.erp.contabilidad.cuenta;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_plan_cuenta", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PlanCuenta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(nullable = false, length = 200)
    private String nombre;
    @Column(name = "padre_id")
    private Long padreId;
    @Column(nullable = false)
    private Integer nivel;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(nullable = false, length = 15)
    private String naturaleza;
    @Column(nullable = false)
    private Boolean movimiento = true;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(length = 500)
    private String descripcion;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (movimiento == null) movimiento = true;
        if (activo == null) activo = true;
        if (saldo == null) saldo = BigDecimal.ZERO;
    }
}
