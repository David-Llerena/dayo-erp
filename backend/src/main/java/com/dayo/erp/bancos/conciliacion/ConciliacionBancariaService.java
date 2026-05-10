package com.dayo.erp.bancos.conciliacion;

import com.dayo.erp.bancos.conciliacion.dto.ConciliacionDtos;
import com.dayo.erp.bancos.cuenta.CuentaBancaria;
import com.dayo.erp.bancos.cuenta.CuentaBancariaRepository;
import com.dayo.erp.bancos.movimiento.MovimientoBancario;
import com.dayo.erp.bancos.movimiento.MovimientoBancarioRepository;
import com.dayo.erp.bancos.movimiento.MovimientoBancarioService;
import com.dayo.erp.configuracion.parametro.ParametroRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConciliacionBancariaService {

    private final ConciliacionRepository repo;
    private final ExtractoLineaRepository lineaRepo;
    private final CuentaBancariaRepository cuentaRepo;
    private final MovimientoBancarioRepository movRepo;
    private final MovimientoBancarioService movService;
    private final UsuarioRepository usuarioRepo;
    private final ParametroRepository paramRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<ConciliacionDtos.ConciliacionDetalle> buscar(Long cuentaId, String estado,
                                                                int page, int size) {
        return repo.buscar(cuentaId, estado, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public ConciliacionDtos.ConciliacionDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Conciliacion no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<ConciliacionDtos.LineaExtracto> lineas(Long conciliacionId) {
        if (!repo.existsById(conciliacionId)) throw BusinessException.notFound("Conciliacion no encontrada");
        return lineaRepo.findByConciliacionIdOrderByFecha(conciliacionId).stream()
            .map(ConciliacionDtos.LineaExtracto::from).toList();
    }

    private ConciliacionDtos.ConciliacionDetalle toDetalle(ConciliacionBancaria c) {
        String alias = cuentaRepo.findById(c.getCuentaBancariaId())
            .map(CuentaBancaria::getAlias).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        var lineas = lineaRepo.findByConciliacionIdOrderByFecha(c.getId());
        int total = lineas.size();
        int matched = (int) lineas.stream().filter(l -> "MATCHEADO".equals(l.getEstado())).count();
        int noEnc = (int) lineas.stream().filter(l -> "NO_ENCONTRADO".equals(l.getEstado())).count();
        return ConciliacionDtos.ConciliacionDetalle.from(c, alias, usuario, total, matched, noEnc);
    }

    @Transactional
    public ConciliacionDtos.ConciliacionDetalle crear(ConciliacionDtos.CrearConciliacionRequest req) {
        if (req.fechaFin().isBefore(req.fechaInicio())) {
            throw new BusinessException("Fecha fin no puede ser anterior a fecha inicio");
        }
        var cuenta = cuentaRepo.findById(req.cuentaBancariaId())
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));

        // Saldo inicial ERP = saldo_inicial_cuenta + suma movimientos antes de fechaInicio
        BigDecimal saldoInicialErp = cuenta.getSaldoInicial()
            .add(movRepo.sumaMovimientosAntesDe(cuenta.getId(), req.fechaInicio()));

        // Saldo final ERP = saldo inicial + movimientos en periodo
        var movsPeriodo = movRepo.noConciliadosEnPeriodo(cuenta.getId(), req.fechaInicio(), req.fechaFin());
        BigDecimal sumaPeriodo = BigDecimal.ZERO;
        for (var m : movsPeriodo) {
            sumaPeriodo = sumaPeriodo.add(movService.esEntrada(m.getTipo()) ? m.getMonto() : m.getMonto().negate());
        }
        BigDecimal saldoFinalErp = saldoInicialErp.add(sumaPeriodo);

        long count = repo.count();
        ConciliacionBancaria c = ConciliacionBancaria.builder()
            .codigo(String.format("CB-%06d", count + 1))
            .cuentaBancariaId(req.cuentaBancariaId())
            .fechaInicio(req.fechaInicio()).fechaFin(req.fechaFin())
            .saldoInicialExtracto(req.saldoInicialExtracto())
            .saldoFinalExtracto(req.saldoFinalExtracto())
            .saldoInicialErp(saldoInicialErp).saldoFinalErp(saldoFinalErp)
            .diferencia(req.saldoFinalExtracto().subtract(saldoFinalErp))
            .observacion(req.observacion())
            .usuarioId(obtenerUsuarioId())
            .estado("BORRADOR")
            .build();
        c = repo.save(c);
        auditoria.registrar("CREAR", "CONCILIACION", String.valueOf(c.getId()),
            "Conciliacion " + c.getCodigo() + " del " + req.fechaInicio() + " al " + req.fechaFin());
        return toDetalle(c);
    }

    @Transactional
    public List<ConciliacionDtos.LineaExtracto> agregarLineas(Long conciliacionId,
                                                                 ConciliacionDtos.AgregarLineasBatchRequest req) {
        ConciliacionBancaria c = repo.findById(conciliacionId)
            .orElseThrow(() -> BusinessException.notFound("Conciliacion no encontrada"));
        if ("CERRADA".equals(c.getEstado()) || "ANULADA".equals(c.getEstado())) {
            throw new BusinessException("La conciliacion no acepta nuevas lineas");
        }

        List<ExtractoLinea> nuevas = new ArrayList<>();
        for (var l : req.lineas()) {
            if (!"CREDITO".equals(l.tipo()) && !"DEBITO".equals(l.tipo())) {
                throw new BusinessException("Tipo invalido: " + l.tipo() + " (debe ser CREDITO o DEBITO)");
            }
            ExtractoLinea linea = ExtractoLinea.builder()
                .conciliacionId(conciliacionId)
                .fecha(l.fecha()).descripcion(l.descripcion()).referencia(l.referencia())
                .monto(l.monto()).tipo(l.tipo())
                .estado("PENDIENTE")
                .build();
            nuevas.add(lineaRepo.save(linea));
        }

        if (!"EN_PROGRESO".equals(c.getEstado())) {
            c.setEstado("EN_PROGRESO");
            repo.save(c);
        }
        return nuevas.stream().map(ConciliacionDtos.LineaExtracto::from).toList();
    }

    /**
     * Auto-match heuristico: para cada linea PENDIENTE del extracto, busca movimientos del ERP
     * en el mismo periodo, no conciliados, con monto coincidente (dentro de tolerancia)
     * y fecha cercana (dentro de tolerancia_match_dias).
     */
    @Transactional
    public ConciliacionDtos.ConciliacionDetalle autoMatch(Long conciliacionId) {
        ConciliacionBancaria c = repo.findById(conciliacionId)
            .orElseThrow(() -> BusinessException.notFound("Conciliacion no encontrada"));
        if ("CERRADA".equals(c.getEstado()) || "ANULADA".equals(c.getEstado())) {
            throw new BusinessException("La conciliacion no se puede modificar");
        }

        int diasTolerancia = Integer.parseInt(paramValor("bancos.tolerancia_match_dias", "3"));
        BigDecimal tolMonto = new BigDecimal(paramValor("bancos.tolerancia_match_monto", "0.01"));

        var pendientes = lineaRepo.findByConciliacionIdAndEstadoOrderByFecha(conciliacionId, "PENDIENTE");
        var movs = movRepo.noConciliadosEnPeriodo(c.getCuentaBancariaId(),
            c.getFechaInicio().minusDays(diasTolerancia),
            c.getFechaFin().plusDays(diasTolerancia));
        Set<Long> usados = new HashSet<>();
        int matched = 0;

        for (var linea : pendientes) {
            // Buscar movimiento que matchee:
            //  - Mismo "signo" (CREDITO=entrada, DEBITO=salida)
            //  - Monto dentro de tolerancia
            //  - Fecha dentro de diasTolerancia
            //  - Aun no usado
            for (var m : movs) {
                if (usados.contains(m.getId())) continue;
                boolean signoOk = ("CREDITO".equals(linea.tipo()) && movService.esEntrada(m.getTipo())) ||
                                  ("DEBITO".equals(linea.tipo()) && movService.esSalida(m.getTipo()));
                if (!signoOk) continue;
                BigDecimal diff = m.getMonto().subtract(linea.getMonto()).abs();
                if (diff.compareTo(tolMonto) > 0) continue;
                long deltaDias = Math.abs(ChronoUnit.DAYS.between(m.getFecha(), linea.getFecha()));
                if (deltaDias > diasTolerancia) continue;

                // Match!
                linea.setMovimientoMatchedId(m.getId());
                linea.setEstado("MATCHEADO");
                lineaRepo.save(linea);
                m.setConciliado(true);
                m.setConciliacionId(conciliacionId);
                movRepo.save(m);
                usados.add(m.getId());
                matched++;
                break;
            }
        }

        c.setMovimientosConciliados(c.getMovimientosConciliados() + matched);
        repo.save(c);
        auditoria.registrar("AUTO_MATCH", "CONCILIACION", String.valueOf(conciliacionId),
            matched + " lineas matcheadas automaticamente");
        return toDetalle(c);
    }

    /**
     * Match manual: el usuario especifica que linea del extracto corresponde a que movimiento del ERP.
     */
    @Transactional
    public ConciliacionDtos.LineaExtracto matchearManual(Long conciliacionId,
                                                            ConciliacionDtos.MatchearRequest req) {
        ConciliacionBancaria c = repo.findById(conciliacionId)
            .orElseThrow(() -> BusinessException.notFound("Conciliacion no encontrada"));
        if ("CERRADA".equals(c.getEstado()) || "ANULADA".equals(c.getEstado())) {
            throw new BusinessException("La conciliacion no se puede modificar");
        }

        ExtractoLinea linea = lineaRepo.findById(req.lineaExtractoId())
            .orElseThrow(() -> BusinessException.notFound("Linea no encontrada"));
        if (!linea.getConciliacionId().equals(conciliacionId)) {
            throw new BusinessException("La linea no pertenece a esta conciliacion");
        }
        if (linea.getMovimientoMatchedId() != null) {
            throw new BusinessException("La linea ya esta matcheada");
        }

        MovimientoBancario m = movRepo.findById(req.movimientoBancarioId())
            .orElseThrow(() -> BusinessException.notFound("Movimiento no encontrado"));
        if (!m.getCuentaBancariaId().equals(c.getCuentaBancariaId())) {
            throw new BusinessException("El movimiento no pertenece a la cuenta de esta conciliacion");
        }
        if (Boolean.TRUE.equals(m.getConciliado())) {
            throw new BusinessException("El movimiento ya esta conciliado");
        }

        linea.setMovimientoMatchedId(m.getId());
        linea.setEstado("MATCHEADO");
        lineaRepo.save(linea);

        m.setConciliado(true);
        m.setConciliacionId(conciliacionId);
        movRepo.save(m);

        c.setMovimientosConciliados(c.getMovimientosConciliados() + 1);
        repo.save(c);

        return ConciliacionDtos.LineaExtracto.from(linea);
    }

    /**
     * Marca una linea como NO_ENCONTRADA o IGNORADA (no aparece en el ERP).
     */
    @Transactional
    public ConciliacionDtos.LineaExtracto marcarLineaNoEncontrada(Long conciliacionId, Long lineaId,
                                                                     boolean ignorar) {
        ExtractoLinea linea = lineaRepo.findById(lineaId)
            .orElseThrow(() -> BusinessException.notFound("Linea no encontrada"));
        if (!linea.getConciliacionId().equals(conciliacionId)) {
            throw new BusinessException("La linea no pertenece a esta conciliacion");
        }
        if (linea.getMovimientoMatchedId() != null) {
            throw new BusinessException("La linea ya esta matcheada, primero desmatchea");
        }
        linea.setEstado(ignorar ? "IGNORADO" : "NO_ENCONTRADO");
        lineaRepo.save(linea);
        return ConciliacionDtos.LineaExtracto.from(linea);
    }

    /**
     * Cierra la conciliacion. A partir de aqui no se puede modificar.
     * Actualiza el saldo conciliado de la cuenta bancaria.
     */
    @Transactional
    public ConciliacionDtos.ConciliacionDetalle cerrar(Long conciliacionId,
                                                         ConciliacionDtos.CerrarRequest req) {
        ConciliacionBancaria c = repo.findById(conciliacionId)
            .orElseThrow(() -> BusinessException.notFound("Conciliacion no encontrada"));
        if ("CERRADA".equals(c.getEstado())) {
            throw new BusinessException("La conciliacion ya esta cerrada");
        }
        if ("ANULADA".equals(c.getEstado())) {
            throw new BusinessException("La conciliacion esta anulada");
        }

        c.setEstado("CERRADA");
        c.setFechaCierre(OffsetDateTime.now());
        if (req.observacion() != null && !req.observacion().isBlank()) {
            c.setObservacion(req.observacion());
        }
        repo.save(c);

        // Actualizar saldo conciliado de la cuenta
        var cuenta = cuentaRepo.findForUpdate(c.getCuentaBancariaId())
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
        cuenta.setSaldoConciliado(c.getSaldoFinalExtracto());
        cuentaRepo.save(cuenta);

        auditoria.registrar("CERRAR", "CONCILIACION", String.valueOf(conciliacionId),
            "Conciliacion cerrada con diferencia $" + c.getDiferencia());
        return toDetalle(c);
    }

    private String paramValor(String clave, String defaultV) {
        return paramRepo.findByClave(clave).map(p -> p.getValor()).orElse(defaultV);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
