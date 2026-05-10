package com.dayo.erp.bancos.movimiento;

import com.dayo.erp.bancos.cuenta.CuentaBancaria;
import com.dayo.erp.bancos.cuenta.CuentaBancariaRepository;
import com.dayo.erp.bancos.movimiento.dto.MovimientoDtos;
import com.dayo.erp.contabilidad.integracion.ContabilizacionService;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final TransferenciaRepository repo;
    private final CuentaBancariaRepository cuentaRepo;
    private final UsuarioRepository usuarioRepo;
    private final MovimientoBancarioService movService;
    private final ContabilizacionService contabilizacionService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<MovimientoDtos.TransferenciaDetalle> recientes() {
        return repo.findTop50ByOrderByFechaDescIdDesc().stream().map(this::toDetalle).toList();
    }

    private MovimientoDtos.TransferenciaDetalle toDetalle(TransferenciaBancaria t) {
        String orig = cuentaRepo.findById(t.getCuentaOrigenId()).map(CuentaBancaria::getAlias).orElse("?");
        String dest = cuentaRepo.findById(t.getCuentaDestinoId()).map(CuentaBancaria::getAlias).orElse("?");
        String usuario = usuarioRepo.findById(t.getUsuarioId()).map(u -> u.getUsername()).orElse("?");
        return MovimientoDtos.TransferenciaDetalle.from(t, orig, dest, usuario);
    }

    /**
     * Crea una transferencia entre dos cuentas: genera dos movimientos (envio + recepcion)
     * dentro de la misma transaccion. Si una falla, se reversa todo.
     */
    @Transactional
    public MovimientoDtos.TransferenciaDetalle crear(MovimientoDtos.TransferenciaCrearRequest req) {
        if (req.cuentaOrigenId().equals(req.cuentaDestinoId())) {
            throw new BusinessException("La cuenta origen y destino no pueden ser la misma");
        }

        Long usuarioId = obtenerUsuarioId();
        long count = repo.count();
        TransferenciaBancaria t = TransferenciaBancaria.builder()
            .codigo(String.format("TRF-%06d", count + 1))
            .cuentaOrigenId(req.cuentaOrigenId()).cuentaDestinoId(req.cuentaDestinoId())
            .fecha(req.fecha()).monto(req.monto())
            .referencia(req.referencia()).descripcion(req.descripcion())
            .usuarioId(usuarioId)
            .build();
        t = repo.save(t);

        // Movimiento de envio (sale de origen)
        var mEnvio = movService.aplicar(
            req.cuentaOrigenId(), req.fecha(), "TRANSF_ENVIADA", req.monto(),
            "Transferencia enviada: " + req.descripcion(), req.referencia(),
            "TRANSFERENCIA", t.getId(), t.getCodigo(),
            null, null, null, t.getId(),
            null, usuarioId);

        // Movimiento de recepcion (entra a destino)
        var mRecep = movService.aplicar(
            req.cuentaDestinoId(), req.fecha(), "TRANSF_RECIBIDA", req.monto(),
            "Transferencia recibida: " + req.descripcion(), req.referencia(),
            "TRANSFERENCIA", t.getId(), t.getCodigo(),
            null, null, null, t.getId(),
            null, usuarioId);

        t.setMovimientoEnvioId(mEnvio.getId());
        t.setMovimientoRecepcionId(mRecep.getId());
        t = repo.save(t);

        auditoria.registrar("CREAR", "TRANSFERENCIA", String.valueOf(t.getId()),
            "Transferencia " + t.getCodigo() + " $" + req.monto() +
            " de cuenta " + req.cuentaOrigenId() + " a " + req.cuentaDestinoId());

        // Asiento contable automatico (Fase 10)
        contabilizacionService.contabilizarTransferencia(
            t.getId(), t.getCodigo(), t.getFecha(), t.getMonto(), t.getDescripcion());

        return toDetalle(t);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
