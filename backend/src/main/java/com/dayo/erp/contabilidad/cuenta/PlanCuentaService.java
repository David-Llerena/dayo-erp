package com.dayo.erp.contabilidad.cuenta;

import com.dayo.erp.contabilidad.cuenta.dto.CuentaContableDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanCuentaService {

    private final PlanCuentaRepository repo;
    private final CuentaDefaultRepository defaultRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CuentaContableDtos.CuentaDetalle> listar(Boolean soloActivas) {
        var cuentas = soloActivas != null && soloActivas
            ? repo.findByActivoOrderByCodigo(true)
            : repo.findAll(org.springframework.data.domain.Sort.by("codigo"));
        Map<Long, String> codigos = cuentas.stream()
            .collect(Collectors.toMap(PlanCuenta::getId, PlanCuenta::getCodigo));
        return cuentas.stream()
            .map(c -> CuentaContableDtos.CuentaDetalle.from(c,
                c.getPadreId() != null ? codigos.get(c.getPadreId()) : null))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CuentaContableDtos.CuentaArbol> arbol() {
        var cuentas = repo.findByActivoOrderByCodigo(true);
        Map<Long, CuentaContableDtos.CuentaArbol> mapa = new LinkedHashMap<>();
        List<CuentaContableDtos.CuentaArbol> raices = new ArrayList<>();
        for (var c : cuentas) {
            mapa.put(c.getId(), CuentaContableDtos.CuentaArbol.from(c));
        }
        for (var c : cuentas) {
            var nodo = mapa.get(c.getId());
            if (c.getPadreId() == null) {
                raices.add(nodo);
            } else {
                var padre = mapa.get(c.getPadreId());
                if (padre != null) padre.hijos().add(nodo);
                else raices.add(nodo);
            }
        }
        return raices;
    }

    @Transactional(readOnly = true)
    public List<CuentaContableDtos.CuentaDetalle> cuentasMovimiento() {
        return repo.findCuentasMovimiento().stream().map(c ->
            CuentaContableDtos.CuentaDetalle.from(c, null)).toList();
    }

    @Transactional
    public CuentaContableDtos.CuentaDetalle crear(CuentaContableDtos.CuentaCrearRequest req) {
        if (repo.findByCodigo(req.codigo()).isPresent()) {
            throw BusinessException.conflict("Ya existe una cuenta con codigo: " + req.codigo());
        }

        Integer nivel = 1;
        if (req.padreId() != null) {
            var padre = repo.findById(req.padreId())
                .orElseThrow(() -> BusinessException.notFound("Cuenta padre no encontrada"));
            // Si la cuenta padre tiene movimiento=true, ya no podra tenerlo
            if (Boolean.TRUE.equals(padre.getMovimiento())) {
                padre.setMovimiento(false);
                repo.save(padre);
            }
            nivel = padre.getNivel() + 1;
        }

        PlanCuenta c = PlanCuenta.builder()
            .codigo(req.codigo()).nombre(req.nombre()).padreId(req.padreId())
            .nivel(nivel).tipo(req.tipo()).naturaleza(req.naturaleza())
            .movimiento(req.movimiento() != null ? req.movimiento() : true)
            .activo(true).descripcion(req.descripcion())
            .build();
        c = repo.save(c);
        auditoria.registrar("CREAR", "PLAN_CUENTA", String.valueOf(c.getId()),
            "Cuenta " + c.getCodigo() + " - " + c.getNombre());
        String padreCodigo = c.getPadreId() != null
            ? repo.findById(c.getPadreId()).map(PlanCuenta::getCodigo).orElse(null) : null;
        return CuentaContableDtos.CuentaDetalle.from(c, padreCodigo);
    }

    @Transactional
    public CuentaContableDtos.CuentaDetalle editar(Long id, CuentaContableDtos.CuentaEditarRequest req) {
        PlanCuenta c = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
        c.setNombre(req.nombre());
        if (req.activo() != null) c.setActivo(req.activo());
        if (req.movimiento() != null) {
            // Si quiere marcar como movimiento, debe no tener hijos
            if (Boolean.TRUE.equals(req.movimiento()) && !repo.findByPadreIdOrderByCodigo(id).isEmpty()) {
                throw new BusinessException("No se puede marcar como cuenta de movimiento si tiene cuentas hijas");
            }
            c.setMovimiento(req.movimiento());
        }
        if (req.descripcion() != null) c.setDescripcion(req.descripcion());
        c = repo.save(c);
        auditoria.registrar("EDITAR", "PLAN_CUENTA", String.valueOf(id),
            "Cuenta " + c.getCodigo() + " editada");
        String padreCodigo = c.getPadreId() != null
            ? repo.findById(c.getPadreId()).map(PlanCuenta::getCodigo).orElse(null) : null;
        return CuentaContableDtos.CuentaDetalle.from(c, padreCodigo);
    }

    // ============================================
    // CUENTAS DEFAULT
    // ============================================

    @Transactional(readOnly = true)
    public List<CuentaContableDtos.CuentaDefaultDetalle> listarDefaults() {
        return defaultRepo.findAll().stream().map(d -> {
            PlanCuenta c = d.getCuentaId() != null ? repo.findById(d.getCuentaId()).orElse(null) : null;
            return CuentaContableDtos.CuentaDefaultDetalle.from(d, c);
        }).toList();
    }

    @Transactional
    public CuentaContableDtos.CuentaDefaultDetalle asignarDefault(CuentaContableDtos.AsignarCuentaDefaultRequest req) {
        var d = defaultRepo.findByConcepto(req.concepto())
            .orElseThrow(() -> BusinessException.notFound("Concepto no encontrado: " + req.concepto()));
        PlanCuenta c = repo.findById(req.cuentaId())
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
        if (!Boolean.TRUE.equals(c.getMovimiento())) {
            throw new BusinessException("La cuenta debe ser de movimiento");
        }
        d.setCuentaId(c.getId());
        defaultRepo.save(d);
        auditoria.registrar("ASIGNAR", "CUENTA_DEFAULT", req.concepto(),
            "Concepto " + req.concepto() + " asignado a cuenta " + c.getCodigo());
        return CuentaContableDtos.CuentaDefaultDetalle.from(d, c);
    }

    @Transactional(readOnly = true)
    public Optional<PlanCuenta> obtenerCuentaDefault(String concepto) {
        return defaultRepo.findByConcepto(concepto)
            .filter(d -> d.getCuentaId() != null)
            .flatMap(d -> repo.findById(d.getCuentaId()));
    }
}
