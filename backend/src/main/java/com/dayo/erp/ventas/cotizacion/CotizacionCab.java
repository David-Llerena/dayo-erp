package com.dayo.erp.ventas.cotizacion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_cotizacion_cab", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CotizacionCab {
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
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(name = "fecha_validez", nullable = false)
    private LocalDate fechaValidez;
    @Column(length = 500)
    private String observacion;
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
    @Column(nullable = false, length = 20)
    private String estado = "VIGENTE";
    @Column(name = "venta_id")
    private Long ventaId;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (fecha == null) fecha = LocalDate.now();
        if (estado == null) estado = "VIGENTE";
    }
}
