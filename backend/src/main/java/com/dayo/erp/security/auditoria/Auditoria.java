package com.dayo.erp.security.auditoria;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_auditoria", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String usuario;
    @Column(nullable = false, length = 50)
    private String accion;
    @Column(nullable = false, length = 80)
    private String entidad;
    @Column(name = "entidad_id", length = 80)
    private String entidadId;
    @Column(length = 500)
    private String descripcion;
    @Column(name = "datos_antes", columnDefinition = "TEXT")
    private String datosAntes;
    @Column(name = "datos_despues", columnDefinition = "TEXT")
    private String datosDespues;
    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;
    @Column(nullable = false)
    private OffsetDateTime fecha;

    @PrePersist
    void prePersist() { if (fecha == null) fecha = OffsetDateTime.now(); }
}
