package com.dayo.erp.contabilidad.asiento;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_m_asiento_det", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AsientoDet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "asiento_id", nullable = false)
    private Long asientoId;
    @Column(name = "cuenta_id", nullable = false)
    private Long cuentaId;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal debe = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal haber = BigDecimal.ZERO;
    @Column(length = 300)
    private String descripcion;
    @Column(name = "entidad_tipo", length = 30)
    private String entidadTipo;
    @Column(name = "entidad_id")
    private Long entidadId;
    @Column(nullable = false)
    private Integer orden = 0;
}
