package com.dayo.erp.security.auth;

import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.auth.dto.LoginRequest;
import com.dayo.erp.security.auth.dto.LoginResponse;
import com.dayo.erp.security.auth.dto.RefreshRequest;
import com.dayo.erp.security.auth.jwt.JwtService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.Usuario;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_INTENTOS_FALLIDOS = 5;

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditoriaService auditoria;

    @Transactional
    public LoginResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepo.findByUsername(req.username())
            .orElseThrow(() -> {
                auditoria.registrarLogin(req.username(), null, false, "Usuario no existe");
                return BusinessException.unauthorized("Credenciales invalidas");
            });

        if (Boolean.TRUE.equals(usuario.getBloqueado())) {
            auditoria.registrarLogin(req.username(), usuario.getId(), false, "Usuario bloqueado");
            throw BusinessException.unauthorized("Usuario bloqueado. Contacte al administrador");
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            auditoria.registrarLogin(req.username(), usuario.getId(), false, "Usuario inactivo");
            throw BusinessException.unauthorized("Usuario inactivo");
        }

        if (!passwordEncoder.matches(req.password(), usuario.getPasswordHash())) {
            int intentos = usuario.getIntentosFallidos() + 1;
            usuario.setIntentosFallidos(intentos);
            String motivo = "Password incorrecto (intento " + intentos + ")";
            if (intentos >= MAX_INTENTOS_FALLIDOS) {
                usuario.setBloqueado(true);
                motivo = "Bloqueado por " + MAX_INTENTOS_FALLIDOS + " intentos fallidos";
                log.warn("Usuario {} bloqueado", usuario.getUsername());
            }
            usuarioRepo.save(usuario);
            auditoria.registrarLogin(req.username(), usuario.getId(), false, motivo);
            throw BusinessException.unauthorized("Credenciales invalidas");
        }

        usuario.setIntentosFallidos(0);
        usuario.setUltimoLogin(OffsetDateTime.now());
        usuarioRepo.save(usuario);
        auditoria.registrarLogin(req.username(), usuario.getId(), true, null);
        return construirRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public LoginResponse refresh(RefreshRequest req) {
        try {
            if (!jwtService.esTokenValido(req.refreshToken()) || !jwtService.esRefreshToken(req.refreshToken())) {
                throw BusinessException.unauthorized("Refresh token invalido");
            }
            String username = jwtService.getUsername(req.refreshToken());
            Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"));
            if (!Boolean.TRUE.equals(usuario.getActivo()) || Boolean.TRUE.equals(usuario.getBloqueado())) {
                throw BusinessException.unauthorized("Usuario no disponible");
            }
            return construirRespuesta(usuario);
        } catch (BusinessException be) { throw be; }
        catch (Exception e) { throw BusinessException.unauthorized("Refresh token invalido"); }
    }

    @Transactional(readOnly = true)
    public LoginResponse.UsuarioSesionDto me(String username) {
        Usuario u = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"));
        return mapearSesion(u);
    }

    private LoginResponse construirRespuesta(Usuario u) {
        return LoginResponse.builder()
            .accessToken(jwtService.generarAccessToken(u))
            .refreshToken(jwtService.generarRefreshToken(u))
            .tokenType("Bearer")
            .expiresIn(jwtService.getExpirationMillis() / 1000)
            .usuario(mapearSesion(u))
            .build();
    }

    private LoginResponse.UsuarioSesionDto mapearSesion(Usuario u) {
        return LoginResponse.UsuarioSesionDto.builder()
            .id(u.getId()).username(u.getUsername())
            .nombres(u.getNombres()).apellidos(u.getApellidos())
            .email(u.getEmail()).debeCambiarPassword(u.getDebeCambiarPassword())
            .roles(u.getCodigosRoles()).permisos(u.getCodigosPermisos())
            .build();
    }
}
