package com.dayo.erp.financiero.cxc;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_cobro", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cobro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "cuenta_cobrar_id", nullable = false)
    private Long cuentaCobrarId;
    @Column(name = "apertura_caja_id")
    private Long aperturaCajaId;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago;
    @Column(length = 100)
    private String referencia;
    @Column(length = 300)
    private String observacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (fecha == null) fecha = LocalDate.now();
    }
}
