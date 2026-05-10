package com.dayo.erp.inventario.movimiento;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_m_movimiento_inventario_det", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoInventarioDet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "movimiento_id", nullable = false)
    private Long movimientoId;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidad;
    @Column(name = "costo_unitario", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoUnitario = BigDecimal.ZERO;
}
