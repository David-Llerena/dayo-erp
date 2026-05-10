package com.dayo.erp.bancos.cuenta;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_cuenta_bancaria", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CuentaBancaria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;
    @Column(name = "banco_id", nullable = false)
    private Long bancoId;
    @Column(nullable = false, length = 100)
    private String alias;
    @Column(name = "numero_cuenta", nullable = false, length = 40)
    private String numeroCuenta;
    @Column(name = "tipo_cuenta", nullable = false, length = 20)
    private String tipoCuenta;
    @Column(nullable = false, length = 200)
    private String titular;
    @Column(nullable = false, length = 3)
    private String moneda = "USD";
    @Column(name = "saldo_inicial", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoInicial = BigDecimal.ZERO;
    @Column(name = "saldo_actual", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoActual = BigDecimal.ZERO;
    @Column(name = "saldo_conciliado", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoConciliado = BigDecimal.ZERO;
    @Column(name = "fecha_apertura")
    private LocalDate fechaApertura;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(length = 500)
    private String observacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = true;
        if (moneda == null) moneda = "USD";
        if (saldoInicial == null) saldoInicial = BigDecimal.ZERO;
        if (saldoActual == null) saldoActual = saldoInicial;
        if (saldoConciliado == null) saldoConciliado = BigDecimal.ZERO;
    }
}
