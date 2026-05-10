package com.dayo.erp.facturacion.firma;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_certificado_digital", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CertificadoDigital {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "empresa_id", nullable = false, unique = true)
    private Long empresaId;
    @Column(name = "nombre_archivo", length = 200)
    private String nombreArchivo;
    @Lob
    @Column(name = "contenido_p12")
    private byte[] contenidoP12;
    @Column(name = "password_cifrado", length = 500)
    private String passwordCifrado;
    @Column(name = "razon_social", length = 200)
    private String razonSocial;
    @Column(length = 50)
    private String serial;
    @Column(name = "fecha_emision")
    private LocalDate fechaEmision;
    @Column(name = "fecha_expiracion")
    private LocalDate fechaExpiracion;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }
}
