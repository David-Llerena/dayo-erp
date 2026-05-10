package com.dayo.erp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracion OpenAPI / Swagger UI.
 *
 * Mejoras sobre version anterior:
 * - Version y descripcion ahora vienen de application.yml (no hardcoded)
 * - Servidores configurables por ambiente
 * - Esquema bearerAuth bien documentado para que el boton "Authorize" funcione en Swagger UI
 *
 * Para deshabilitar Swagger en produccion (recomendado), poner en application-prod.yml:
 *   springdoc:
 *     api-docs:
 *       enabled: false
 *     swagger-ui:
 *       enabled: false
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Value("${app.version:0.13.0}")
    private String appVersion;

    @Value("${app.openapi.server-url:http://localhost:8080}")
    private String serverUrl;

    @Value("${app.openapi.server-description:Servidor local de desarrollo}")
    private String serverDescription;

    @Bean
    public OpenAPI dayoOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Dayo ERP API")
                .description("""
                    API REST del ERP modular para Dayo Repuestos.

                    **Autenticacion**: la mayoria de endpoints requiere un JWT en el header
                    `Authorization: Bearer <token>`. Para obtenerlo, llamar a `POST /api/auth/login`
                    con username y password. El token devuelto se debe colocar en el boton
                    "Authorize" arriba a la derecha para probar endpoints protegidos.

                    **Permisos**: cada endpoint protegido valida un permiso especifico (ej. `PERM_VENTA_CREAR`).
                    El usuario `admin` por defecto tiene todos los permisos.
                    """)
                .version(appVersion)
                .contact(new Contact()
                    .name("Equipo Dayo ERP")
                    .email("dev@dayoerp.local"))
                .license(new License()
                    .name("Propietario - Dayo Repuestos")))
            .servers(List.of(
                new Server().url(serverUrl).description(serverDescription)
            ))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME, new SecurityScheme()
                    .name(SECURITY_SCHEME)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("""
                        JWT obtenido en POST /api/auth/login.

                        Pegar SOLO el token (sin la palabra "Bearer", Swagger la agrega automaticamente).
                        """)));
    }
}
