package com.dayo.erp.configuracion.parametro;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_parametro", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Parametro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String clave;
    @Column(length = 500)
    private String valor;
    @Column(length = 300)
    private String descripcion;
    @Column(name = "tipo_dato", nullable = false, length = 20)
    private String tipoDato = "STRING";
    @Column(length = 50)
    private String grupo;
    @Column(nullable = false)
    private Boolean editable = true;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;
    @Column(name = "modificado_por", length = 50)
    private String modificadoPor;

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }
}
