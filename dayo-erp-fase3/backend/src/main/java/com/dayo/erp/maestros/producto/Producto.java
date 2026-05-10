package com.dayo.erp.maestros.producto;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tb_m_producto", schema = "dayo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;
    @Column(name = "codigo_barras", length = 50)
    private String codigoBarras;
    @Column(name = "codigo_fabricante", length = 50)
    private String codigoFabricante;
    @Column(nullable = false, length = 300)
    private String nombre;
    @Column(length = 1000)
    private String descripcion;
    @Column(name = "marca_id")
    private Long marcaId;
    @Column(name = "categoria_id")
    private Long categoriaId;
    @Column(name = "unidad_medida_id", nullable = false)
    private Long unidadMedidaId;
    @Column(name = "costo_promedio", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoPromedio = BigDecimal.ZERO;
    @Column(name = "costo_ultima_compra", nullable = false, precision = 14, scale = 4)
    private BigDecimal costoUltimaCompra = BigDecimal.ZERO;
    @Column(name = "precio_minorista", nullable = false, precision = 14, scale = 4)
    private BigDecimal precioMinorista = BigDecimal.ZERO;
    @Column(name = "precio_mayorista", nullable = false, precision = 14, scale = 4)
    private BigDecimal precioMayorista = BigDecimal.ZERO;
    @Column(name = "precio_especial", nullable = false, precision = 14, scale = 4)
    private BigDecimal precioEspecial = BigDecimal.ZERO;
    @Column(name = "iva_tarifa_id")
    private Long ivaTarifaId;
    @Column(name = "ice_tarifa_id")
    private Long iceTarifaId;
    @Column(name = "irbpnr_tarifa_id")
    private Long irbpnrTarifaId;
    @Column(name = "stock_minimo", nullable = false, precision = 14, scale = 4)
    private BigDecimal stockMinimo = BigDecimal.ZERO;
    @Column(name = "stock_maximo", nullable = false, precision = 14, scale = 4)
    private BigDecimal stockMaximo = BigDecimal.ZERO;
    @Column(name = "controla_stock", nullable = false)
    private Boolean controlaStock = true;
    @Column(name = "permite_decimales", nullable = false)
    private Boolean permiteDecimales = false;
    @Column(name = "imagen_path", length = 300)
    private String imagenPath;
    @Column(length = 1000)
    private String observaciones;
    @Column(nullable = false)
    private Boolean activo = true;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;
    @Column(name = "creado_por", length = 50)
    private String creadoPor;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = OffsetDateTime.now();
        if (activo == null) activo = true;
        if (controlaStock == null) controlaStock = true;
        if (permiteDecimales == null) permiteDecimales = false;
        if (costoPromedio == null) costoPromedio = BigDecimal.ZERO;
        if (costoUltimaCompra == null) costoUltimaCompra = BigDecimal.ZERO;
        if (precioMinorista == null) precioMinorista = BigDecimal.ZERO;
        if (precioMayorista == null) precioMayorista = BigDecimal.ZERO;
        if (precioEspecial == null) precioEspecial = BigDecimal.ZERO;
        if (stockMinimo == null) stockMinimo = BigDecimal.ZERO;
        if (stockMaximo == null) stockMaximo = BigDecimal.ZERO;
    }

    @PreUpdate
    void preUpdate() { fechaModificacion = OffsetDateTime.now(); }
}
