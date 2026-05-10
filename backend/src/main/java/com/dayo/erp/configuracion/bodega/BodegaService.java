package com.dayo.erp.configuracion.bodega;

import com.dayo.erp.configuracion.bodega.dto.BodegaDtos;
import com.dayo.erp.configuracion.sucursal.SucursalRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BodegaService {

    private final BodegaRepository repo;
    private final SucursalRepository sucursalRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<BodegaDtos.Detalle> listar(Long sucursalId) {
        if (sucursalId != null) {
            return repo.findBySucursalId(sucursalId).stream().map(BodegaDtos.Detalle::from).toList();
        }
        return repo.findAll().stream().map(BodegaDtos.Detalle::from).toList();
    }

    @Transactional
    public BodegaDtos.Detalle crear(BodegaDtos.CrearRequest req) {
        if (!sucursalRepo.existsById(req.sucursalId())) {
            throw BusinessException.notFound("Sucursal no existe");
        }
        if (repo.existsBySucursalIdAndCodigo(req.sucursalId(), req.codigo())) {
            throw BusinessException.conflict("Ya existe una bodega con ese codigo en la sucursal");
        }

        if (Boolean.TRUE.equals(req.esPrincipal())) {
            repo.findBySucursalIdAndEsPrincipalTrue(req.sucursalId()).forEach(b -> {
                b.setEsPrincipal(false); repo.save(b);
            });
        }

        Bodega b = Bodega.builder()
            .sucursalId(req.sucursalId()).codigo(req.codigo()).nombre(req.nombre())
            .direccion(req.direccion()).esPrincipal(Boolean.TRUE.equals(req.esPrincipal()))
            .activo(true).build();
        b = repo.save(b);
        auditoria.registrar("CREAR", "BODEGA", String.valueOf(b.getId()), "Bodega creada: " + b.getCodigo());
        return BodegaDtos.Detalle.from(b);
    }

    @Transactional
    public BodegaDtos.Detalle editar(Long id, BodegaDtos.EditarRequest req) {
        Bodega b = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Bodega no encontrada"));

        if (Boolean.TRUE.equals(req.esPrincipal()) && !Boolean.TRUE.equals(b.getEsPrincipal())) {
            repo.findBySucursalIdAndEsPrincipalTrue(b.getSucursalId()).forEach(other -> {
                other.setEsPrincipal(false); repo.save(other);
            });
        }

        b.setNombre(req.nombre());
        b.setDireccion(req.direccion());
        if (req.esPrincipal() != null) b.setEsPrincipal(req.esPrincipal());
        if (req.activo() != null) b.setActivo(req.activo());
        b = repo.save(b);
        auditoria.registrar("ACTUALIZAR", "BODEGA", String.valueOf(b.getId()), "Bodega actualizada: " + b.getCodigo());
        return BodegaDtos.Detalle.from(b);
    }

    @Transactional
    public void eliminar(Long id) {
        Bodega b = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Bodega no encontrada"));
        repo.delete(b);
        auditoria.registrar("ELIMINAR", "BODEGA", String.valueOf(id), "Bodega eliminada: " + b.getCodigo());
    }
}
