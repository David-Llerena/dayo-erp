package com.dayo.erp.contabilidad.cuenta;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_m_cuenta_default", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CuentaDefault {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String concepto;
    @Column(name = "cuenta_id")
    private Long cuentaId;
    @Column(length = 300)
    private String descripcion;
}
