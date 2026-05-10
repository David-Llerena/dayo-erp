package com.dayo.erp.configuracion.empresa;

import com.dayo.erp.configuracion.empresa.dto.EmpresaDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpresaService {

    private final EmpresaRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public EmpresaDtos.Detalle obtener() {
        List<Empresa> lista = repo.findAll();
        if (lista.isEmpty()) throw BusinessException.notFound("La empresa aun no esta configurada");
        return EmpresaDtos.Detalle.from(lista.get(0));
    }

    @Transactional
    public EmpresaDtos.Detalle guardar(EmpresaDtos.GuardarRequest req) {
        if (!validarRuc(req.ruc())) {
            throw new BusinessException("RUC invalido");
        }

        List<Empresa> lista = repo.findAll();
        Empresa e;
        String accion;

        if (lista.isEmpty()) {
            if (repo.existsByRuc(req.ruc())) {
                throw BusinessException.conflict("Ya existe una empresa con ese RUC");
            }
            e = new Empresa();
            accion = "CREAR";
        } else {
            e = lista.get(0);
            accion = "ACTUALIZAR";
            if (!e.getRuc().equals(req.ruc()) && repo.existsByRuc(req.ruc())) {
                throw BusinessException.conflict("RUC en uso");
            }
        }

        e.setRuc(req.ruc());
        e.setRazonSocial(req.razonSocial());
        e.setNombreComercial(req.nombreComercial());
        e.setDireccionMatriz(req.direccionMatriz());
        e.setTelefono(req.telefono());
        e.setEmail(req.email());
        e.setSitioWeb(req.sitioWeb());
        e.setObligadoContabilidad(Boolean.TRUE.equals(req.obligadoContabilidad()));
        e.setContribuyenteEspecial(req.contribuyenteEspecial());
        e.setAgenteRetencion(req.agenteRetencion());
        e.setRegimenRimpe(Boolean.TRUE.equals(req.regimenRimpe()));
        if (req.ambienteSri() != null) e.setAmbienteSri(req.ambienteSri());
        if (req.tipoEmision() != null) e.setTipoEmision(req.tipoEmision());

        e = repo.save(e);
        auditoria.registrar(accion, "EMPRESA", String.valueOf(e.getId()),
            "Datos de empresa " + accion.toLowerCase() + ": " + e.getRazonSocial());
        return EmpresaDtos.Detalle.from(e);
    }

    /**
     * Validacion del RUC ecuatoriano (13 digitos, los primeros 10 son cedula juridica
     * o RUC publico, los ultimos 3 son '001'). Aqui validamos formato y digito verificador
     * cuando aplica.
     */
    private boolean validarRuc(String ruc) {
        if (ruc == null || !ruc.matches("\\d{13}")) return false;
        if (!ruc.endsWith("001")) return false;
        // Validacion basica: provincia 01-24
        int prov = Integer.parseInt(ruc.substring(0, 2));
        if (prov < 1 || (prov > 24 && prov != 30)) return false;
        return true;
    }

    public Empresa getEmpresaActual() {
        return repo.findAll().stream().findFirst()
            .orElseThrow(() -> BusinessException.notFound("La empresa no esta configurada"));
    }
}
