package com.dayo.erp.ventas.cotizacion;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_m_cotizacion_det", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CotizacionDet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "cotizacion_id", nullable = false)
    private Long cotizacionId;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidad;
    @Column(name = "precio_unitario", nullable = false, precision = 14, scale = 4)
    private BigDecimal precioUnitario;
    @Column(name = "descuento_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;
    @Column(name = "descuento_valor", nullable = false, precision = 14, scale = 2)
    private BigDecimal descuentoValor = BigDecimal.ZERO;
    @Column(name = "iva_tarifa_id")
    private Long ivaTarifaId;
    @Column(name = "iva_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal ivaPorcentaje = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
}
