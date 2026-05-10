package com.dayo.erp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuracion CORS dedicada y controlada por ambiente.
 *
 * Filosofia:
 * - Dev: permite localhost en cualquier puerto (frontend puede correr en 3000, 5173, etc.)
 * - Prod: solo dominios explicitamente listados en la propiedad app.cors.allowed-origins
 *
 * NUNCA se permite "*" cuando allowCredentials es true porque la spec CORS lo prohibe
 * explicitamente y el navegador rechazara las respuestas. Usar allowedOriginPatterns
 * con el patron correcto para cada ambiente.
 *
 * Headers expuestos: solo los que el frontend necesita leer.
 * Headers permitidos: lista explicita en lugar de wildcard para defense-in-depth.
 */
@Configuration
@Slf4j
public class CorsConfig {

    /**
     * Origenes permitidos. Configurable via app.cors.allowed-origins.
     * Default: solo localhost en dev. En prod debe definirse explicitamente.
     */
    @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000,http://localhost:4173}")
    private String allowedOrigins;

    /**
     * Tiempo en segundos que el navegador puede cachear la respuesta del preflight.
     * Default 1 hora. En prod se puede subir a 24h para reducir trafico de OPTIONS.
     */
    @Value("${app.cors.max-age-seconds:3600}")
    private Long maxAgeSeconds;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();

        List<String> origins = Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .toList();

        // Validacion: no permitir wildcard con credentials true (ataque CSRF cross-origin)
        if (origins.contains("*")) {
            throw new IllegalStateException(
                "CORS: no se permite '*' como origen cuando allowCredentials=true. " +
                "Configura origenes especificos en app.cors.allowed-origins");
        }

        cfg.setAllowedOriginPatterns(origins);
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Lista explicita de headers permitidos (defense-in-depth vs wildcard)
        cfg.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "Accept",
            "Origin",
            "X-Requested-With",
            "X-Correlation-Id"   // para tracing futuro
        ));

        // Solo exponemos headers que el frontend necesita leer
        cfg.setExposedHeaders(List.of(
            "Authorization",
            "X-Correlation-Id",
            "X-Total-Count"      // util para paginacion en headers
        ));

        cfg.setAllowCredentials(true);
        cfg.setMaxAge(maxAgeSeconds);

        log.info("CORS configurado para origenes: {}", origins);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
