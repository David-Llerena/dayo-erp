package com.dayo.erp.contabilidad.reportes;

import com.dayo.erp.contabilidad.asiento.AsientoCab;
import com.dayo.erp.contabilidad.asiento.AsientoCabRepository;
import com.dayo.erp.contabilidad.asiento.AsientoDetRepository;
import com.dayo.erp.contabilidad.cuenta.PlanCuenta;
import com.dayo.erp.contabilidad.cuenta.PlanCuentaRepository;
import com.dayo.erp.contabilidad.reportes.dto.ReportesDtos;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportesContablesService {

    private final AsientoCabRepository cabRepo;
    private final AsientoDetRepository detRepo;
    private final PlanCuentaRepository cuentaRepo;

    /**
     * Libro Diario: lista plana de todos los movimientos (filas) en un periodo,
     * ordenados por fecha y numero de asiento.
     */
    @Transactional(readOnly = true)
    public List<ReportesDtos.FilaLibroDiario> libroDiario(LocalDate desde, LocalDate hasta) {
        var asientos = cabRepo.buscar(null, "CONTABILIZADO", desde, hasta, null,
            org.springframework.data.domain.PageRequest.of(0, 10000)).getContent();
        Map<Long, PlanCuenta> cuentas = cuentaRepo.findAll().stream()
            .collect(Collectors.toMap(PlanCuenta::getId, c -> c));

        List<ReportesDtos.FilaLibroDiario> filas = new ArrayList<>();
        for (var a : asientos) {
            var dets = detRepo.findByAsientoIdOrderByOrden(a.getId());
            for (var d : dets) {
                PlanCuenta c = cuentas.get(d.getCuentaId());
                filas.add(ReportesDtos.FilaLibroDiario.builder()
                    .asientoId(a.getId()).numero(a.getNumero()).fecha(a.getFecha())
                    .tipo(a.getTipo()).descripcion(a.getDescripcion())
                    .documentoNumero(a.getDocumentoNumero())
                    .cuentaId(d.getCuentaId())
                    .cuentaCodigo(c != null ? c.getCodigo() : "?")
                    .cuentaNombre(c != null ? c.getNombre() : "?")
                    .debe(d.getDebe()).haber(d.getHaber())
                    .build());
            }
        }
        // Asientos ya vienen ordenados por fecha desc; invertir para asc
        filas.sort(Comparator.comparing(ReportesDtos.FilaLibroDiario::fecha)
            .thenComparing(ReportesDtos.FilaLibroDiario::asientoId));
        return filas;
    }

    /**
     * Libro Mayor de una cuenta: saldo inicial + movimientos del periodo + saldo final corrido.
     */
    @Transactional(readOnly = true)
    public ReportesDtos.LibroMayor libroMayor(Long cuentaId, LocalDate desde, LocalDate hasta) {
        PlanCuenta c = cuentaRepo.findById(cuentaId)
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));

        // Saldo inicial: suma debe-haber (o haber-debe segun naturaleza) hasta antes de "desde"
        Object[] previo = detRepo.saldoPrevio(cuentaId, desde);
        BigDecimal debePrevio = previo[0] != null ? (BigDecimal) previo[0] : BigDecimal.ZERO;
        BigDecimal haberPrevio = previo[1] != null ? (BigDecimal) previo[1] : BigDecimal.ZERO;
        BigDecimal saldoInicial = "DEUDORA".equals(c.getNaturaleza())
            ? debePrevio.subtract(haberPrevio)
            : haberPrevio.subtract(debePrevio);

        var movs = detRepo.mayorPorCuenta(cuentaId, desde, hasta);
        Map<Long, AsientoCab> asientos = new HashMap<>();
        for (var d : movs) {
            asientos.computeIfAbsent(d.getAsientoId(),
                id -> cabRepo.findById(id).orElse(null));
        }

        BigDecimal saldoCorrido = saldoInicial;
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        List<ReportesDtos.FilaLibroMayor> filas = new ArrayList<>();
        for (var d : movs) {
            BigDecimal delta = "DEUDORA".equals(c.getNaturaleza())
                ? d.getDebe().subtract(d.getHaber())
                : d.getHaber().subtract(d.getDebe());
            saldoCorrido = saldoCorrido.add(delta);
            totalDebe = totalDebe.add(d.getDebe());
            totalHaber = totalHaber.add(d.getHaber());
            AsientoCab cab = asientos.get(d.getAsientoId());
            filas.add(ReportesDtos.FilaLibroMayor.builder()
                .asientoId(d.getAsientoId())
                .numero(cab != null ? cab.getNumero() : "?")
                .fecha(cab != null ? cab.getFecha() : null)
                .descripcion(cab != null ? cab.getDescripcion() : "")
                .documentoNumero(cab != null ? cab.getDocumentoNumero() : null)
                .debe(d.getDebe()).haber(d.getHaber())
                .saldoCorrido(saldoCorrido)
                .build());
        }

        return ReportesDtos.LibroMayor.builder()
            .cuentaId(cuentaId).cuentaCodigo(c.getCodigo()).cuentaNombre(c.getNombre())
            .naturaleza(c.getNaturaleza())
            .saldoInicial(saldoInicial)
            .totalDebe(totalDebe).totalHaber(totalHaber)
            .saldoFinal(saldoCorrido)
            .movimientos(filas)
            .build();
    }

    /**
     * Balance de Comprobacion: para cada cuenta de movimiento, saldo inicial + debe + haber + saldo final.
     */
    @Transactional(readOnly = true)
    public List<ReportesDtos.FilaBalanceComprobacion> balanceComprobacion(LocalDate desde, LocalDate hasta) {
        var sumas = detRepo.sumasPorCuenta(desde, hasta);
        Map<Long, BigDecimal[]> mapa = new HashMap<>();
        for (var fila : sumas) {
            Long cuentaId = (Long) fila[0];
            BigDecimal d = (BigDecimal) fila[1];
            BigDecimal h = (BigDecimal) fila[2];
            mapa.put(cuentaId, new BigDecimal[]{d, h});
        }

        List<ReportesDtos.FilaBalanceComprobacion> resultado = new ArrayList<>();
        for (var c : cuentaRepo.findCuentasMovimiento()) {
            BigDecimal[] s = mapa.get(c.getId());
            BigDecimal debe = s != null ? s[0] : BigDecimal.ZERO;
            BigDecimal haber = s != null ? s[1] : BigDecimal.ZERO;

            // Saldo inicial = movimientos antes de "desde"
            BigDecimal saldoInicial = BigDecimal.ZERO;
            if (desde != null) {
                Object[] previo = detRepo.saldoPrevio(c.getId(), desde);
                BigDecimal dPrev = previo[0] != null ? (BigDecimal) previo[0] : BigDecimal.ZERO;
                BigDecimal hPrev = previo[1] != null ? (BigDecimal) previo[1] : BigDecimal.ZERO;
                saldoInicial = "DEUDORA".equals(c.getNaturaleza())
                    ? dPrev.subtract(hPrev) : hPrev.subtract(dPrev);
            }

            BigDecimal delta = "DEUDORA".equals(c.getNaturaleza())
                ? debe.subtract(haber) : haber.subtract(debe);
            BigDecimal saldoFinal = saldoInicial.add(delta);

            // Solo incluir cuentas con algun movimiento o saldo
            if (debe.signum() == 0 && haber.signum() == 0 && saldoInicial.signum() == 0) continue;

            resultado.add(ReportesDtos.FilaBalanceComprobacion.builder()
                .cuentaId(c.getId()).cuentaCodigo(c.getCodigo()).cuentaNombre(c.getNombre())
                .tipo(c.getTipo()).naturaleza(c.getNaturaleza()).nivel(c.getNivel())
                .saldoInicial(saldoInicial).totalDebe(debe).totalHaber(haber).saldoFinal(saldoFinal)
                .build());
        }
        return resultado;
    }

    /**
     * Estado de Resultados (P&G):
     *   Ingresos - Costos - Gastos = Utilidad neta
     */
    @Transactional(readOnly = true)
    public ReportesDtos.EstadoResultados estadoResultados(LocalDate desde, LocalDate hasta) {
        var balance = balanceComprobacion(desde, hasta);

        List<ReportesDtos.FilaResultado> ingresos = new ArrayList<>();
        List<ReportesDtos.FilaResultado> costos = new ArrayList<>();
        List<ReportesDtos.FilaResultado> gastos = new ArrayList<>();
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalCostos = BigDecimal.ZERO;
        BigDecimal totalGastos = BigDecimal.ZERO;

        for (var f : balance) {
            // Para cuentas de ingreso/costo/gasto, solo considerar movimientos del periodo
            // (no saldo inicial, ya que estas son cuentas de resultado)
            BigDecimal monto = "DEUDORA".equals(f.naturaleza())
                ? f.totalDebe().subtract(f.totalHaber())
                : f.totalHaber().subtract(f.totalDebe());
            if (monto.signum() == 0) continue;

            var fila = ReportesDtos.FilaResultado.builder()
                .codigo(f.cuentaCodigo()).nombre(f.cuentaNombre()).monto(monto.abs()).build();

            switch (f.tipo()) {
                case "INGRESO" -> {
                    // Devoluciones/descuentos son cuentas DEUDORAS dentro de ingresos -> restan
                    if ("DEUDORA".equals(f.naturaleza())) {
                        totalIngresos = totalIngresos.subtract(monto);
                        ingresos.add(ReportesDtos.FilaResultado.builder()
                            .codigo(f.cuentaCodigo()).nombre("(-) " + f.cuentaNombre())
                            .monto(monto).build());
                    } else {
                        totalIngresos = totalIngresos.add(monto);
                        ingresos.add(fila);
                    }
                }
                case "COSTO" -> { totalCostos = totalCostos.add(monto); costos.add(fila); }
                case "GASTO" -> { totalGastos = totalGastos.add(monto); gastos.add(fila); }
                default -> {}
            }
        }

        BigDecimal utilidadBruta = totalIngresos.subtract(totalCostos);
        BigDecimal utilidadOperativa = utilidadBruta.subtract(totalGastos);
        BigDecimal utilidadNeta = utilidadOperativa;

        return ReportesDtos.EstadoResultados.builder()
            .fechaInicio(desde).fechaFin(hasta)
            .totalIngresos(totalIngresos).totalCostos(totalCostos).totalGastos(totalGastos)
            .utilidadBruta(utilidadBruta).utilidadOperativa(utilidadOperativa).utilidadNeta(utilidadNeta)
            .ingresos(ingresos).costos(costos).gastos(gastos)
            .build();
    }

    /**
     * Balance General a una fecha de corte: Activos = Pasivos + Patrimonio + Utilidad del ejercicio
     */
    @Transactional(readOnly = true)
    public ReportesDtos.BalanceGeneral balanceGeneral(LocalDate fechaCorte) {
        // Saldo de cada cuenta agrupador y de movimiento hasta fechaCorte
        var balance = balanceComprobacion(null, fechaCorte);

        List<ReportesDtos.FilaBalance> activos = new ArrayList<>();
        List<ReportesDtos.FilaBalance> pasivos = new ArrayList<>();
        List<ReportesDtos.FilaBalance> patrimonio = new ArrayList<>();
        BigDecimal totalActivo = BigDecimal.ZERO;
        BigDecimal totalPasivo = BigDecimal.ZERO;
        BigDecimal totalPatrimonio = BigDecimal.ZERO;
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalCostosGastos = BigDecimal.ZERO;

        for (var f : balance) {
            if (f.saldoFinal().signum() == 0) continue;
            BigDecimal saldo = f.saldoFinal();
            switch (f.tipo()) {
                case "ACTIVO" -> {
                    totalActivo = totalActivo.add(saldo);
                    activos.add(new ReportesDtos.FilaBalance(f.cuentaCodigo(), f.cuentaNombre(), f.nivel(), saldo));
                }
                case "PASIVO" -> {
                    totalPasivo = totalPasivo.add(saldo);
                    pasivos.add(new ReportesDtos.FilaBalance(f.cuentaCodigo(), f.cuentaNombre(), f.nivel(), saldo));
                }
                case "PATRIMONIO" -> {
                    totalPatrimonio = totalPatrimonio.add(saldo);
                    patrimonio.add(new ReportesDtos.FilaBalance(f.cuentaCodigo(), f.cuentaNombre(), f.nivel(), saldo));
                }
                case "INGRESO" -> {
                    totalIngresos = totalIngresos.add(
                        "DEUDORA".equals(f.naturaleza()) ? saldo.negate() : saldo);
                }
                case "COSTO", "GASTO" -> totalCostosGastos = totalCostosGastos.add(saldo);
                default -> {}
            }
        }

        BigDecimal utilidadEjercicio = totalIngresos.subtract(totalCostosGastos);
        BigDecimal totalPatrimonioConUtilidad = totalPatrimonio.add(utilidadEjercicio);

        if (utilidadEjercicio.signum() != 0) {
            patrimonio.add(new ReportesDtos.FilaBalance(
                "3.2.02", "Utilidad del ejercicio", 3, utilidadEjercicio));
        }

        return ReportesDtos.BalanceGeneral.builder()
            .fechaCorte(fechaCorte)
            .totalActivo(totalActivo)
            .totalPasivo(totalPasivo)
            .totalPatrimonio(totalPatrimonioConUtilidad)
            .utilidadEjercicio(utilidadEjercicio)
            .activos(activos).pasivos(pasivos).patrimonio(patrimonio)
            .build();
    }
}
