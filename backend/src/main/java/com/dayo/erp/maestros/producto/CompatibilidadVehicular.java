package com.dayo.erp.maestros.producto;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_r_producto_vehiculo", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompatibilidadVehicular {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(name = "modelo_id", nullable = false)
    private Long modeloId;
    @Column(name = "anio_desde")
    private Integer anioDesde;
    @Column(name = "anio_hasta")
    private Integer anioHasta;
    @Column(length = 300)
    private String observaciones;
}
