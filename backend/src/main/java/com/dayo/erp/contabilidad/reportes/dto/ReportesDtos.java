package com.dayo.erp.contabilidad.reportes.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReportesDtos {

    public record RangoFechas(@NotNull LocalDate desde, @NotNull LocalDate hasta) {}

    @Builder
    public record FilaLibroDiario(
        Long asientoId, String numero, LocalDate fecha, String tipo,
        String descripcion, String documentoNumero,
        Long cuentaId, String cuentaCodigo, String cuentaNombre,
        BigDecimal debe, BigDecimal haber
    ) {}

    @Builder
    public record LibroMayor(
        Long cuentaId, String cuentaCodigo, String cuentaNombre, String naturaleza,
        BigDecimal saldoInicial,
        BigDecimal totalDebe, BigDecimal totalHaber,
        BigDecimal saldoFinal,
        List<FilaLibroMayor> movimientos
    ) {}

    @Builder
    public record FilaLibroMayor(
        Long asientoId, String numero, LocalDate fecha, String descripcion,
        String documentoNumero,
        BigDecimal debe, BigDecimal haber, BigDecimal saldoCorrido
    ) {}

    @Builder
    public record FilaBalanceComprobacion(
        Long cuentaId, String cuentaCodigo, String cuentaNombre, String tipo, String naturaleza,
        Integer nivel,
        BigDecimal saldoInicial, BigDecimal totalDebe, BigDecimal totalHaber, BigDecimal saldoFinal
    ) {}

    @Builder
    public record EstadoResultados(
        LocalDate fechaInicio, LocalDate fechaFin,
        BigDecimal totalIngresos, BigDecimal totalCostos, BigDecimal totalGastos,
        BigDecimal utilidadBruta, BigDecimal utilidadOperativa, BigDecimal utilidadNeta,
        List<FilaResultado> ingresos, List<FilaResultado> costos, List<FilaResultado> gastos
    ) {}

    @Builder
    public record FilaResultado(String codigo, String nombre, BigDecimal monto) {}

    @Builder
    public record BalanceGeneral(
        LocalDate fechaCorte,
        BigDecimal totalActivo, BigDecimal totalPasivo, BigDecimal totalPatrimonio,
        BigDecimal utilidadEjercicio,
        List<FilaBalance> activos, List<FilaBalance> pasivos, List<FilaBalance> patrimonio
    ) {}

    @Builder
    public record FilaBalance(String codigo, String nombre, Integer nivel, BigDecimal saldo) {}

    private ReportesDtos() {}
}
