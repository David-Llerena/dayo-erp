package com.dayo.erp.inventario.stock;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_stock", schema = "dayo")
@IdClass(StockId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Stock {
    @Id @Column(name = "producto_id")
    private Long productoId;
    @Id @Column(name = "bodega_id")
    private Long bodegaId;
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidad = BigDecimal.ZERO;
    @Column(name = "costo_promedio", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoPromedio = BigDecimal.ZERO;
    @Column(name = "fecha_ultimo_movimiento")
    private OffsetDateTime fechaUltimoMovimiento;
}
