package com.dayo.erp.security.auditoria;

import com.dayo.erp.common.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepo;
    private final LoginHistoriaRepository loginRepo;

    @Async
    public void registrar(String accion, String entidad, String entidadId, String descripcion) {
        try {
            auditoriaRepo.save(Auditoria.builder()
                .usuario(SecurityUtils.getUsernameActual())
                .accion(accion).entidad(entidad).entidadId(entidadId)
                .descripcion(descripcion).ipOrigen(SecurityUtils.getIpActual())
                .build());
        } catch (Exception e) { log.error("Error al registrar auditoria", e); }
    }

    @Async
    public void registrarConDatos(String accion, String entidad, String entidadId,
                                   String descripcion, String datosAntes, String datosDespues) {
        try {
            auditoriaRepo.save(Auditoria.builder()
                .usuario(SecurityUtils.getUsernameActual())
                .accion(accion).entidad(entidad).entidadId(entidadId)
                .descripcion(descripcion).datosAntes(datosAntes).datosDespues(datosDespues)
                .ipOrigen(SecurityUtils.getIpActual())
                .build());
        } catch (Exception e) { log.error("Error al registrar auditoria", e); }
    }

    @Async
    public void registrarLogin(String username, Long usuarioId, boolean exitoso, String motivoFallo) {
        try {
            loginRepo.save(LoginHistoria.builder()
                .username(username).usuarioId(usuarioId)
                .exitoso(exitoso).motivoFallo(motivoFallo)
                .ipOrigen(SecurityUtils.getIpActual())
                .userAgent(SecurityUtils.getUserAgent())
                .build());
        } catch (Exception e) { log.error("Error al registrar login", e); }
    }
}
