package com.dayo.erp.maestros.proveedor;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_proveedor", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Proveedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "persona_id", nullable = false, unique = true)
    private Long personaId;
    @Column(name = "contacto_comercial", length = 200)
    private String contactoComercial;
    @Column(name = "telefono_contacto", length = 50)
    private String telefonoContacto;
    @Column(name = "email_contacto", length = 150)
    private String emailContacto;
    @Column(name = "plazo_pago_dias", nullable = false)
    private Integer plazoPagoDias = 0;
    @Column(name = "cuenta_contable", length = 20)
    private String cuentaContable;
    @Column(length = 500)
    private String observaciones;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (plazoPagoDias == null) plazoPagoDias = 0;
    }
}
