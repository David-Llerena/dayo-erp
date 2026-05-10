package com.dayo.erp.configuracion.parametro;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.configuracion.parametro.dto.ParametroDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParametroService {

    private final ParametroRepository repo;
    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public List<ParametroDtos.Detalle> listar(String grupo) {
        if (grupo != null) return repo.findByGrupo(grupo).stream().map(ParametroDtos.Detalle::from).toList();
        return repo.findAll().stream().map(ParametroDtos.Detalle::from).toList();
    }

    @Transactional(readOnly = true)
    public ParametroDtos.Detalle obtener(String clave) {
        return ParametroDtos.Detalle.from(repo.findByClave(clave)
            .orElseThrow(() -> BusinessException.notFound("Parametro no encontrado: " + clave)));
    }

    @Transactional
    public ParametroDtos.Detalle actualizar(Long id, ParametroDtos.ActualizarRequest req) {
        Parametro p = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Parametro no encontrado"));
        if (!Boolean.TRUE.equals(p.getEditable())) {
            throw new BusinessException("Este parametro no es editable");
        }

        String valorAnterior = p.getValor();
        p.setValor(req.valor());
        p.setModificadoPor(SecurityUtils.getUsernameActual());
        p = repo.save(p);

        auditoria.registrarConDatos("ACTUALIZAR", "PARAMETRO", String.valueOf(p.getId()),
            "Parametro actualizado: " + p.getClave(), valorAnterior, req.valor());
        return ParametroDtos.Detalle.from(p);
    }
}
