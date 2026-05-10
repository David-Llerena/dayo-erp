package com.dayo.erp.sri.firma;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_firma_electronica", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FirmaElectronica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;
    @Column(name = "nombre_firmante", nullable = false, length = 300)
    private String nombreFirmante;
    @Column(name = "cedula_firmante", length = 20)
    private String cedulaFirmante;
    @Column(length = 150)
    private String emisor;
    @Column(name = "archivo_cifrado", nullable = false)
    private byte[] archivoCifrado;
    @Column(name = "password_cifrado", nullable = false, length = 500)
    private String passwordCifrado;
    @Column(name = "fecha_emision")
    private OffsetDateTime fechaEmision;
    @Column(name = "fecha_caducidad", nullable = false)
    private OffsetDateTime fechaCaducidad;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "creado_por", length = 50)
    private String creadoPor;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = true;
    }

    public boolean estaCaducada() { return OffsetDateTime.now().isAfter(fechaCaducidad); }
    public boolean caducaPronto(int dias) {
        return OffsetDateTime.now().plusDays(dias).isAfter(fechaCaducidad);
    }
}
