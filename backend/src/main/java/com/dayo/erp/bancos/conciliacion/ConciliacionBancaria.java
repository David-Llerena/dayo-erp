package com.dayo.erp.bancos.conciliacion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_conciliacion_bancaria", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConciliacionBancaria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(name = "cuenta_bancaria_id", nullable = false)
    private Long cuentaBancariaId;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;
    @Column(name = "saldo_inicial_extracto", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoInicialExtracto;
    @Column(name = "saldo_final_extracto", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoFinalExtracto;
    @Column(name = "saldo_inicial_erp", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoInicialErp;
    @Column(name = "saldo_final_erp", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoFinalErp;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal diferencia = BigDecimal.ZERO;
    @Column(name = "movimientos_conciliados", nullable = false)
    private Integer movimientosConciliados = 0;
    @Column(nullable = false, length = 20)
    private String estado = "BORRADOR";
    @Column(length = 1000)
    private String observacion;
    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "BORRADOR";
        if (diferencia == null) diferencia = BigDecimal.ZERO;
        if (movimientosConciliados == null) movimientosConciliados = 0;
    }
}
