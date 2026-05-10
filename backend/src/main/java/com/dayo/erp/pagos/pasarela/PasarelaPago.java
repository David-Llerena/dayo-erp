package com.dayo.erp.pagos.pasarela;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_pasarela_pago", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PasarelaPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(nullable = false, length = 30)
    private String proveedor;
    @Column(nullable = false)
    private Boolean activo = false;
    @Column(nullable = false, length = 15)
    private String ambiente = "PRUEBAS";

    @Column(name = "api_key", length = 500)
    private String apiKey;
    @Column(name = "api_secret", length = 500)
    private String apiSecret;
    @Column(name = "merchant_id", length = 150)
    private String merchantId;
    @Column(name = "webhook_secret", length = 500)
    private String webhookSecret;

    @Column(name = "url_base_pruebas", length = 300)
    private String urlBasePruebas;
    @Column(name = "url_base_produccion", length = 300)
    private String urlBaseProduccion;

    @Column(name = "config_extra", columnDefinition = "TEXT")
    private String configExtra;

    @Column(nullable = false, length = 3)
    private String moneda = "USD";
    @Column(name = "comision_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal comisionPorcentaje = BigDecimal.ZERO;
    @Column(name = "comision_fija", nullable = false, precision = 10, scale = 2)
    private BigDecimal comisionFija = BigDecimal.ZERO;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = false;
        if (ambiente == null) ambiente = "PRUEBAS";
        if (moneda == null) moneda = "USD";
        if (comisionPorcentaje == null) comisionPorcentaje = BigDecimal.ZERO;
        if (comisionFija == null) comisionFija = BigDecimal.ZERO;
    }

    public String urlBase() {
        return "PRODUCCION".equals(ambiente) ? urlBaseProduccion : urlBasePruebas;
    }
}
