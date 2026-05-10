package com.dayo.erp.configuracion.bodega;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_bodega", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bodega {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "sucursal_id", nullable = false)
    private Long sucursalId;
    @Column(nullable = false, length = 20)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(length = 300)
    private String direccion;
    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal = false;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (esPrincipal == null) esPrincipal = false;
        if (activo == null) activo = true;
    }
}
