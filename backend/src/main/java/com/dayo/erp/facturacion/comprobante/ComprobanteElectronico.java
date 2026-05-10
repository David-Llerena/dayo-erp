package com.dayo.erp.facturacion.comprobante;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_comprobante_electronico", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ComprobanteElectronico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo_comprobante", nullable = false, length = 20)
    private String tipoComprobante;
    @Column(name = "documento_tipo", nullable = false, length = 20)
    private String documentoTipo;
    @Column(name = "documento_id", nullable = false)
    private Long documentoId;
    @Column(name = "documento_numero", nullable = false, length = 50)
    private String documentoNumero;

    @Column(nullable = false, length = 3)
    private String establecimiento;
    @Column(name = "punto_emision", nullable = false, length = 3)
    private String puntoEmision;
    @Column(nullable = false, length = 9)
    private String secuencial;
    @Column(name = "numero_completo", nullable = false, length = 20)
    private String numeroCompleto;
    @Column(name = "clave_acceso", nullable = false, unique = true, length = 49)
    private String claveAcceso;

    @Column(nullable = false, length = 2)
    private String ambiente;
    @Column(name = "tipo_emision", nullable = false, length = 1)
    private String tipoEmision = "1";

    @Column(name = "ruc_emisor", nullable = false, length = 13)
    private String rucEmisor;
    @Column(name = "razon_social_emisor", nullable = false, length = 300)
    private String razonSocialEmisor;
    @Column(name = "nombre_comercial", length = 300)
    private String nombreComercial;
    @Column(name = "direccion_matriz", length = 300)
    private String direccionMatriz;
    @Column(name = "direccion_establecimiento", length = 300)
    private String direccionEstablecimiento;
    @Column(name = "obligado_contabilidad", length = 2)
    private String obligadoContabilidad = "NO";
    @Column(name = "contribuyente_especial", length = 13)
    private String contribuyenteEspecial;

    @Column(name = "tipo_identificacion_receptor", length = 2)
    private String tipoIdentificacionReceptor;
    @Column(name = "identificacion_receptor", length = 20)
    private String identificacionReceptor;
    @Column(name = "razon_social_receptor", length = 300)
    private String razonSocialReceptor;
    @Column(name = "direccion_receptor", length = 300)
    private String direccionReceptor;
    @Column(name = "email_receptor", length = 150)
    private String emailReceptor;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "total_sin_impuestos", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalSinImpuestos;
    @Column(name = "total_descuento", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDescuento = BigDecimal.ZERO;
    @Column(name = "valor_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal valorIva = BigDecimal.ZERO;
    @Column(name = "valor_ice", nullable = false, precision = 14, scale = 2)
    private BigDecimal valorIce = BigDecimal.ZERO;
    @Column(name = "importe_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeTotal;

    @Column(name = "xml_generado", columnDefinition = "TEXT")
    private String xmlGenerado;
    @Column(name = "xml_firmado", columnDefinition = "TEXT")
    private String xmlFirmado;
    @Column(name = "xml_autorizado", columnDefinition = "TEXT")
    private String xmlAutorizado;
    @Column(name = "numero_autorizacion", length = 49)
    private String numeroAutorizacion;
    @Column(name = "fecha_autorizacion")
    private OffsetDateTime fechaAutorizacion;

    @Column(nullable = false, length = 20)
    private String estado = "BORRADOR";
    @Column(name = "motivo_rechazo", length = 1000)
    private String motivoRechazo;
    @Column(name = "intentos_envio", nullable = false)
    private Integer intentosEnvio = 0;
    @Column(name = "fecha_ultimo_intento")
    private OffsetDateTime fechaUltimoIntento;

    @Column(name = "email_enviado", nullable = false)
    private Boolean emailEnviado = false;
    @Column(name = "fecha_email")
    private OffsetDateTime fechaEmail;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (fechaEmision == null) fechaEmision = LocalDate.now();
        if (estado == null) estado = "BORRADOR";
    }
}
