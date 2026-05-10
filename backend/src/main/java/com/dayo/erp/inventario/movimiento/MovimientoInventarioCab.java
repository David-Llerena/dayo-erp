package com.dayo.erp.inventario.movimiento;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_movimiento_inventario_cab", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoInventarioCab {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String numero;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(name = "bodega_origen_id")
    private Long bodegaOrigenId;
    @Column(name = "bodega_destino_id")
    private Long bodegaDestinoId;
    @Column(nullable = false, length = 50)
    private String motivo;
    @Column(length = 500)
    private String observacion;
    @Column(nullable = false, length = 20)
    private String estado = "BORRADOR";
    @Column(nullable = false)
    private OffsetDateTime fecha;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "fecha_aplicado")
    private OffsetDateTime fechaAplicado;

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = OffsetDateTime.now();
        if (estado == null) estado = "BORRADOR";
    }
}
