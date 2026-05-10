package com.dayo.erp.maestros.vendedor;

import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.persona.PersonaService;
import com.dayo.erp.maestros.vendedor.dto.VendedorDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VendedorService {

    private final VendedorRepository repo;
    private final PersonaRepository personaRepo;
    private final PersonaService personaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<VendedorDtos.Detalle> listar() {
        return repo.findAll().stream().map(v -> {
            Persona p = personaRepo.findById(v.getPersonaId())
                .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));
            return VendedorDtos.Detalle.from(v, p);
        }).toList();
    }

    @Transactional
    public VendedorDtos.Detalle crear(VendedorDtos.CrearRequest req) {
        if (repo.existsByCodigo(req.codigo())) throw BusinessException.conflict("Codigo de vendedor en uso");
        Persona persona = personaService.crearOReusar(req.persona());
        if (repo.findByPersonaId(persona.getId()).isPresent()) {
            throw BusinessException.conflict("Esa persona ya es vendedor");
        }
        Vendedor v = Vendedor.builder()
            .personaId(persona.getId()).codigo(req.codigo()).sucursalId(req.sucursalId())
            .porcentajeComision(req.porcentajeComision() == null ? BigDecimal.ZERO : req.porcentajeComision())
            .metaMensual(req.metaMensual() == null ? BigDecimal.ZERO : req.metaMensual())
            .activo(true).build();
        v = repo.save(v);
        auditoria.registrar("CREAR", "VENDEDOR", String.valueOf(v.getId()),
            "Vendedor creado: " + v.getCodigo() + " - " + persona.getRazonSocial());
        return VendedorDtos.Detalle.from(v, persona);
    }

    @Transactional
    public VendedorDtos.Detalle editar(Long id, VendedorDtos.EditarRequest req) {
        Vendedor v = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Vendedor no encontrado"));
        Persona persona = personaRepo.findById(v.getPersonaId())
            .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));

        if (req.persona() != null) persona = personaService.editar(persona.getId(), req.persona());
        if (req.sucursalId() != null) v.setSucursalId(req.sucursalId());
        if (req.porcentajeComision() != null) v.setPorcentajeComision(req.porcentajeComision());
        if (req.metaMensual() != null) v.setMetaMensual(req.metaMensual());
        if (req.activo() != null) v.setActivo(req.activo());

        v = repo.save(v);
        auditoria.registrar("ACTUALIZAR", "VENDEDOR", String.valueOf(v.getId()), "Vendedor actualizado");
        return VendedorDtos.Detalle.from(v, persona);
    }

    @Transactional
    public void eliminar(Long id) {
        Vendedor v = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Vendedor no encontrado"));
        try {
            repo.delete(v);
            auditoria.registrar("ELIMINAR", "VENDEDOR", String.valueOf(id), "Vendedor eliminado");
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: el vendedor tiene movimientos asociados");
        }
    }
}
