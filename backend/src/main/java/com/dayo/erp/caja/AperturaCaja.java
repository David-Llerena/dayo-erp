package com.dayo.erp.caja;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_apertura_caja", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AperturaCaja {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "caja_id", nullable = false)
    private Long cajaId;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "fecha_apertura", nullable = false, updatable = false)
    private OffsetDateTime fechaApertura;
    @Column(name = "monto_inicial", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoInicial = BigDecimal.ZERO;
    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;
    @Column(name = "monto_esperado", precision = 14, scale = 2)
    private BigDecimal montoEsperado;
    @Column(name = "monto_fisico", precision = 14, scale = 2)
    private BigDecimal montoFisico;
    @Column(precision = 14, scale = 2)
    private BigDecimal diferencia;
    @Column(name = "observacion_apertura", length = 300)
    private String observacionApertura;
    @Column(name = "observacion_cierre", length = 300)
    private String observacionCierre;
    @Column(nullable = false, length = 20)
    private String estado = "ABIERTA";

    @PrePersist
    void prePersist() {
        if (fechaApertura == null) fechaApertura = OffsetDateTime.now();
        if (estado == null) estado = "ABIERTA";
    }
}
