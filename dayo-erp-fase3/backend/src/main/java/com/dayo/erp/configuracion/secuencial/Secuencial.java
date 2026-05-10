package com.dayo.erp.configuracion.secuencial;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_secuencial", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Secuencial {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;
    @Column(nullable = false, length = 3)
    private String establecimiento;
    @Column(name = "punto_emision", nullable = false, length = 3)
    private String puntoEmision;
    @Column(name = "tipo_comprobante", nullable = false, length = 2)
    private String tipoComprobante;
    @Column(nullable = false, length = 1)
    private String ambiente;
    @Column(name = "secuencia_actual", nullable = false)
    private Long secuenciaActual = 0L;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (secuenciaActual == null) secuenciaActual = 0L;
        if (activo == null) activo = true;
    }

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }

    public String numeroFormateado(long secuencia) {
        return establecimiento + "-" + puntoEmision + "-" + String.format("%09d", secuencia);
    }
}
