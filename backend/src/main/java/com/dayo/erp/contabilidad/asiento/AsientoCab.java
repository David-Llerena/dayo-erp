package com.dayo.erp.contabilidad.asiento;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_asiento_cab", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AsientoCab {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String numero;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(name = "periodo_id", nullable = false)
    private Long periodoId;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(nullable = false, length = 500)
    private String descripcion;
    @Column(length = 100)
    private String referencia;
    @Column(name = "documento_tipo", length = 30)
    private String documentoTipo;
    @Column(name = "documento_id")
    private Long documentoId;
    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;
    @Column(name = "total_debe", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDebe;
    @Column(name = "total_haber", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalHaber;
    @Column(nullable = false, length = 15)
    private String estado = "CONTABILIZADO";
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "fecha_anulacion")
    private OffsetDateTime fechaAnulacion;
    @Column(name = "motivo_anulacion", length = 500)
    private String motivoAnulacion;
    @Column(name = "asiento_reversa_id")
    private Long asientoReversaId;
    @Column(name = "asiento_original_id")
    private Long asientoOriginalId;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (estado == null) estado = "CONTABILIZADO";
    }
}
