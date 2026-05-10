package com.dayo.erp.configuracion.sucursal;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_sucursal", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Sucursal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;
    @Column(nullable = false, length = 20)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(length = 300)
    private String direccion;
    @Column(length = 50)
    private String telefono;
    @Column(name = "es_matriz", nullable = false)
    private Boolean esMatriz = false;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (esMatriz == null) esMatriz = false;
        if (activo == null) activo = true;
    }
}
