package com.dayo.erp.configuracion.caja;

import com.dayo.erp.configuracion.caja.dto.CajaDtos;
import com.dayo.erp.configuracion.sucursal.SucursalRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CajaService {

    private final CajaRepository repo;
    private final SucursalRepository sucursalRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CajaDtos.Detalle> listar(Long sucursalId) {
        if (sucursalId != null) {
            return repo.findBySucursalId(sucursalId).stream().map(CajaDtos.Detalle::from).toList();
        }
        return repo.findAll().stream().map(CajaDtos.Detalle::from).toList();
    }

    @Transactional
    public CajaDtos.Detalle crear(CajaDtos.CrearRequest req) {
        if (!sucursalRepo.existsById(req.sucursalId())) {
            throw BusinessException.notFound("Sucursal no existe");
        }
        if (repo.existsBySucursalIdAndCodigo(req.sucursalId(), req.codigo())) {
            throw BusinessException.conflict("Ya existe una caja con ese codigo en la sucursal");
        }
        Caja c = Caja.builder()
            .sucursalId(req.sucursalId()).codigo(req.codigo()).nombre(req.nombre())
            .descripcion(req.descripcion()).activo(true).build();
        c = repo.save(c);
        auditoria.registrar("CREAR", "CAJA", String.valueOf(c.getId()), "Caja creada: " + c.getCodigo());
        return CajaDtos.Detalle.from(c);
    }

    @Transactional
    public CajaDtos.Detalle editar(Long id, CajaDtos.EditarRequest req) {
        Caja c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Caja no encontrada"));
        c.setNombre(req.nombre());
        c.setDescripcion(req.descripcion());
        if (req.activo() != null) c.setActivo(req.activo());
        c = repo.save(c);
        auditoria.registrar("ACTUALIZAR", "CAJA", String.valueOf(c.getId()), "Caja actualizada: " + c.getCodigo());
        return CajaDtos.Detalle.from(c);
    }

    @Transactional
    public void eliminar(Long id) {
        Caja c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Caja no encontrada"));
        repo.delete(c);
        auditoria.registrar("ELIMINAR", "CAJA", String.valueOf(id), "Caja eliminada: " + c.getCodigo());
    }
}
