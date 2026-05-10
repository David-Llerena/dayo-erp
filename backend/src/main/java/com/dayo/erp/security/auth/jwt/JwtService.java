package com.dayo.erp.security.auth.jwt;

import com.dayo.erp.security.usuario.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {
    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_PERMISSIONS = "permissions";
    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final JwtProperties props;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generarAccessToken(Usuario u) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + props.getExpiration());
        return Jwts.builder()
            .subject(u.getUsername())
            .claim(CLAIM_USER_ID, u.getId())
            .claim(CLAIM_ROLES, u.getCodigosRoles())
            .claim(CLAIM_PERMISSIONS, u.getCodigosPermisos())
            .claim(CLAIM_TYPE, TYPE_ACCESS)
            .issuedAt(now).expiration(exp)
            .signWith(getKey()).compact();
    }

    public String generarRefreshToken(Usuario u) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + props.getRefreshExpiration());
        return Jwts.builder()
            .subject(u.getUsername())
            .claim(CLAIM_USER_ID, u.getId())
            .claim(CLAIM_TYPE, TYPE_REFRESH)
            .issuedAt(now).expiration(exp)
            .signWith(getKey()).compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
    }

    public boolean esTokenValido(String token) {
        try { parseToken(token); return true; }
        catch (Exception e) { log.debug("Token invalido: {}", e.getMessage()); return false; }
    }

    public String getUsername(String token) { return parseToken(token).getSubject(); }
    public Long getUserId(String token) { return parseToken(token).get(CLAIM_USER_ID, Long.class); }

    @SuppressWarnings("unchecked")
    public List<String> getPermisos(String token) {
        Object claim = parseToken(token).get(CLAIM_PERMISSIONS);
        return claim instanceof List<?> list ? (List<String>) list : List.of();
    }

    public boolean esRefreshToken(String token) {
        return TYPE_REFRESH.equals(parseToken(token).get(CLAIM_TYPE, String.class));
    }

    public boolean esAccessToken(String token) {
        return TYPE_ACCESS.equals(parseToken(token).get(CLAIM_TYPE, String.class));
    }

    public long getExpirationMillis() { return props.getExpiration(); }
}
