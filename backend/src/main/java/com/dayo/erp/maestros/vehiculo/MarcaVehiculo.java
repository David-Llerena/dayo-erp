package com.dayo.erp.maestros.vehiculo;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_m_marca_vehiculo", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MarcaVehiculo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;
    @Column(name = "pais_origen", length = 80)
    private String paisOrigen;
    @Column(nullable = false)
    private Boolean activo = true;
}
