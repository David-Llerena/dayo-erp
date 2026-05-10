package com.dayo.erp.configuracion.secuencial;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_secuencial", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HistorialSecuencial {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "secuencial_id", nullable = false)
    private Long secuencialId;
    @Column(name = "secuencia_anterior", nullable = false)
    private Long secuenciaAnterior;
    @Column(name = "secuencia_nueva", nullable = false)
    private Long secuenciaNueva;
    @Column(length = 300)
    private String motivo;
    @Column(nullable = false, length = 50)
    private String usuario;
    @Column(nullable = false)
    private OffsetDateTime fecha;

    @PrePersist
    void prePersist() { if (fecha == null) fecha = OffsetDateTime.now(); }
}
