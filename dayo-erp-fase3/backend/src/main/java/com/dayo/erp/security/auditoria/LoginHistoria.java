package com.dayo.erp.security.auditoria;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_login", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginHistoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String username;
    @Column(name = "usuario_id")
    private Long usuarioId;
    @Column(nullable = false)
    private Boolean exitoso;
    @Column(name = "motivo_fallo", length = 150)
    private String motivoFallo;
    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;
    @Column(name = "user_agent", length = 300)
    private String userAgent;
    @Column(nullable = false)
    private OffsetDateTime fecha;

    @PrePersist
    void prePersist() { if (fecha == null) fecha = OffsetDateTime.now(); }
}
