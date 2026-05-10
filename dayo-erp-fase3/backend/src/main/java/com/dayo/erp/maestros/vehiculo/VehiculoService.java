package com.dayo.erp.maestros.vehiculo;

import com.dayo.erp.maestros.vehiculo.dto.VehiculoDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final MarcaVehiculoRepository marcaRepo;
    private final ModeloVehiculoRepository modeloRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<VehiculoDtos.MarcaDto> listarMarcas() {
        return marcaRepo.findAll().stream()
            .map(m -> VehiculoDtos.MarcaDto.from(m, modeloRepo.findByMarcaIdOrderByNombre(m.getId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<VehiculoDtos.ModeloDto> listarModelos(Long marcaId) {
        return modeloRepo.findByMarcaIdOrderByNombre(marcaId).stream()
            .map(VehiculoDtos.ModeloDto::from).toList();
    }

    @Transactional
    public VehiculoDtos.MarcaDto crearMarca(VehiculoDtos.CrearMarcaRequest req) {
        if (marcaRepo.existsByNombre(req.nombre())) throw BusinessException.conflict("Marca ya existe");
        MarcaVehiculo m = MarcaVehiculo.builder()
            .nombre(req.nombre()).paisOrigen(req.paisOrigen())
            .activo(req.activo() == null ? true : req.activo())
            .build();
        m = marcaRepo.save(m);
        auditoria.registrar("CREAR", "MARCA_VEHICULO", String.valueOf(m.getId()), "Marca vehiculo: " + m.getNombre());
        return VehiculoDtos.MarcaDto.from(m, List.of());
    }

    @Transactional
    public VehiculoDtos.MarcaDto editarMarca(Long id, VehiculoDtos.CrearMarcaRequest req) {
        MarcaVehiculo m = marcaRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Marca no encontrada"));
        m.setNombre(req.nombre());
        m.setPaisOrigen(req.paisOrigen());
        if (req.activo() != null) m.setActivo(req.activo());
        m = marcaRepo.save(m);
        return VehiculoDtos.MarcaDto.from(m, modeloRepo.findByMarcaIdOrderByNombre(id));
    }

    @Transactional
    public void eliminarMarca(Long id) {
        if (!modeloRepo.findByMarcaIdOrderByNombre(id).isEmpty()) {
            throw new BusinessException("Elimine primero los modelos");
        }
        marcaRepo.deleteById(id);
        auditoria.registrar("ELIMINAR", "MARCA_VEHICULO", String.valueOf(id), "Marca eliminada");
    }

    @Transactional
    public VehiculoDtos.ModeloDto crearModelo(VehiculoDtos.CrearModeloRequest req) {
        if (!marcaRepo.existsById(req.marcaId())) throw BusinessException.notFound("Marca no existe");
        if (modeloRepo.existsByMarcaIdAndNombre(req.marcaId(), req.nombre())) {
            throw BusinessException.conflict("Modelo ya existe en esta marca");
        }
        ModeloVehiculo mod = ModeloVehiculo.builder()
            .marcaId(req.marcaId()).nombre(req.nombre())
            .activo(req.activo() == null ? true : req.activo())
            .build();
        mod = modeloRepo.save(mod);
        auditoria.registrar("CREAR", "MODELO_VEHICULO", String.valueOf(mod.getId()), "Modelo: " + mod.getNombre());
        return VehiculoDtos.ModeloDto.from(mod);
    }

    @Transactional
    public VehiculoDtos.ModeloDto editarModelo(Long id, VehiculoDtos.EditarModeloRequest req) {
        ModeloVehiculo m = modeloRepo.findById(id).orElseThrow(() -> BusinessException.notFound("Modelo no encontrado"));
        m.setNombre(req.nombre());
        if (req.activo() != null) m.setActivo(req.activo());
        m = modeloRepo.save(m);
        return VehiculoDtos.ModeloDto.from(m);
    }

    @Transactional
    public void eliminarModelo(Long id) {
        try { modeloRepo.deleteById(id); }
        catch (Exception e) { throw new BusinessException("No se puede eliminar: tiene productos asociados"); }
        auditoria.registrar("ELIMINAR", "MODELO_VEHICULO", String.valueOf(id), "Modelo eliminado");
    }
}
