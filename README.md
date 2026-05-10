# Dayo ERP — Fase 12a

> **Estado actual:** Fase 12a — Hardening de seguridad (parte 1: CORS, headers, health, OpenAPI)
> **Versión:** 0.13.0

## Qué cambió respecto a la Fase 11

Esta fase **NO agrega funcionalidad de negocio**. Endurece la base para que el sistema esté listo para producción real. Es plomería invisible al usuario final, pero crítica antes de exponer el ERP a Internet.

### Cambios concretos

| Archivo | Cambio | Por qué |
|---|---|---|
| `config/CorsConfig.java` | **Nuevo**. CORS dedicado, configurable por ambiente. | El SecurityConfig anterior tenía `allowedOriginPatterns("*")` con `allowCredentials(true)` — combinación peligrosa que permite ataques CSRF cross-origin. Ahora rechaza `*` explícitamente. |
| `config/SecurityConfig.java` | **Refactorizado**. Sacó CORS, agregó headers de seguridad. | HSTS, CSP, X-Frame, X-Content-Type, Referrer-Policy, Permissions-Policy, Cross-Origin-* headers. La cadena de filtros y los `permitAll()` se preservaron exactamente. |
| `config/OpenApiConfig.java` | **Mejorado**. Versión y server desde properties. | Antes la versión estaba hardcoded `0.2.0`. Ahora viene de `app.version`. |
| `common/HealthController.java` | **Reescrito**. `/liveness` y `/readiness`. | Antes solo confirmaba que la JVM respondía. `/readiness` además verifica DB — patrón estándar k8s. |
| `common/ApiResponse.java` | **Extendido**. Nuevo `error(message, data)`. | Para devolver detalle del fallo de readiness sin perder formato uniforme. |
| `application.yml` | **Extendido**. Bloques `app.cors`, `app.security`, `app.openapi`. Perfil `prod` endurecido. | Configuración por ambiente sin tocar código. |

### Lo que NO se tocó (importante)

- ❌ Lógica de negocio: ventas, compras, inventario, contabilidad, bancos, etc.
- ❌ Las 12 migraciones SQL existentes
- ❌ Los DTOs y controladores
- ❌ El frontend (todo igual)
- ❌ El JwtAuthFilter, password encoder, authentication manager

## Headers de seguridad ahora aplicados a todas las respuestas

```
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: strict-origin-when-cross-origin
Permissions-Policy: geolocation=(), microphone=(), camera=(), payment=(), usb=()
Cross-Origin-Opener-Policy: same-origin
Cross-Origin-Resource-Policy: same-site
Content-Security-Policy: <relajada en dev / estricta en prod>

Solo en prod (cuando app.security.production-headers=true):
Strict-Transport-Security: max-age=31536000; includeSubDomains; preload
```

## Endpoints de health

| Endpoint | Propósito | Si falla |
|---|---|---|
| `GET /api/health` | Legacy, equivale a liveness con info del sistema. | El monitoring viejo sigue funcionando. |
| `GET /api/health/liveness` | ¿La JVM responde? | k8s/Docker reinicia el pod. |
| `GET /api/health/readiness` | ¿La app puede atender tráfico? Verifica DB. | LB deja de mandar tráfico, NO reinicia el pod. |

## Configuración por ambiente

### Dev (default)
```yaml
app:
  cors:
    allowed-origins: http://localhost:5173,http://localhost:3000,http://localhost:4173
  security:
    production-headers: false  # CSP relajada para Swagger UI
```

### Prod (`SPRING_PROFILES_ACTIVE=prod`)
```bash
# Variables de entorno tipicas:
CORS_ALLOWED_ORIGINS=https://erp.dayo-repuestos.com
SECURITY_PRODUCTION_HEADERS=true
SWAGGER_ENABLED=false
DB_POOL_MAX=30
JWT_SECRET=<secret real, openssl rand -base64 64>
```

## Cómo probar localmente

```bash
make up-dev

# Verificar headers de seguridad
curl -I http://localhost:8080/api/health

# Probar liveness/readiness
curl http://localhost:8080/api/health/liveness
curl http://localhost:8080/api/health/readiness

# Probar CORS desde origen no permitido (debe bloquear preflight)
curl -X OPTIONS http://localhost:8080/api/usuarios \
     -H "Origin: https://malicioso.com" \
     -H "Access-Control-Request-Method: GET" -v

# Swagger UI con boton Authorize funcional
open http://localhost:8080/swagger-ui.html
```

## Riesgos conocidos que NO resuelve esta fase (van en 12b/c/d/e)

| Riesgo | Fase que lo resolverá |
|---|---|
| Sin rate limiting → vulnerable a brute-force | 12b |
| JWT no revocables → token robado vive hasta expirar | 12b (Redis blacklist) |
| Sin observabilidad → debug a ciegas en producción | 12c |
| Operaciones SRI/PDFs bloquean hilo HTTP | 12d (colas) |
| Sin account lockout tras N intentos fallidos | 12e |

## Recomendación honesta de senior dev

**Antes de seguir generando fases en chat, lleva esto a Claude Code en tu máquina y compílalo.**
Esta fase modifica `SecurityConfig` y `application.yml` — los archivos más sensibles del proyecto.
Si rompí algo (un import, una propiedad mal nombrada), Claude Code te lo dice en 30 segundos
ejecutando `mvn compile`. Yo aquí no tengo cómo verificarlo.

Cuando confirmes que compila y arranca, seguimos con Fase 12b (rate limiting + Redis).
