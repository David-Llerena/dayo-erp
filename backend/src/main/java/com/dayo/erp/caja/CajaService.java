package com.dayo.erp.caja;

import com.dayo.erp.caja.dto.CajaDtos;
import com.dayo.erp.configuracion.caja.Caja;
import com.dayo.erp.configuracion.caja.CajaRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CajaService {

    private final AperturaCajaRepository aperturaRepo;
    private final MovimientoCajaRepository movRepo;
    private final CajaRepository cajaRepo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public CajaDtos.AperturaDetalle miAperturaActiva() {
        Long uid = obtenerUsuarioId();
        var apertura = aperturaRepo.findByUsuarioIdAndEstado(uid, "ABIERTA").orElse(null);
        if (apertura == null) return null;
        return enriquecer(apertura);
    }

    @Transactional(readOnly = true)
    public CajaDtos.AperturaDetalle obtener(Long id) {
        return enriquecer(aperturaRepo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Apertura no encontrada")));
    }

    @Transactional(readOnly = true)
    public Page<CajaDtos.AperturaDetalle> buscar(Long cajaId, String estado, int page, int size) {
        return aperturaRepo.buscar(cajaId, estado, PageRequest.of(page, Math.min(size, 50)))
            .map(this::enriquecer);
    }

    @Transactional(readOnly = true)
    public List<CajaDtos.MovimientoDetalle> listarMovimientos(Long aperturaId) {
        if (!aperturaRepo.existsById(aperturaId)) throw BusinessException.notFound("Apertura no encontrada");
        return movRepo.findByAperturaCajaIdOrderByFecha(aperturaId).stream()
            .map(CajaDtos.MovimientoDetalle::from).toList();
    }

    private CajaDtos.AperturaDetalle enriquecer(AperturaCaja a) {
        String cajaNombre = cajaRepo.findById(a.getCajaId()).map(Caja::getNombre).orElse("?");
        String usuario = usuarioRepo.findById(a.getUsuarioId()).map(u -> u.getUsername()).orElse("?");

        BigDecimal saldoEfectivo = movRepo.saldoEfectivo(a.getId());
        BigDecimal efectivoEnCaja = a.getMontoInicial().add(saldoEfectivo);

        BigDecimal totalVentas = movimientosPorTipo(a.getId(), "VENTA");
        BigDecimal totalCobros = movimientosPorTipo(a.getId(), "COBRO");
        BigDecimal otrosIng    = movimientosPorTipo(a.getId(), "INGRESO");
        BigDecimal egresos     = movimientosPorTipo(a.getId(), "EGRESO");

        return CajaDtos.AperturaDetalle.from(a, cajaNombre, usuario,
            efectivoEnCaja, totalVentas, totalCobros, otrosIng, egresos);
    }

    private BigDecimal movimientosPorTipo(Long aperturaId, String tipo) {
        return movRepo.findByAperturaCajaIdOrderByFecha(aperturaId).stream()
            .filter(m -> tipo.equals(m.getTipo()))
            .map(MovimientoCaja::getMonto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public CajaDtos.AperturaDetalle abrir(CajaDtos.AbrirRequest req) {
        Long uid = obtenerUsuarioId();
        if (aperturaRepo.findByUsuarioIdAndEstado(uid, "ABIERTA").isPresent()) {
            throw BusinessException.conflict("Ya tienes una caja abierta. Cierrala primero.");
        }
        if (!cajaRepo.existsById(req.cajaId())) throw BusinessException.notFound("Caja no existe");

        AperturaCaja a = AperturaCaja.builder()
            .cajaId(req.cajaId()).usuarioId(uid)
            .montoInicial(req.montoInicial())
            .observacionApertura(req.observacion())
            .estado("ABIERTA")
            .build();
        a = aperturaRepo.save(a);

        auditoria.registrar("ABRIR_CAJA", "CAJA", String.valueOf(a.getId()),
            "Caja abierta con monto inicial $" + req.montoInicial());
        return enriquecer(a);
    }

    @Transactional
    public CajaDtos.AperturaDetalle cerrar(Long aperturaId, CajaDtos.CerrarRequest req) {
        AperturaCaja a = aperturaRepo.findById(aperturaId)
            .orElseThrow(() -> BusinessException.notFound("Apertura no encontrada"));
        if (!"ABIERTA".equals(a.getEstado())) {
            throw new BusinessException("La caja ya esta cerrada");
        }
        Long uid = obtenerUsuarioId();
        if (!a.getUsuarioId().equals(uid)) {
            throw BusinessException.forbidden("Solo el cajero que abrio puede cerrar la caja");
        }

        BigDecimal saldoEfectivo = movRepo.saldoEfectivo(aperturaId);
        BigDecimal esperado = a.getMontoInicial().add(saldoEfectivo);
        BigDecimal diferencia = req.montoFisico().subtract(esperado);

        a.setMontoEsperado(esperado);
        a.setMontoFisico(req.montoFisico());
        a.setDiferencia(diferencia);
        a.setObservacionCierre(req.observacion());
        a.setEstado("CERRADA");
        a.setFechaCierre(OffsetDateTime.now());
        aperturaRepo.save(a);

        auditoria.registrar("CERRAR_CAJA", "CAJA", String.valueOf(aperturaId),
            String.format("Cierre de caja. Esperado $%s, fisico $%s, diferencia $%s",
                esperado, req.montoFisico(), diferencia));
        return enriquecer(a);
    }

    @Transactional
    public CajaDtos.MovimientoDetalle movimientoManual(Long aperturaId,
                                                         CajaDtos.MovimientoManualRequest req) {
        AperturaCaja a = aperturaRepo.findById(aperturaId)
            .orElseThrow(() -> BusinessException.notFound("Apertura no encontrada"));
        if (!"ABIERTA".equals(a.getEstado())) throw new BusinessException("Caja cerrada");
        Long uid = obtenerUsuarioId();
        if (!a.getUsuarioId().equals(uid)) {
            throw BusinessException.forbidden("Solo el cajero asignado puede mover esta caja");
        }
        if (!"INGRESO".equals(req.tipo()) && !"EGRESO".equals(req.tipo())) {
            throw new BusinessException("Tipo invalido. Solo INGRESO o EGRESO en movimiento manual");
        }

        MovimientoCaja m = MovimientoCaja.builder()
            .aperturaCajaId(aperturaId).tipo(req.tipo()).monto(req.monto())
            .formaPago(req.formaPago() == null ? "EFECTIVO" : req.formaPago())
            .descripcion(req.descripcion())
            .build();
        m = movRepo.save(m);

        auditoria.registrar(req.tipo(), "CAJA", String.valueOf(aperturaId),
            "Movimiento manual: $" + req.monto() + " - " + req.descripcion());
        return CajaDtos.MovimientoDetalle.from(m);
    }

    /**
     * Registra un movimiento "interno" desde otros servicios (ventas, cobros).
     * No aplica restricciones de caja del usuario (el contexto ya lo verifica).
     */
    public MovimientoCaja registrarMovimientoVentaOCobro(Long aperturaId, String tipo, BigDecimal monto,
                                                           String formaPago, String descripcion,
                                                           String docTipo, Long docId, String docNumero) {
        MovimientoCaja m = MovimientoCaja.builder()
            .aperturaCajaId(aperturaId).tipo(tipo).monto(monto).formaPago(formaPago)
            .descripcion(descripcion)
            .documentoTipo(docTipo).documentoId(docId).documentoNumero(docNumero)
            .build();
        return movRepo.save(m);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado")).getId();
    }
}
