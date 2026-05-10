package com.dayo.erp.configuracion.sucursal;

import com.dayo.erp.configuracion.empresa.EmpresaService;
import com.dayo.erp.configuracion.sucursal.dto.SucursalDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SucursalService {

    private final SucursalRepository repo;
    private final EmpresaService empresaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<SucursalDtos.Detalle> listar() {
        Long empresaId = empresaService.getEmpresaActual().getId();
        return repo.findByEmpresaId(empresaId).stream().map(SucursalDtos.Detalle::from).toList();
    }

    @Transactional(readOnly = true)
    public SucursalDtos.Detalle obtener(Long id) {
        return SucursalDtos.Detalle.from(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Sucursal no encontrada")));
    }

    @Transactional
    public SucursalDtos.Detalle crear(SucursalDtos.CrearRequest req) {
        Long empresaId = empresaService.getEmpresaActual().getId();
        if (repo.existsByEmpresaIdAndCodigo(empresaId, req.codigo())) {
            throw BusinessException.conflict("Ya existe una sucursal con ese codigo");
        }

        if (Boolean.TRUE.equals(req.esMatriz())) {
            // Solo puede haber una matriz; quitar la marca a las demas
            repo.findByEmpresaIdAndEsMatrizTrue(empresaId).forEach(s -> {
                s.setEsMatriz(false); repo.save(s);
            });
        }

        Sucursal s = Sucursal.builder()
            .empresaId(empresaId).codigo(req.codigo()).nombre(req.nombre())
            .direccion(req.direccion()).telefono(req.telefono())
            .esMatriz(Boolean.TRUE.equals(req.esMatriz())).activo(true)
            .build();
        s = repo.save(s);
        auditoria.registrar("CREAR", "SUCURSAL", String.valueOf(s.getId()), "Sucursal creada: " + s.getCodigo());
        return SucursalDtos.Detalle.from(s);
    }

    @Transactional
    public SucursalDtos.Detalle editar(Long id, SucursalDtos.EditarRequest req) {
        Sucursal s = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Sucursal no encontrada"));
        Long empresaId = s.getEmpresaId();

        if (Boolean.TRUE.equals(req.esMatriz()) && !Boolean.TRUE.equals(s.getEsMatriz())) {
            repo.findByEmpresaIdAndEsMatrizTrue(empresaId).forEach(other -> {
                other.setEsMatriz(false); repo.save(other);
            });
        }

        s.setNombre(req.nombre());
        s.setDireccion(req.direccion());
        s.setTelefono(req.telefono());
        if (req.esMatriz() != null) s.setEsMatriz(req.esMatriz());
        if (req.activo() != null) s.setActivo(req.activo());
        s = repo.save(s);
        auditoria.registrar("ACTUALIZAR", "SUCURSAL", String.valueOf(s.getId()), "Sucursal actualizada: " + s.getCodigo());
        return SucursalDtos.Detalle.from(s);
    }

    @Transactional
    public void eliminar(Long id) {
        Sucursal s = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Sucursal no encontrada"));
        if (Boolean.TRUE.equals(s.getEsMatriz())) {
            throw new BusinessException("No se puede eliminar la sucursal matriz");
        }
        repo.delete(s);
        auditoria.registrar("ELIMINAR", "SUCURSAL", String.valueOf(id), "Sucursal eliminada: " + s.getCodigo());
    }
}
