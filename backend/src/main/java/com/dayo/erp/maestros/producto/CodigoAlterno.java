package com.dayo.erp.maestros.producto;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_m_codigo_alterno", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CodigoAlterno {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(nullable = false, length = 80)
    private String codigo;
    @Column(length = 200)
    private String descripcion;
}
