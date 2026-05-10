package com.dayo.erp.configuracion.establecimiento;

import com.dayo.erp.configuracion.empresa.EmpresaService;
import com.dayo.erp.configuracion.establecimiento.dto.EstablecimientoDtos;
import com.dayo.erp.configuracion.puntoemision.PuntoEmision;
import com.dayo.erp.configuracion.puntoemision.PuntoEmisionRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EstablecimientoService {

    private final EstablecimientoRepository repo;
    private final PuntoEmisionRepository puntoRepo;
    private final EmpresaService empresaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<EstablecimientoDtos.Detalle> listar() {
        Long empresaId = empresaService.getEmpresaActual().getId();
        return repo.findByEmpresaId(empresaId).stream()
            .map(e -> EstablecimientoDtos.Detalle.from(e, puntoRepo.findByEstablecimientoId(e.getId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public EstablecimientoDtos.Detalle obtener(Long id) {
        Establecimiento e = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Establecimiento no encontrado"));
        return EstablecimientoDtos.Detalle.from(e, puntoRepo.findByEstablecimientoId(e.getId()));
    }

    @Transactional
    public EstablecimientoDtos.Detalle crear(EstablecimientoDtos.CrearEstablecimientoRequest req) {
        Long empresaId = empresaService.getEmpresaActual().getId();
        if (repo.existsByEmpresaIdAndCodigo(empresaId, req.codigo())) {
            throw BusinessException.conflict("Ya existe un establecimiento con codigo " + req.codigo());
        }
        Establecimiento e = Establecimiento.builder()
            .empresaId(empresaId).sucursalId(req.sucursalId())
            .codigo(req.codigo()).nombre(req.nombre()).direccion(req.direccion())
            .activo(true).build();
        e = repo.save(e);
        auditoria.registrar("CREAR", "ESTABLECIMIENTO", String.valueOf(e.getId()),
            "Establecimiento creado: " + e.getCodigo());
        return EstablecimientoDtos.Detalle.from(e, List.of());
    }

    @Transactional
    public EstablecimientoDtos.Detalle editar(Long id, EstablecimientoDtos.EditarEstablecimientoRequest req) {
        Establecimiento e = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Establecimiento no encontrado"));
        e.setNombre(req.nombre());
        e.setDireccion(req.direccion());
        if (req.sucursalId() != null) e.setSucursalId(req.sucursalId());
        if (req.activo() != null) e.setActivo(req.activo());
        e = repo.save(e);
        auditoria.registrar("ACTUALIZAR", "ESTABLECIMIENTO", String.valueOf(e.getId()),
            "Establecimiento actualizado: " + e.getCodigo());
        return EstablecimientoDtos.Detalle.from(e, puntoRepo.findByEstablecimientoId(e.getId()));
    }

    @Transactional
    public void eliminar(Long id) {
        Establecimiento e = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Establecimiento no encontrado"));
        if (!puntoRepo.findByEstablecimientoId(id).isEmpty()) {
            throw new BusinessException("Elimine primero los puntos de emision");
        }
        repo.delete(e);
        auditoria.registrar("ELIMINAR", "ESTABLECIMIENTO", String.valueOf(id),
            "Establecimiento eliminado: " + e.getCodigo());
    }

    @Transactional
    public EstablecimientoDtos.PuntoEmisionDto agregarPuntoEmision(Long establecimientoId,
                                                                    EstablecimientoDtos.CrearPuntoEmisionRequest req) {
        if (!repo.existsById(establecimientoId)) {
            throw BusinessException.notFound("Establecimiento no encontrado");
        }
        if (puntoRepo.existsByEstablecimientoIdAndCodigo(establecimientoId, req.codigo())) {
            throw BusinessException.conflict("Ya existe un punto de emision con codigo " + req.codigo());
        }
        PuntoEmision p = PuntoEmision.builder()
            .establecimientoId(establecimientoId).codigo(req.codigo())
            .descripcion(req.descripcion()).activo(true).build();
        p = puntoRepo.save(p);
        auditoria.registrar("CREAR", "PUNTO_EMISION", String.valueOf(p.getId()),
            "Punto de emision creado: " + p.getCodigo());
        return EstablecimientoDtos.PuntoEmisionDto.from(p);
    }

    @Transactional
    public EstablecimientoDtos.PuntoEmisionDto editarPuntoEmision(Long puntoId,
                                                                   EstablecimientoDtos.EditarPuntoEmisionRequest req) {
        PuntoEmision p = puntoRepo.findById(puntoId)
            .orElseThrow(() -> BusinessException.notFound("Punto de emision no encontrado"));
        p.setDescripcion(req.descripcion());
        if (req.activo() != null) p.setActivo(req.activo());
        p = puntoRepo.save(p);
        auditoria.registrar("ACTUALIZAR", "PUNTO_EMISION", String.valueOf(p.getId()),
            "Punto de emision actualizado: " + p.getCodigo());
        return EstablecimientoDtos.PuntoEmisionDto.from(p);
    }

    @Transactional
    public void eliminarPuntoEmision(Long puntoId) {
        PuntoEmision p = puntoRepo.findById(puntoId)
            .orElseThrow(() -> BusinessException.notFound("Punto de emision no encontrado"));
        puntoRepo.delete(p);
        auditoria.registrar("ELIMINAR", "PUNTO_EMISION", String.valueOf(puntoId),
            "Punto de emision eliminado: " + p.getCodigo());
    }
}
