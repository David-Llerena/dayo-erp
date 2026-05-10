package com.dayo.erp.maestros.persona;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_persona", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Persona {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tipo_identificacion", nullable = false, length = 2)
    private String tipoIdentificacion;
    @Column(nullable = false, length = 20)
    private String identificacion;
    @Column(name = "razon_social", nullable = false, length = 300)
    private String razonSocial;
    @Column(name = "nombre_comercial", length = 300)
    private String nombreComercial;
    @Column(length = 150)
    private String email;
    @Column(length = 50)
    private String telefono;
    @Column(length = 50)
    private String celular;
    @Column(length = 300)
    private String direccion;
    @Column(length = 100)
    private String ciudad;
    @Column(length = 100)
    private String provincia;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = true;
    }

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }
}
