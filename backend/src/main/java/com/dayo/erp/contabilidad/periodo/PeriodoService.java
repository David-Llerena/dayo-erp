package com.dayo.erp.contabilidad.periodo;

import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeriodoService {

    private final PeriodoRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<PeriodoContable> listar() {
        return repo.findAllByOrderByAnioDescMesDescNullsFirst();
    }

    @Transactional(readOnly = true)
    public Optional<PeriodoContable> periodoMensualParaFecha(LocalDate fecha) {
        return repo.findMensualParaFecha(fecha);
    }

    /**
     * Valida que no haya un periodo CERRADO que cubra esta fecha.
     * Se llama desde AsientoService antes de crear cualquier asiento.
     */
    @Transactional(readOnly = true)
    public void validarFechaContabilizable(LocalDate fecha) {
        var p = repo.findMensualParaFecha(fecha);
        if (p.isPresent() && "CERRADO".equals(p.get().getEstado())) {
            throw new BusinessException("El periodo " + p.get().getNombre() + " esta cerrado");
        }
    }

    @Transactional
    public PeriodoContable cerrar(Long periodoId) {
        PeriodoContable p = repo.findById(periodoId)
            .orElseThrow(() -> BusinessException.notFound("Periodo no encontrado"));
        if ("CERRADO".equals(p.getEstado())) {
            throw new BusinessException("El periodo ya esta cerrado");
        }
        p.setEstado("CERRADO");
        p.setFechaCierre(OffsetDateTime.now());
        p.setUsuarioCierre(obtenerUsuarioId());
        p = repo.save(p);
        auditoria.registrar("CERRAR", "PERIODO", String.valueOf(periodoId),
            "Periodo " + p.getNombre() + " cerrado");
        return p;
    }

    @Transactional
    public PeriodoContable reabrir(Long periodoId) {
        PeriodoContable p = repo.findById(periodoId)
            .orElseThrow(() -> BusinessException.notFound("Periodo no encontrado"));
        if (!"CERRADO".equals(p.getEstado())) {
            throw new BusinessException("El periodo no esta cerrado");
        }
        p.setEstado("ABIERTO");
        p.setFechaCierre(null);
        p.setUsuarioCierre(null);
        p = repo.save(p);
        auditoria.registrar("REABRIR", "PERIODO", String.valueOf(periodoId),
            "Periodo " + p.getNombre() + " reabierto");
        return p;
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
