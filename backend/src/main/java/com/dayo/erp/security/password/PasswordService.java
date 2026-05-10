package com.dayo.erp.security.password;

import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.password.dto.PasswordDtos;
import com.dayo.erp.security.usuario.Usuario;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordService {

    private static final long EXPIRACION_MINUTOS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepo;
    private final TokenRecuperacionRepository tokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoria;

    @Transactional
    public void cambiarPassword(String username, PasswordDtos.CambiarRequest req) {
        Usuario u = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
        if (!passwordEncoder.matches(req.passwordActual(), u.getPasswordHash())) {
            throw BusinessException.unauthorized("Password actual incorrecto");
        }
        if (passwordEncoder.matches(req.passwordNuevo(), u.getPasswordHash())) {
            throw new BusinessException("El nuevo password debe ser distinto al actual");
        }
        u.setPasswordHash(passwordEncoder.encode(req.passwordNuevo()));
        u.setDebeCambiarPassword(false);
        usuarioRepo.save(u);
        auditoria.registrar("CAMBIAR_PASSWORD", "USUARIO", String.valueOf(u.getId()), "Usuario cambio su password");
    }

    @Transactional
    public void solicitarRecuperacion(PasswordDtos.SolicitarRecuperacionRequest req) {
        usuarioRepo.findByEmail(req.email().toLowerCase()).ifPresent(u -> {
            String token = generarToken();
            tokenRepo.save(TokenRecuperacion.builder()
                .usuarioId(u.getId()).token(token)
                .expira(OffsetDateTime.now().plusMinutes(EXPIRACION_MINUTOS))
                .usado(false).build());
            log.info("Token de recuperacion para {} (DEV ONLY): {}", u.getEmail(), token);
            auditoria.registrar("SOLICITAR_RECUPERACION", "USUARIO", String.valueOf(u.getId()),
                "Solicitud de recuperacion de password");
        });
    }

    @Transactional
    public void resetearConToken(PasswordDtos.ResetRequest req) {
        TokenRecuperacion tr = tokenRepo.findByToken(req.token())
            .orElseThrow(() -> BusinessException.unauthorized("Token invalido"));
        if (!tr.esValido()) throw BusinessException.unauthorized("Token expirado o ya utilizado");

        Usuario u = usuarioRepo.findById(tr.getUsuarioId())
            .orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
        u.setPasswordHash(passwordEncoder.encode(req.passwordNuevo()));
        u.setDebeCambiarPassword(false);
        u.setIntentosFallidos(0);
        u.setBloqueado(false);
        usuarioRepo.save(u);

        tr.setUsado(true);
        tokenRepo.save(tr);
        auditoria.registrar("RESET_PASSWORD_TOKEN", "USUARIO", String.valueOf(u.getId()),
            "Password reseteado mediante token");
    }

    private String generarToken() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
