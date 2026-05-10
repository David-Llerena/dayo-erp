package com.dayo.erp.inventario.tomafisica;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_toma_fisica", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TomaFisica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String numero;
    @Column(name = "bodega_id", nullable = false)
    private Long bodegaId;
    @Column(name = "fecha_inicio", nullable = false)
    private OffsetDateTime fechaInicio;
    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;
    @Column(nullable = false, length = 20)
    private String estado = "EN_PROCESO";
    @Column(length = 500)
    private String observacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "movimiento_id")
    private Long movimientoId;

    @PrePersist
    void prePersist() {
        if (fechaInicio == null) fechaInicio = OffsetDateTime.now();
        if (estado == null) estado = "EN_PROCESO";
    }
}
