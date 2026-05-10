package com.dayo.erp.bancos.cuenta.dto;

import com.dayo.erp.bancos.cuenta.Banco;
import com.dayo.erp.bancos.cuenta.CuentaBancaria;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CuentaDtos {

    public record BancoDetalle(Long id, String codigo, String nombre, String swift, String pais, Boolean activo) {
        public static BancoDetalle from(Banco b) {
            return new BancoDetalle(b.getId(), b.getCodigo(), b.getNombre(), b.getSwift(), b.getPais(), b.getActivo());
        }
    }

    public record BancoCrearRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 15) String swift,
        @Size(max = 2) String pais
    ) {}

    @Builder
    public record CuentaDetalle(
        Long id, Long bancoId, String bancoNombre, String alias,
        String numeroCuenta, String tipoCuenta, String titular, String moneda,
        BigDecimal saldoInicial, BigDecimal saldoActual, BigDecimal saldoConciliado,
        LocalDate fechaApertura, Boolean activo, String observacion
    ) {
        public static CuentaDetalle from(CuentaBancaria c, String bancoNombre) {
            return CuentaDetalle.builder()
                .id(c.getId()).bancoId(c.getBancoId()).bancoNombre(bancoNombre)
                .alias(c.getAlias()).numeroCuenta(c.getNumeroCuenta())
                .tipoCuenta(c.getTipoCuenta()).titular(c.getTitular()).moneda(c.getMoneda())
                .saldoInicial(c.getSaldoInicial()).saldoActual(c.getSaldoActual())
                .saldoConciliado(c.getSaldoConciliado())
                .fechaApertura(c.getFechaApertura()).activo(c.getActivo())
                .observacion(c.getObservacion())
                .build();
        }
    }

    public record CuentaCrearRequest(
        @NotNull Long bancoId,
        @NotBlank @Size(max = 100) String alias,
        @NotBlank @Size(max = 40) String numeroCuenta,
        @NotBlank String tipoCuenta,
        @NotBlank @Size(max = 200) String titular,
        @Size(max = 3) String moneda,
        @NotNull @DecimalMin("0.00") BigDecimal saldoInicial,
        LocalDate fechaApertura,
        @Size(max = 500) String observacion
    ) {}

    public record CuentaEditarRequest(
        @NotBlank @Size(max = 100) String alias,
        @NotBlank @Size(max = 200) String titular,
        Boolean activo,
        @Size(max = 500) String observacion
    ) {}

    private CuentaDtos() {}
}
