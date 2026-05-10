package com.dayo.erp.security.usuario;

import com.dayo.erp.security.rol.Rol;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "tb_m_usuario", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    @Column(nullable = false, unique = true, length = 150)
    private String email;
    @Column(nullable = false, length = 100)
    private String nombres;
    @Column(nullable = false, length = 100)
    private String apellidos;
    @Column(length = 20)
    private String telefono;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(nullable = false)
    private Boolean bloqueado = false;
    @Column(name = "intentos_fallidos", nullable = false)
    private Integer intentosFallidos = 0;
    @Column(name = "debe_cambiar_password", nullable = false)
    private Boolean debeCambiarPassword = true;
    @Column(name = "ultimo_login")
    private OffsetDateTime ultimoLogin;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;
    @Column(name = "creado_por", length = 50)
    private String creadoPor;
    @Column(name = "modificado_por", length = 50)
    private String modificadoPor;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "tb_r_usuario_rol", schema = "dayo",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    @Builder.Default
    private Set<Rol> roles = new HashSet<>();

    public String getNombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }

    public Set<String> getCodigosPermisos() {
        return roles.stream()
            .filter(r -> Boolean.TRUE.equals(r.getActivo()))
            .flatMap(r -> r.getPermisos().stream())
            .filter(p -> Boolean.TRUE.equals(p.getActivo()))
            .map(p -> p.getCodigo())
            .collect(Collectors.toSet());
    }

    public Set<String> getCodigosRoles() {
        return roles.stream().map(Rol::getCodigo).collect(Collectors.toSet());
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = true;
        if (bloqueado == null) bloqueado = false;
        if (intentosFallidos == null) intentosFallidos = 0;
        if (debeCambiarPassword == null) debeCambiarPassword = true;
    }

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }
}
