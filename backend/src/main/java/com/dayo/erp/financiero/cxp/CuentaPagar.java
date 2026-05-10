package com.dayo.erp.financiero.cxp;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_cuenta_pagar", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CuentaPagar {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "proveedor_id", nullable = false)
    private Long proveedorId;
    @Column(name = "documento_tipo", nullable = false, length = 20)
    private String documentoTipo;
    @Column(name = "documento_id", nullable = false)
    private Long documentoId;
    @Column(name = "documento_numero", nullable = false, length = 50)
    private String documentoNumero;
    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;
    @Column(name = "monto_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoTotal;
    @Column(name = "monto_pagado", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoPagado = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldo;
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";
    @Column(length = 300)
    private String observacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (montoPagado == null) montoPagado = BigDecimal.ZERO;
        if (saldo == null) saldo = montoTotal;
        if (estado == null) estado = "PENDIENTE";
    }
}
