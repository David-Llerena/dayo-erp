package com.dayo.erp.maestros.vehiculo;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_m_modelo_vehiculo", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ModeloVehiculo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "marca_id", nullable = false)
    private Long marcaId;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false)
    private Boolean activo = true;
}
