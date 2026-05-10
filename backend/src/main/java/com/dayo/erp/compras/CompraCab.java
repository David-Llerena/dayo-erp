package com.dayo.erp.compras;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_compra_cab", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompraCab {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String numero;
    @Column(name = "proveedor_id", nullable = false)
    private Long proveedorId;
    @Column(name = "bodega_id", nullable = false)
    private Long bodegaId;

    @Column(name = "tipo_documento", nullable = false, length = 20)
    private String tipoDocumento = "FACTURA";
    @Column(name = "serie_documento", length = 20)
    private String serieDocumento;
    @Column(name = "numero_documento", length = 50)
    private String numeroDocumento;
    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;
    @Column(name = "fecha_recepcion", nullable = false)
    private LocalDate fechaRecepcion;
    @Column(name = "autorizacion_sri", length = 50)
    private String autorizacionSri;

    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago = "CONTADO";
    @Column(name = "plazo_dias", nullable = false)
    private Integer plazoDias = 0;
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;
    @Column(name = "base_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseIva = BigDecimal.ZERO;
    @Column(name = "base_no_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseNoIva = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal ice = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String estado = "BORRADOR";
    @Column(length = 500)
    private String observacion;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_aplicacion")
    private OffsetDateTime fechaAplicacion;
    @Column(name = "fecha_anulacion")
    private OffsetDateTime fechaAnulacion;
    @Column(name = "motivo_anulacion", length = 300)
    private String motivoAnulacion;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "BORRADOR";
        if (fechaRecepcion == null) fechaRecepcion = LocalDate.now();
    }
}
