package com.dayo.erp.bancos.movimiento;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_movimiento_bancario", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoBancario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(name = "cuenta_bancaria_id", nullable = false)
    private Long cuentaBancariaId;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false, length = 30)
    private String tipo;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(name = "saldo_despues", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoDespues;
    @Column(nullable = false, length = 300)
    private String descripcion;
    @Column(length = 100)
    private String referencia;
    @Column(name = "documento_tipo", length = 30)
    private String documentoTipo;
    @Column(name = "documento_id")
    private Long documentoId;
    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;
    @Column(name = "cobro_id")
    private Long cobroId;
    @Column(name = "pago_id")
    private Long pagoId;
    @Column(name = "transaccion_pago_id")
    private Long transaccionPagoId;
    @Column(name = "transferencia_id")
    private Long transferenciaId;
    @Column(nullable = false)
    private Boolean conciliado = false;
    @Column(name = "conciliacion_id")
    private Long conciliacionId;
    @Column(length = 500)
    private String observacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (conciliado == null) conciliado = false;
    }
}
