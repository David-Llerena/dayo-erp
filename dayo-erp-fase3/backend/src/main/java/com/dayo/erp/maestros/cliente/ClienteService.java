package com.dayo.erp.maestros.cliente;

import com.dayo.erp.maestros.cliente.dto.ClienteDtos;
import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.maestros.persona.PersonaService;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;
    private final PersonaRepository personaRepo;
    private final PersonaService personaService;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<ClienteDtos.Detalle> buscar(String q, int page, int size) {
        return repo.buscar(q, PageRequest.of(page, Math.min(size, 100)))
            .map(c -> {
                Persona p = personaRepo.findById(c.getPersonaId())
                    .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));
                return ClienteDtos.Detalle.from(c, p);
            });
    }

    @Transactional(readOnly = true)
    public ClienteDtos.Detalle obtener(Long id) {
        Cliente c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Cliente no encontrado"));
        Persona p = personaRepo.findById(c.getPersonaId())
            .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));
        return ClienteDtos.Detalle.from(c, p);
    }

    @Transactional
    public ClienteDtos.Detalle crear(ClienteDtos.CrearRequest req) {
        Persona persona = personaService.crearOReusar(req.persona());

        // Si la persona ya tiene cliente asociado, no se permite duplicar
        if (repo.findByPersonaId(persona.getId()).isPresent()) {
            throw BusinessException.conflict("Ya existe un cliente con esa identificacion");
        }

        Cliente c = Cliente.builder()
            .personaId(persona.getId())
            .tipoCliente(req.tipoCliente())
            .limiteCredito(req.limiteCredito() == null ? BigDecimal.ZERO : req.limiteCredito())
            .diasCredito(req.diasCredito() == null ? 0 : req.diasCredito())
            .descuentoDefecto(req.descuentoDefecto() == null ? BigDecimal.ZERO : req.descuentoDefecto())
            .vendedorId(req.vendedorId())
            .observaciones(req.observaciones())
            .build();
        c = repo.save(c);

        auditoria.registrar("CREAR", "CLIENTE", String.valueOf(c.getId()),
            "Cliente creado: " + persona.getRazonSocial() + " (" + persona.getIdentificacion() + ")");
        return ClienteDtos.Detalle.from(c, persona);
    }

    @Transactional
    public ClienteDtos.Detalle editar(Long id, ClienteDtos.EditarRequest req) {
        Cliente c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Cliente no encontrado"));
        Persona persona = personaRepo.findById(c.getPersonaId())
            .orElseThrow(() -> BusinessException.notFound("Persona inconsistente"));

        if (req.persona() != null) persona = personaService.editar(persona.getId(), req.persona());

        if (req.tipoCliente() != null) c.setTipoCliente(req.tipoCliente());
        if (req.limiteCredito() != null) c.setLimiteCredito(req.limiteCredito());
        if (req.diasCredito() != null) c.setDiasCredito(req.diasCredito());
        if (req.descuentoDefecto() != null) c.setDescuentoDefecto(req.descuentoDefecto());
        if (req.vendedorId() != null) c.setVendedorId(req.vendedorId());
        if (req.observaciones() != null) c.setObservaciones(req.observaciones());

        c = repo.save(c);
        auditoria.registrar("ACTUALIZAR", "CLIENTE", String.valueOf(c.getId()),
            "Cliente actualizado: " + persona.getRazonSocial());
        return ClienteDtos.Detalle.from(c, persona);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente c = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Cliente no encontrado"));
        try {
            repo.delete(c);
            auditoria.registrar("ELIMINAR", "CLIENTE", String.valueOf(id), "Cliente eliminado");
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar: el cliente tiene movimientos");
        }
    }
}
