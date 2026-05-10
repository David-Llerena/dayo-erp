package com.dayo.erp.contabilidad.asiento;

import com.dayo.erp.contabilidad.asiento.dto.AsientoDtos;
import com.dayo.erp.contabilidad.cuenta.PlanCuenta;
import com.dayo.erp.contabilidad.cuenta.PlanCuentaRepository;
import com.dayo.erp.contabilidad.periodo.PeriodoContable;
import com.dayo.erp.contabilidad.periodo.PeriodoRepository;
import com.dayo.erp.contabilidad.periodo.PeriodoService;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoService {

    private final AsientoCabRepository cabRepo;
    private final AsientoDetRepository detRepo;
    private final PlanCuentaRepository cuentaRepo;
    private final PeriodoRepository periodoRepo;
    private final PeriodoService periodoService;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<AsientoDtos.AsientoDetalle> buscar(String tipo, String estado,
                                                      LocalDate desde, LocalDate hasta, Long periodoId,
                                                      int page, int size) {
        return cabRepo.buscar(tipo, estado, desde, hasta, periodoId,
                                PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalleResumen);
    }

    @Transactional(readOnly = true)
    public AsientoDtos.AsientoDetalle obtener(Long id) {
        var c = cabRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Asiento no encontrado"));
        return toDetalleCompleto(c);
    }

    private AsientoDtos.AsientoDetalle toDetalleResumen(AsientoCab c) {
        String periodo = periodoRepo.findById(c.getPeriodoId()).map(PeriodoContable::getNombre).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        return AsientoDtos.AsientoDetalle.from(c, periodo, usuario, List.of());
    }

    private AsientoDtos.AsientoDetalle toDetalleCompleto(AsientoCab c) {
        String periodo = periodoRepo.findById(c.getPeriodoId()).map(PeriodoContable::getNombre).orElse("?");
        String usuario = usuarioRepo.findById(c.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        var lineas = detRepo.findByAsientoIdOrderByOrden(c.getId()).stream().map(d -> {
            PlanCuenta cuenta = cuentaRepo.findById(d.getCuentaId()).orElse(null);
            return AsientoDtos.LineaDetalle.from(d,
                cuenta != null ? cuenta.getCodigo() : "?",
                cuenta != null ? cuenta.getNombre() : "?");
        }).toList();
        return AsientoDtos.AsientoDetalle.from(c, periodo, usuario, lineas);
    }

    /**
     * Crea un asiento manual. Verifica balance, periodo, cuentas validas.
     */
    @Transactional
    public AsientoDtos.AsientoDetalle crearManual(AsientoDtos.AsientoManualRequest req) {
        var lineas = new ArrayList<LineaInterna>();
        for (var l : req.lineas()) {
            BigDecimal debe = l.debe() != null ? l.debe() : BigDecimal.ZERO;
            BigDecimal haber = l.haber() != null ? l.haber() : BigDecimal.ZERO;
            lineas.add(new LineaInterna(l.cuentaId(), debe, haber, l.descripcion(),
                l.entidadTipo(), l.entidadId()));
        }
        return toDetalleCompleto(registrar("MANUAL", req.fecha(), req.descripcion(), req.referencia(),
            null, null, null, lineas));
    }

    /**
     * Anula un asiento creando otro de reversa con debe/haber invertidos.
     * Mantiene la trazabilidad enlazando original ↔ reversa.
     */
    @Transactional
    public AsientoDtos.AsientoDetalle anular(Long asientoId, AsientoDtos.AnularRequest req) {
        AsientoCab original = cabRepo.findById(asientoId)
            .orElseThrow(() -> BusinessException.notFound("Asiento no encontrado"));
        if ("ANULADO".equals(original.getEstado())) {
            throw new BusinessException("El asiento ya esta anulado");
        }
        if ("REVERSA".equals(original.getTipo())) {
            throw new BusinessException("No se puede anular un asiento de reversa");
        }

        var detalles = detRepo.findByAsientoIdOrderByOrden(asientoId);
        var lineasReversa = new ArrayList<LineaInterna>();
        for (var d : detalles) {
            // Invertir debe/haber
            lineasReversa.add(new LineaInterna(
                d.getCuentaId(), d.getHaber(), d.getDebe(),
                "Reversa: " + (d.getDescripcion() != null ? d.getDescripcion() : ""),
                d.getEntidadTipo(), d.getEntidadId()));
        }

        AsientoCab reversa = registrar("REVERSA", LocalDate.now(),
            "Reversa de asiento " + original.getNumero() + " - " + req.motivo(),
            original.getReferencia(),
            original.getDocumentoTipo(), original.getDocumentoId(), original.getDocumentoNumero(),
            lineasReversa);
        reversa.setAsientoOriginalId(original.getId());
        cabRepo.save(reversa);

        // Marcar original como ANULADO
        original.setEstado("ANULADO");
        original.setFechaAnulacion(OffsetDateTime.now());
        original.setMotivoAnulacion(req.motivo());
        original.setAsientoReversaId(reversa.getId());
        cabRepo.save(original);

        auditoria.registrar("ANULAR", "ASIENTO", String.valueOf(asientoId),
            "Asiento " + original.getNumero() + " anulado. Reversa: " + reversa.getNumero());

        return toDetalleCompleto(original);
    }

    /**
     * Punto de entrada interno usado por integraciones (ventas, compras, cobros, etc.)
     * y por crearManual. Aplica el asiento, valida balance y actualiza saldos.
     */
    @Transactional
    public AsientoCab registrar(String tipo, LocalDate fecha, String descripcion, String referencia,
                                  String docTipo, Long docId, String docNumero,
                                  List<LineaInterna> lineas) {
        if (lineas == null || lineas.size() < 2) {
            throw new BusinessException("Un asiento debe tener al menos 2 lineas");
        }
        periodoService.validarFechaContabilizable(fecha);

        // Sumar y validar balance
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        for (var l : lineas) {
            BigDecimal d = l.debe != null ? l.debe : BigDecimal.ZERO;
            BigDecimal h = l.haber != null ? l.haber : BigDecimal.ZERO;
            if ((d.signum() > 0 && h.signum() > 0) || (d.signum() == 0 && h.signum() == 0)) {
                throw new BusinessException("Cada linea debe tener solo debe o solo haber, mayor a 0");
            }
            totalDebe = totalDebe.add(d);
            totalHaber = totalHaber.add(h);
        }
        totalDebe = totalDebe.setScale(2, RoundingMode.HALF_UP);
        totalHaber = totalHaber.setScale(2, RoundingMode.HALF_UP);
        if (totalDebe.compareTo(totalHaber) != 0) {
            throw new BusinessException(String.format(
                "El asiento no esta balanceado: debe=%s haber=%s diferencia=%s",
                totalDebe, totalHaber, totalDebe.subtract(totalHaber)));
        }
        if (totalDebe.signum() == 0) {
            throw new BusinessException("El asiento tiene total cero");
        }

        // Validar cuentas
        for (var l : lineas) {
            PlanCuenta c = cuentaRepo.findById(l.cuentaId)
                .orElseThrow(() -> BusinessException.notFound("Cuenta no existe: " + l.cuentaId));
            if (!Boolean.TRUE.equals(c.getActivo())) {
                throw new BusinessException("Cuenta inactiva: " + c.getCodigo());
            }
            if (!Boolean.TRUE.equals(c.getMovimiento())) {
                throw new BusinessException("Cuenta no acepta movimientos: " + c.getCodigo() +
                    " (es agrupadora)");
            }
        }

        // Buscar periodo
        PeriodoContable periodo = periodoRepo.findMensualParaFecha(fecha)
            .orElseThrow(() -> new BusinessException("No hay periodo contable para la fecha " + fecha));

        long count = cabRepo.count();
        AsientoCab cab = AsientoCab.builder()
            .numero(String.format("AC-%08d", count + 1))
            .fecha(fecha).periodoId(periodo.getId()).tipo(tipo)
            .descripcion(descripcion).referencia(referencia)
            .documentoTipo(docTipo).documentoId(docId).documentoNumero(docNumero)
            .totalDebe(totalDebe).totalHaber(totalHaber)
            .estado("CONTABILIZADO")
            .usuarioId(obtenerUsuarioId())
            .build();
        cab = cabRepo.save(cab);

        int orden = 0;
        for (var l : lineas) {
            BigDecimal d = (l.debe != null ? l.debe : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal h = (l.haber != null ? l.haber : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            AsientoDet det = AsientoDet.builder()
                .asientoId(cab.getId()).cuentaId(l.cuentaId)
                .debe(d).haber(h).descripcion(l.descripcion)
                .entidadTipo(l.entidadTipo).entidadId(l.entidadId)
                .orden(orden++)
                .build();
            detRepo.save(det);

            // Actualizar saldo de cuenta con lock pesimista
            actualizarSaldo(l.cuentaId, d, h);
        }

        auditoria.registrar(tipo.equals("MANUAL") ? "CREAR_ASIENTO" : "AUTO_ASIENTO",
            "ASIENTO", String.valueOf(cab.getId()),
            "Asiento " + cab.getNumero() + " - " + tipo + " - " + descripcion + " - $" + totalDebe);
        return cab;
    }

    /**
     * Actualiza el saldo de una cuenta segun su naturaleza.
     * Cuentas DEUDORAS: debe suma, haber resta.
     * Cuentas ACREEDORAS: haber suma, debe resta.
     */
    private void actualizarSaldo(Long cuentaId, BigDecimal debe, BigDecimal haber) {
        PlanCuenta c = cuentaRepo.findForUpdate(cuentaId)
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
        BigDecimal delta;
        if ("DEUDORA".equals(c.getNaturaleza())) {
            delta = debe.subtract(haber);
        } else {
            delta = haber.subtract(debe);
        }
        c.setSaldo(c.getSaldo().add(delta));
        cuentaRepo.save(c);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }

    /**
     * DTO interno para registrar lineas (no expuesto al API).
     */
    public record LineaInterna(Long cuentaId, BigDecimal debe, BigDecimal haber,
                                  String descripcion, String entidadTipo, Long entidadId) {}
}
