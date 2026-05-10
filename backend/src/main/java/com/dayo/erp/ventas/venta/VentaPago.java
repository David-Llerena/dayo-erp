package com.dayo.erp.ventas.venta;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_m_venta_pago", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VentaPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "venta_id", nullable = false)
    private Long ventaId;
    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(length = 100)
    private String referencia;
}
