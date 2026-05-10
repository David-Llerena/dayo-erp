package com.dayo.erp.contabilidad.periodo;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_periodo_contable", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PeriodoContable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;
    @Column(nullable = false)
    private Integer anio;
    private Integer mes;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;
    @Column(nullable = false, length = 15)
    private String estado = "ABIERTO";
    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;
    @Column(name = "usuario_cierre")
    private Long usuarioCierre;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "ABIERTO";
    }
}
