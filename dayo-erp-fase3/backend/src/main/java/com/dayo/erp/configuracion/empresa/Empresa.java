package com.dayo.erp.configuracion.empresa;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_empresa", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Empresa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 13)
    private String ruc;
    @Column(name = "razon_social", nullable = false, length = 300)
    private String razonSocial;
    @Column(name = "nombre_comercial", length = 300)
    private String nombreComercial;
    @Column(name = "direccion_matriz", nullable = false, length = 300)
    private String direccionMatriz;
    @Column(length = 50)
    private String telefono;
    @Column(length = 150)
    private String email;
    @Column(name = "sitio_web", length = 150)
    private String sitioWeb;
    @Column(name = "obligado_contabilidad", nullable = false)
    private Boolean obligadoContabilidad = false;
    @Column(name = "contribuyente_especial", length = 20)
    private String contribuyenteEspecial;
    @Column(name = "agente_retencion", length = 20)
    private String agenteRetencion;
    @Column(name = "regimen_rimpe", nullable = false)
    private Boolean regimenRimpe = false;
    @Column(name = "logo_path", length = 300)
    private String logoPath;
    @Column(name = "ambiente_sri", nullable = false, length = 1)
    private String ambienteSri = "1";
    @Column(name = "tipo_emision", nullable = false, length = 1)
    private String tipoEmision = "1";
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
        if (obligadoContabilidad == null) obligadoContabilidad = false;
        if (regimenRimpe == null) regimenRimpe = false;
        if (ambienteSri == null) ambienteSri = "1";
        if (tipoEmision == null) tipoEmision = "1";
    }

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }
}
