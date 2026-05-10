package com.dayo.erp.ventas.venta;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_venta_cab", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VentaCab {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String numero;
    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;
    @Column(name = "vendedor_id")
    private Long vendedorId;
    @Column(name = "bodega_id", nullable = false)
    private Long bodegaId;
    @Column(name = "apertura_caja_id")
    private Long aperturaCajaId;

    @Column(name = "tipo_comprobante", nullable = false, length = 20)
    private String tipoComprobante = "FACTURA";
    @Column(name = "serie_documento", length = 20)
    private String serieDocumento;
    @Column(name = "numero_documento", length = 50)
    private String numeroDocumento;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;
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
    private BigDecimal total = BigDecimal.ZERO;
    @Column(name = "total_pagado", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPagado = BigDecimal.ZERO;

    @Column(length = 500)
    private String observacion;
    @Column(nullable = false, length = 20)
    private String estado = "EMITIDA";
    @Column(name = "fecha_anulacion")
    private OffsetDateTime fechaAnulacion;
    @Column(name = "motivo_anulacion", length = 300)
    private String motivoAnulacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (fechaEmision == null) fechaEmision = LocalDate.now();
        if (estado == null) estado = "EMITIDA";
    }
}
