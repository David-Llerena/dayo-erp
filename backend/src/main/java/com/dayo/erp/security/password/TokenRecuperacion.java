package com.dayo.erp.security.password;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_token_recuperacion", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TokenRecuperacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(nullable = false, unique = true, length = 100)
    private String token;
    @Column(nullable = false)
    private OffsetDateTime expira;
    @Column(nullable = false)
    private Boolean usado = false;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (usado == null) usado = false;
    }

    public boolean estaExpirado() { return OffsetDateTime.now().isAfter(expira); }
    public boolean esValido() { return !usado && !estaExpirado(); }
}
