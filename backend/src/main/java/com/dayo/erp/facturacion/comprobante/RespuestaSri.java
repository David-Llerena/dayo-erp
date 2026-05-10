package com.dayo.erp.facturacion.comprobante;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_h_respuesta_sri", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RespuestaSri {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "comprobante_id", nullable = false)
    private Long comprobanteId;
    @Column(nullable = false, length = 30)
    private String operacion;
    @Column(name = "estado_respuesta", length = 50)
    private String estadoRespuesta;
    @Column(columnDefinition = "TEXT")
    private String mensaje;
    @Column(name = "detalle_xml", columnDefinition = "TEXT")
    private String detalleXml;
    @Column(nullable = false)
    private OffsetDateTime fecha;

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = OffsetDateTime.now();
    }
}
