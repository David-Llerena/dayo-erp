package com.dayo.erp.bancos.movimiento;

import com.dayo.erp.bancos.cuenta.CuentaBancaria;
import com.dayo.erp.bancos.cuenta.CuentaBancariaRepository;
import com.dayo.erp.bancos.movimiento.dto.MovimientoDtos;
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
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class MovimientoBancarioService {

    private final MovimientoBancarioRepository repo;
    private final CuentaBancariaRepository cuentaRepo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    /**
     * Tipos de movimiento que SUMAN al saldo (entradas).
     */
    public static final Set<String> TIPOS_ENTRADA = Set.of(
        "DEPOSITO", "TRANSF_RECIBIDA", "COBRO_CLIENTE",
        "INTERES", "AJUSTE_POS", "CHEQUE_DEPOSITADO"
    );

    /**
     * Tipos de movimiento que RESTAN del saldo (salidas).
     */
    public static final Set<String> TIPOS_SALIDA = Set.of(
        "RETIRO", "TRANSF_ENVIADA", "PAGO_PROVEEDOR",
        "COMISION", "CHEQUE_EMITIDO", "AJUSTE_NEG"
    );

    public boolean esEntrada(String tipo) { return TIPOS_ENTRADA.contains(tipo); }
    public boolean esSalida(String tipo) { return TIPOS_SALIDA.contains(tipo); }

    @Transactional(readOnly = true)
    public Page<MovimientoDtos.MovimientoDetalle> buscar(Long cuentaId, String tipo,
                                                            LocalDate desde, LocalDate hasta,
                                                            boolean soloNoConciliados,
                                                            int page, int size) {
        if (cuentaId == null) throw new BusinessException("Debe especificar cuenta");
        return repo.buscar(cuentaId, tipo, desde, hasta, soloNoConciliados,
                            PageRequest.of(page, Math.min(size, 200)))
            .map(this::toDetalle);
    }

    private MovimientoDtos.MovimientoDetalle toDetalle(MovimientoBancario m) {
        String alias = cuentaRepo.findById(m.getCuentaBancariaId())
            .map(CuentaBancaria::getAlias).orElse("?");
        String usuario = usuarioRepo.findById(m.getUsuarioId())
            .map(u -> u.getUsername()).orElse("?");
        return MovimientoDtos.MovimientoDetalle.from(m, alias, usuario);
    }

    /**
     * API publica para creacion manual de movimientos (depositos, retiros, ajustes, comisiones).
     */
    @Transactional
    public MovimientoDtos.MovimientoDetalle crearManual(MovimientoDtos.MovimientoCrearRequest req) {
        if (!esEntrada(req.tipo()) && !esSalida(req.tipo())) {
            throw new BusinessException("Tipo de movimiento invalido: " + req.tipo());
        }
        // Las transferencias se hacen por el flujo de transferencia, no manualmente
        if (req.tipo().startsWith("TRANSF_")) {
            throw new BusinessException("Para transferencias usa el flujo de transferencia entre cuentas");
        }
        if ("COBRO_CLIENTE".equals(req.tipo()) || "PAGO_PROVEEDOR".equals(req.tipo())) {
            throw new BusinessException("Estos tipos solo se generan automaticamente desde CxC/CxP");
        }
        MovimientoBancario m = aplicar(
            req.cuentaBancariaId(), req.fecha(), req.tipo(), req.monto(),
            req.descripcion(), req.referencia(),
            null, null, null,
            null, null, null, null,
            req.observacion(), obtenerUsuarioId());
        auditoria.registrar("CREAR_MOV", "MOVIMIENTO_BANCARIO", String.valueOf(m.getId()),
            "Mov " + m.getTipo() + " $" + m.getMonto() + " en cuenta " + m.getCuentaBancariaId());
        return toDetalle(m);
    }

    /**
     * API interna llamada por otros servicios. Aplica un movimiento bancario y actualiza saldos
     * de forma atomica con lock pesimista sobre la cuenta.
     */
    @Transactional
    public MovimientoBancario aplicar(Long cuentaId, LocalDate fecha, String tipo, BigDecimal monto,
                                        String descripcion, String referencia,
                                        String docTipo, Long docId, String docNumero,
                                        Long cobroId, Long pagoId, Long transaccionPagoId, Long transferenciaId,
                                        String observacion, Long usuarioId) {
        if (monto == null || monto.signum() <= 0) throw new BusinessException("Monto debe ser positivo");
        if (!esEntrada(tipo) && !esSalida(tipo)) {
            throw new BusinessException("Tipo de movimiento invalido: " + tipo);
        }

        CuentaBancaria c = cuentaRepo.findForUpdate(cuentaId)
            .orElseThrow(() -> BusinessException.notFound("Cuenta bancaria no encontrada"));
        if (!Boolean.TRUE.equals(c.getActivo())) {
            throw new BusinessException("La cuenta no esta activa");
        }

        BigDecimal nuevoSaldo = esEntrada(tipo) ? c.getSaldoActual().add(monto)
                                                  : c.getSaldoActual().subtract(monto);
        c.setSaldoActual(nuevoSaldo);
        cuentaRepo.save(c);

        long count = repo.count();
        MovimientoBancario m = MovimientoBancario.builder()
            .codigo(String.format("MB-%08d", count + 1))
            .cuentaBancariaId(cuentaId).fecha(fecha).tipo(tipo).monto(monto)
            .saldoDespues(nuevoSaldo)
            .descripcion(descripcion).referencia(referencia)
            .documentoTipo(docTipo).documentoId(docId).documentoNumero(docNumero)
            .cobroId(cobroId).pagoId(pagoId).transaccionPagoId(transaccionPagoId)
            .transferenciaId(transferenciaId)
            .observacion(observacion).usuarioId(usuarioId)
            .conciliado(false)
            .build();
        return repo.save(m);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
