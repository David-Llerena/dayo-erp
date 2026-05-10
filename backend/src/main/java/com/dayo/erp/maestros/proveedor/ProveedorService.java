package com.dayo.erp.maestros.proveedor;

import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.persona.PersonaService;
import com.dayo.erp.maestros.proveedor.dto.ProveedorDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository repo;
    private final PersonaRepository personaRepo;
    private final PersonaService personaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<ProveedorDtos.Detalle> buscar(String q, int page, int size) {
        return repo.buscar(q, PageRequest.of(page, Math.min(size, 100)))
            .map(pr -> {
                Persona p = personaRepo.findById(pr.getPersonaId())
                    .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));
                return ProveedorDtos.Detalle.from(pr, p);
            });
    }

    @Transactional(readOnly = true)
    public ProveedorDtos.Detalle obtener(Long id) {
        Proveedor pr = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Proveedor no encontrado"));
        Persona p = personaRepo.findById(pr.getPersonaId())
            .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));
        return ProveedorDtos.Detalle.from(pr, p);
    }

    @Transactional
    public ProveedorDtos.Detalle crear(ProveedorDtos.CrearRequest req) {
        Persona persona = personaService.crearOReusar(req.persona());
        if (repo.findByPersonaId(persona.getId()).isPresent()) {
            throw BusinessException.conflict("Ya existe un proveedor con esa identificacion");
        }

        Proveedor pr = Proveedor.builder()
            .personaId(persona.getId())
            .contactoComercial(req.contactoComercial())
            .telefonoContacto(req.telefonoContacto())
            .emailContacto(req.emailContacto())
            .plazoPagoDias(req.plazoPagoDias() == null ? 0 : req.plazoPagoDias())
            .cuentaContable(req.cuentaContable())
            .observaciones(req.observaciones())
            .build();
        pr = repo.save(pr);
        auditoria.registrar("CREAR", "PROVEEDOR", String.valueOf(pr.getId()),
            "Proveedor creado: " + persona.getRazonSocial());
        return ProveedorDtos.Detalle.from(pr, persona);
    }

    @Transactional
    public ProveedorDtos.Detalle editar(Long id, ProveedorDtos.EditarRequest req) {
        Proveedor pr = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Proveedor no encontrado"));
        Persona persona = personaRepo.findById(pr.getPersonaId())
            .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));

        if (req.persona() != null) persona = personaService.editar(persona.getId(), req.persona());
        if (req.contactoComercial() != null) pr.setContactoComercial(req.contactoComercial());
        if (req.telefonoContacto() != null) pr.setTelefonoContacto(req.telefonoContacto());
        if (req.emailContacto() != null) pr.setEmailContacto(req.emailContacto());
        if (req.plazoPagoDias() != null) pr.setPlazoPagoDias(req.plazoPagoDias());
        if (req.cuentaContable() != null) pr.setCuentaContable(req.cuentaContable());
        if (req.observaciones() != null) pr.setObservaciones(req.observaciones());

        pr = repo.save(pr);
        auditoria.registrar("ACTUALIZAR", "PROVEEDOR", String.valueOf(pr.getId()),
            "Proveedor actualizado: " + persona.getRazonSocial());
        return ProveedorDtos.Detalle.from(pr, persona);
    }

    @Transactional
    public void eliminar(Long id) {
        Proveedor pr = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Proveedor no encontrado"));
        try {
            repo.delete(pr);
            auditoria.registrar("ELIMINAR", "PROVEEDOR", String.valueOf(id), "Proveedor eliminado");
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: el proveedor tiene movimientos");
        }
    }
}
