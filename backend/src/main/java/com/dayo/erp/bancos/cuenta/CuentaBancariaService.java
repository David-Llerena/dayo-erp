package com.dayo.erp.bancos.cuenta;

import com.dayo.erp.bancos.cuenta.dto.CuentaDtos;
import com.dayo.erp.configuracion.empresa.EmpresaRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuentaBancariaService {

    private final CuentaBancariaRepository repo;
    private final BancoRepository bancoRepo;
    private final EmpresaRepository empresaRepo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<CuentaDtos.CuentaDetalle> listar() {
        return repo.findAll().stream().map(this::toDetalle).toList();
    }

    @Transactional(readOnly = true)
    public CuentaDtos.CuentaDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada")));
    }

    private CuentaDtos.CuentaDetalle toDetalle(CuentaBancaria c) {
        String banco = bancoRepo.findById(c.getBancoId()).map(Banco::getNombre).orElse("?");
        return CuentaDtos.CuentaDetalle.from(c, banco);
    }

    @Transactional
    public CuentaDtos.CuentaDetalle crear(CuentaDtos.CuentaCrearRequest req) {
        var empresa = empresaRepo.findAll().stream().findFirst()
            .orElseThrow(() -> new BusinessException("No hay empresa configurada"));

        CuentaBancaria c = CuentaBancaria.builder()
            .empresaId(empresa.getId()).bancoId(req.bancoId())
            .alias(req.alias()).numeroCuenta(req.numeroCuenta())
            .tipoCuenta(req.tipoCuenta()).titular(req.titular())
            .moneda(req.moneda() != null ? req.moneda() : "USD")
            .saldoInicial(req.saldoInicial())
            .saldoActual(req.saldoInicial())
            .saldoConciliado(req.saldoInicial())
            .fechaApertura(req.fechaApertura())
            .observacion(req.observacion())
            .activo(true)
            .build();
        c = repo.save(c);
        auditoria.registrar("CREAR", "CUENTA_BANCARIA", String.valueOf(c.getId()),
            "Cuenta creada: " + c.getAlias() + " #" + c.getNumeroCuenta());
        return toDetalle(c);
    }

    @Transactional
    public CuentaDtos.CuentaDetalle editar(Long id, CuentaDtos.CuentaEditarRequest req) {
        CuentaBancaria c = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
        c.setAlias(req.alias());
        c.setTitular(req.titular());
        if (req.activo() != null) c.setActivo(req.activo());
        if (req.observacion() != null) c.setObservacion(req.observacion());
        c = repo.save(c);
        auditoria.registrar("EDITAR", "CUENTA_BANCARIA", String.valueOf(id),
            "Cuenta editada: " + c.getAlias());
        return toDetalle(c);
    }
}
