package com.dayo.erp.inventario.tomafisica;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_m_toma_fisica_det", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TomaFisicaDet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "toma_id", nullable = false)
    private Long tomaId;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(name = "stock_sistema", nullable = false, precision = 14, scale = 4)
    private BigDecimal stockSistema;
    @Column(name = "stock_fisico", precision = 14, scale = 4)
    private BigDecimal stockFisico;
    @Column(precision = 14, scale = 4)
    private BigDecimal diferencia;
    @Column(length = 300)
    private String observacion;
}
