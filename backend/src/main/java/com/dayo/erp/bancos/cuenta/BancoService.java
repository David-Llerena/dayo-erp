package com.dayo.erp.bancos.cuenta;

import com.dayo.erp.bancos.cuenta.dto.CuentaDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BancoService {

    private final BancoRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CuentaDtos.BancoDetalle> listar() {
        return repo.findByActivoOrderByNombre(true).stream()
            .map(CuentaDtos.BancoDetalle::from).toList();
    }

    @Transactional
    public CuentaDtos.BancoDetalle crear(CuentaDtos.BancoCrearRequest req) {
        if (repo.findByCodigo(req.codigo()).isPresent()) {
            throw BusinessException.conflict("Codigo de banco ya existe: " + req.codigo());
        }
        Banco b = Banco.builder()
            .codigo(req.codigo()).nombre(req.nombre()).swift(req.swift())
            .pais(req.pais() != null ? req.pais() : "EC")
            .build();
        b = repo.save(b);
        auditoria.registrar("CREAR", "BANCO", String.valueOf(b.getId()), "Banco creado: " + b.getCodigo());
        return CuentaDtos.BancoDetalle.from(b);
    }
}
