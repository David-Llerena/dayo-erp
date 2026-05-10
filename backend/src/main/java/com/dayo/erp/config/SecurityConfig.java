package com.dayo.erp.config;

import com.dayo.erp.security.auth.jwt.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.CrossOriginOpenerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.CrossOriginResourcePolicyHeaderWriter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Configuracion central de seguridad.
 *
 * Cambios sobre la version anterior:
 * - El bean CorsConfigurationSource se movio a CorsConfig dedicado
 * - Se agregaron headers de seguridad HTTP estandar (HSTS, CSP, X-Frame, etc.)
 * - El comportamiento de los headers se ajusta segun ambiente via app.security.production-headers
 *
 * Que NO se cambio (importante para no romper flujos existentes):
 * - La cadena de filtros JwtAuthFilter
 * - Las rutas permitAll (login, refresh, password, health, swagger, publico, webhooks)
 * - El PasswordEncoder BCrypt(10)
 * - El AuthenticationManager
 * - SessionCreationPolicy.STATELESS
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    /**
     * Si true, habilita HSTS y CSP estricta. En dev (false) se relajan para no romper
     * la integracion con el frontend en localhost ni el Swagger UI.
     */
    @Value("${app.security.production-headers:false}")
    private boolean productionHeaders;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> {
                headers
                    .contentTypeOptions(opts -> {})
                    .frameOptions(opts -> opts.deny())
                    .referrerPolicy(opts -> opts.policy(
                        ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                    .permissionsPolicyHeader(opts -> opts.policy(
                        "geolocation=(), microphone=(), camera=(), payment=(), usb=()"))
                    .crossOriginOpenerPolicy(opts -> opts.policy(
                        CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy.SAME_ORIGIN))
                    .crossOriginResourcePolicy(opts -> opts.policy(
                        CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy.SAME_SITE));

                if (productionHeaders) {
                    // HSTS solo en prod (rompe localhost sin HTTPS)
                    headers.httpStrictTransportSecurity(hsts -> hsts
                        .includeSubDomains(true)
                        .preload(true)
                        .maxAgeInSeconds(31536000));

                    // CSP estricta para una API que no sirve HTML
                    headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'none'; frame-ancestors 'none'; base-uri 'none'"));
                } else {
                    // Dev: relajada para que Swagger UI funcione
                    headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                        "style-src 'self' 'unsafe-inline'; " +
                        "img-src 'self' data: blob:; " +
                        "font-src 'self' data:; " +
                        "connect-src 'self'"));
                }
            })
            .authorizeHttpRequests(auth -> auth
                // ---- Endpoints publicos por diseño ----
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/refresh").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/password/recuperar").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/password/reset").permitAll()
                // ---- Health checks (publicos para load balancer / k8s) ----
                .requestMatchers("/api/health/**").permitAll()
                .requestMatchers("/actuator/health/**").permitAll()
                .requestMatchers("/actuator/info").permitAll()
                // ---- Documentacion (en prod se puede ocultar via springdoc.api-docs.enabled=false) ----
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                // ---- Modulo de pagos publico (valida con token o firma propia) ----
                .requestMatchers("/api/publico/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/webhooks/**").permitAll()
                // ---- Resto requiere autenticacion ----
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
