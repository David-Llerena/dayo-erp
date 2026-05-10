package com.dayo.erp.bancos.movimiento;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_transferencia_bancaria", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransferenciaBancaria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(name = "cuenta_origen_id", nullable = false)
    private Long cuentaOrigenId;
    @Column(name = "cuenta_destino_id", nullable = false)
    private Long cuentaDestinoId;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(length = 100)
    private String referencia;
    @Column(nullable = false, length = 300)
    private String descripcion;
    @Column(name = "movimiento_envio_id")
    private Long movimientoEnvioId;
    @Column(name = "movimiento_recepcion_id")
    private Long movimientoRecepcionId;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
    }
}
