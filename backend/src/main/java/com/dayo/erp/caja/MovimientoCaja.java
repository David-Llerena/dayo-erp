package com.dayo.erp.caja;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_movimiento_caja", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoCaja {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "apertura_caja_id", nullable = false)
    private Long aperturaCajaId;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;
    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago = "EFECTIVO";
    @Column(nullable = false, length = 300)
    private String descripcion;
    @Column(name = "documento_tipo", length = 30)
    private String documentoTipo;
    @Column(name = "documento_id")
    private Long documentoId;
    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;
    @Column(nullable = false)
    private OffsetDateTime fecha;

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = OffsetDateTime.now();
        if (formaPago == null) formaPago = "EFECTIVO";
    }
}
