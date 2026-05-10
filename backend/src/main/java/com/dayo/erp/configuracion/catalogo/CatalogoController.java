package com.dayo.erp.configuracion.catalogo;

import com.dayo.erp.common.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
@Tag(name = "Catalogos SRI")
public class CatalogoController {

    private final EntityManager em;

    @GetMapping("/tipos-comprobante")
    @PreAuthorize("isAuthenticated()")
    @SuppressWarnings("unchecked")
    public ApiResponse<List<Map<String, Object>>> tiposComprobante() {
        var rows = em.createNativeQuery(
            "SELECT codigo, nombre, abreviatura, activo FROM dayo.tb_m_tipo_comprobante WHERE activo = TRUE ORDER BY codigo"
        ).getResultList();
        return ApiResponse.ok(mapearFilas(rows, "codigo", "nombre", "abreviatura", "activo"));
    }

    @GetMapping("/tipos-identificacion")
    @PreAuthorize("isAuthenticated()")
    @SuppressWarnings("unchecked")
    public ApiResponse<List<Map<String, Object>>> tiposIdentificacion() {
        var rows = em.createNativeQuery(
            "SELECT codigo, nombre, longitud, activo FROM dayo.tb_m_tipo_identificacion WHERE activo = TRUE ORDER BY codigo"
        ).getResultList();
        return ApiResponse.ok(mapearFilas(rows, "codigo", "nombre", "longitud", "activo"));
    }

    @GetMapping("/tipos-impuesto")
    @PreAuthorize("isAuthenticated()")
    @SuppressWarnings("unchecked")
    public ApiResponse<List<Map<String, Object>>> tiposImpuesto() {
        var rows = em.createNativeQuery(
            "SELECT codigo, nombre, activo FROM dayo.tb_m_tipo_impuesto WHERE activo = TRUE ORDER BY codigo"
        ).getResultList();
        return ApiResponse.ok(mapearFilas(rows, "codigo", "nombre", "activo"));
    }

    @GetMapping("/tarifas-impuesto")
    @PreAuthorize("isAuthenticated()")
    @SuppressWarnings("unchecked")
    public ApiResponse<List<Map<String, Object>>> tarifasImpuesto(@RequestParam(required = false) String tipoImpuesto) {
        String sql = "SELECT id, tipo_impuesto, codigo, nombre, porcentaje, activo FROM dayo.tb_m_tarifa_impuesto WHERE activo = TRUE";
        if (tipoImpuesto != null) sql += " AND tipo_impuesto = '" + tipoImpuesto.replace("'", "") + "'";
        sql += " ORDER BY tipo_impuesto, codigo";
        var rows = em.createNativeQuery(sql).getResultList();
        return ApiResponse.ok(mapearFilas(rows, "id", "tipoImpuesto", "codigo", "nombre", "porcentaje", "activo"));
    }

    @GetMapping("/formas-pago")
    @PreAuthorize("isAuthenticated()")
    @SuppressWarnings("unchecked")
    public ApiResponse<List<Map<String, Object>>> formasPago() {
        var rows = em.createNativeQuery(
            "SELECT codigo, nombre, activo FROM dayo.tb_m_forma_pago WHERE activo = TRUE ORDER BY codigo"
        ).getResultList();
        return ApiResponse.ok(mapearFilas(rows, "codigo", "nombre", "activo"));
    }

    private List<Map<String, Object>> mapearFilas(List<?> rows, String... columnas) {
        return rows.stream().map(row -> {
            Object[] arr = (Object[]) row;
            java.util.LinkedHashMap<String, Object> m = new java.util.LinkedHashMap<>();
            for (int i = 0; i < columnas.length && i < arr.length; i++) {
                m.put(columnas[i], arr[i]);
            }
            return (Map<String, Object>) m;
        }).toList();
    }
}
