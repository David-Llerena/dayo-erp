package com.dayo.erp.contabilidad.cuenta.dto;

import com.dayo.erp.contabilidad.cuenta.CuentaDefault;
import com.dayo.erp.contabilidad.cuenta.PlanCuenta;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CuentaContableDtos {

    @Builder
    public record CuentaDetalle(
        Long id, String codigo, String nombre, Long padreId, String padreCodigo,
        Integer nivel, String tipo, String naturaleza, Boolean movimiento, Boolean activo,
        String descripcion, BigDecimal saldo
    ) {
        public static CuentaDetalle from(PlanCuenta c, String padreCodigo) {
            return CuentaDetalle.builder()
                .id(c.getId()).codigo(c.getCodigo()).nombre(c.getNombre())
                .padreId(c.getPadreId()).padreCodigo(padreCodigo)
                .nivel(c.getNivel()).tipo(c.getTipo()).naturaleza(c.getNaturaleza())
                .movimiento(c.getMovimiento()).activo(c.getActivo())
                .descripcion(c.getDescripcion()).saldo(c.getSaldo())
                .build();
        }
    }

    @Builder
    public record CuentaArbol(
        Long id, String codigo, String nombre, String tipo, String naturaleza,
        Boolean movimiento, Boolean activo, BigDecimal saldo, Integer nivel,
        List<CuentaArbol> hijos
    ) {
        public static CuentaArbol from(PlanCuenta c) {
            return CuentaArbol.builder()
                .id(c.getId()).codigo(c.getCodigo()).nombre(c.getNombre())
                .tipo(c.getTipo()).naturaleza(c.getNaturaleza())
                .movimiento(c.getMovimiento()).activo(c.getActivo())
                .saldo(c.getSaldo()).nivel(c.getNivel())
                .hijos(new ArrayList<>())
                .build();
        }
    }

    public record CuentaCrearRequest(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 200) String nombre,
        Long padreId,
        @NotBlank String tipo,
        @NotBlank String naturaleza,
        Boolean movimiento,
        @Size(max = 500) String descripcion
    ) {}

    public record CuentaEditarRequest(
        @NotBlank @Size(max = 200) String nombre,
        Boolean activo,
        Boolean movimiento,
        @Size(max = 500) String descripcion
    ) {}

    public record CuentaDefaultDetalle(Long id, String concepto, Long cuentaId, String cuentaCodigo,
                                          String cuentaNombre, String descripcion) {
        public static CuentaDefaultDetalle from(CuentaDefault d, PlanCuenta cuenta) {
            return new CuentaDefaultDetalle(
                d.getId(), d.getConcepto(), d.getCuentaId(),
                cuenta != null ? cuenta.getCodigo() : null,
                cuenta != null ? cuenta.getNombre() : null,
                d.getDescripcion()
            );
        }
    }

    public record AsignarCuentaDefaultRequest(@NotBlank String concepto, @NotNull Long cuentaId) {}

    private CuentaContableDtos() {}
}
