package com.dayo.erp.inventario.kardex;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_kardex", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Kardex {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(name = "bodega_id", nullable = false)
    private Long bodegaId;
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private String tipoMovimiento;
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidad;
    @Column(name = "saldo_anterior", nullable = false, precision = 14, scale = 4)
    private BigDecimal saldoAnterior;
    @Column(name = "saldo_nuevo", nullable = false, precision = 14, scale = 4)
    private BigDecimal saldoNuevo;
    @Column(name = "costo_unitario", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoUnitario;
    @Column(name = "costo_total", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoTotal;
    @Column(name = "documento_tipo", length = 30)
    private String documentoTipo;
    @Column(name = "documento_id")
    private Long documentoId;
    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;
    @Column(length = 500)
    private String observacion;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime fecha;
    @Column(nullable = false, length = 50, updatable = false)
    private String usuario;

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = OffsetDateTime.now();
        if (cantidad != null && costoUnitario != null) {
            costoTotal = cantidad.abs().multiply(costoUnitario);
        }
    }
}
