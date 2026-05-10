package com.dayo.erp.maestros.unidadmedida;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_m_unidad_medida", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UnidadMedida {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 10)
    private String codigo;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(name = "permite_decimales", nullable = false)
    private Boolean permiteDecimales = false;
    @Column(nullable = false)
    private Boolean activo = true;
}
