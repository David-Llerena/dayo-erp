# Dayo ERP

ERP modular para **Dayo Repuestos** — venta de repuestos vehiculares, inventario, ventas, compras, caja, bancos, contabilidad, facturación electrónica Ecuador, pagos en línea, reportes y dashboard.

> **Estado actual:** Fase 3 — Maestros de Dayo
> **Versión:** 0.4.0

---

## Stack

| Capa | Tecnología |
|------|-----------|
| Backend | Spring Boot 3.3, Java 21, Spring Security, JPA, Flyway, JJWT 0.12 |
| Frontend | React 18, TypeScript, Vite, Ant Design, Axios, Zustand, React Router |
| Base de datos | PostgreSQL 16 |
| Infraestructura | Docker, Docker Compose, Nginx |

---

## Lo nuevo en Fase 3

- ✅ **Personas** (entidad base genérica) reutilizada por clientes, proveedores y vendedores — sin duplicar datos cuando una empresa cumple más de un rol
- ✅ **Clientes** con tipo (final/mayorista/especial), límite de crédito, días de crédito, descuento por defecto y vendedor asignado
- ✅ **Proveedores** con contacto comercial, plazo de pago y cuenta contable
- ✅ **Vendedores** con código único, % comisión, meta mensual y sucursal asignada
- ✅ **Productos / repuestos** con: códigos múltiples (interno, barras, fabricante), 3 listas de precio, IVA/ICE/IRBPNR, stock min/max, control de stock opcional
- ✅ **Códigos alternos** del producto: OEM, fabricante, código antiguo, código de proveedor
- ✅ **Compatibilidad vehicular** con marca, modelo y rango de años
- ✅ **Marcas** y **categorías de producto** (categorías jerárquicas con árbol)
- ✅ **Unidades de medida** con flag de decimales permitidos
- ✅ **Catálogo vehicular** completo (marcas + modelos)
- ✅ Validación de cédula ecuatoriana con algoritmo módulo 10
- ✅ Validación de RUC (13 dígitos terminando en 001)
- ✅ Soporte de consumidor final con identificación 9999999999999

### Lo que viene de fases anteriores

- ✅ Autenticación JWT (access + refresh)
- ✅ Usuarios, roles y permisos con asignación N-N
- ✅ Bloqueo automático tras 5 intentos fallidos, cambio forzado de contraseña, recuperación
- ✅ Auditoría: bitácora de cambios + historial de logins
- ✅ Configuración multi-empresa, sucursales, bodegas, cajas
- ✅ Establecimientos SRI con puntos de emisión
- ✅ Secuenciales con bloqueo pesimista y ajustes auditados
- ✅ Generador de clave de acceso SRI 49 dígitos (módulo 11)
- ✅ Carga y validación de firma electrónica .p12 (PKCS12) con cifrado AES-256-GCM
- ✅ Catálogos SRI: tipos comprobante, identificación, IVA, formas de pago

---

## Cómo levantar

```bash
cp .env.dev .env
make up-dev
```

O sin make:
```bash
docker compose --env-file .env.dev -f docker-compose.yml -f docker-compose.dev.yml up --build
```

Luego abre **http://localhost** y accede con:

| Usuario | Contraseña inicial |
|---------|-------------------|
| `admin` | `Admin2024!` |

---

## Flujo recomendado para empezar a usar Fase 3

1. **Maestros → Marcas** — Bosch, NGK, Brembo... ya vienen 10 precargadas.
2. **Maestros → Categorías** — define tu árbol (Frenos > Pastillas > Cerámicas).
3. **Maestros → Unidades de medida** — UND, CAJ, KG... ya vienen 11 precargadas.
4. **Maestros → Vehículos** — agrega los modelos por cada marca (Toyota Hilux, Chevrolet Aveo...).
5. **Maestros → Vendedores** — registra al equipo comercial.
6. **Maestros → Clientes** — empieza por el consumidor final (cédula 9999999999999).
7. **Maestros → Proveedores** — registra proveedores con su plazo de pago.
8. **Maestros → Productos** — el catálogo completo, con compatibilidad y códigos alternos.

---

## Permisos de la Fase 3

| Código | Acción |
|--------|--------|
| `CLIENTE_VER` / `CLIENTE_GESTIONAR` | Ver / CRUD de clientes |
| `PROVEEDOR_VER` / `PROVEEDOR_GESTIONAR` | Ver / CRUD de proveedores |
| `VENDEDOR_VER` / `VENDEDOR_GESTIONAR` | Ver / CRUD de vendedores |
| `PRODUCTO_VER` / `PRODUCTO_GESTIONAR` | Ver / CRUD de productos, códigos alternos y compatibilidad |
| `MAESTRO_PRODUCTO_GESTIONAR` | Marcas, categorías, unidades de medida |
| `VEHICULO_GESTIONAR` | Marcas y modelos de vehículos |

Todos asignados automáticamente al rol `SUPER_ADMIN`. Para otros roles, asígnalos en **Administración → Roles**.

---

## Endpoints principales (Fase 3)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/clientes?q=&page=&size=` | Buscar clientes paginado |
| `POST/PUT/DELETE` | `/api/clientes` | CRUD de clientes |
| `GET` | `/api/proveedores?q=&page=&size=` | Buscar proveedores paginado |
| `POST/PUT/DELETE` | `/api/proveedores` | CRUD de proveedores |
| `GET/POST/PUT/DELETE` | `/api/vendedores` | CRUD de vendedores |
| `GET/POST/PUT/DELETE` | `/api/marcas-producto` | CRUD de marcas |
| `GET` | `/api/categorias-producto/arbol` | Árbol jerárquico de categorías |
| `GET/POST/PUT/DELETE` | `/api/categorias-producto` | CRUD de categorías |
| `GET/POST/PUT/DELETE` | `/api/unidades-medida` | CRUD de unidades |
| `GET` | `/api/productos?q=&marcaId=&categoriaId=&soloActivos=&page=&size=` | Buscar productos con filtros |
| `GET` | `/api/productos/{id}` | Obtener producto |
| `GET` | `/api/productos/codigo/{codigo}` | Buscar por código exacto |
| `POST/PUT/DELETE` | `/api/productos` | CRUD de productos |
| `GET/POST` | `/api/productos/{id}/codigos-alternos` | Listar/agregar códigos alternos |
| `DELETE` | `/api/productos/codigos-alternos/{codigoId}` | Eliminar código alterno |
| `GET/POST` | `/api/productos/{id}/compatibilidad` | Listar/agregar compatibilidad vehicular |
| `DELETE` | `/api/productos/compatibilidad/{compatId}` | Eliminar compatibilidad |
| `GET/POST/PUT/DELETE` | `/api/vehiculos/marcas` | CRUD de marcas de vehículos |
| `GET` | `/api/vehiculos/marcas/{id}/modelos` | Modelos de una marca |
| `POST/PUT/DELETE` | `/api/vehiculos/modelos` | CRUD de modelos |

Documentación interactiva completa en **http://localhost/swagger-ui.html**.

---

## Datos semilla precargados

**Unidades de medida (11):** UND, CAJ, PAR, JGO, LT, GAL, ML, KG, GR, MT, SRV.

**Marcas de productos (10):** Bosch, NGK, Denso, Mann Filter, Mahle, Brembo, Gates, SKF, Valeo, Genérico.

**Categorías raíz (10):** Motor, Frenos, Suspensión, Transmisión, Eléctrico, Filtros, Lubricantes, Carrocería, Accesorios, Servicios.

**Marcas de vehículos (15):** Chevrolet, Toyota, Hyundai, Kia, Nissan, Mazda, Suzuki, Ford, Renault, Volkswagen, Mitsubishi, Honda, Great Wall, Chery, JAC.

---

## Validaciones de identificación ecuatorianas

- **Cédula (tipo 05):** 10 dígitos. Valida primer dígito de provincia (01-24, 30) y dígito verificador con algoritmo módulo 10.
- **RUC (tipo 04):** 13 dígitos terminando en `001`.
- **Pasaporte (tipo 06):** mínimo 5 caracteres.
- **Consumidor final (tipo 07):** debe ser exactamente `9999999999999`.
- **Identificación exterior (tipo 08):** mínimo 3 caracteres.

---

## Reglas de negocio críticas

- Una **persona** identificada por (tipo, identificación) puede ser cliente y proveedor simultáneamente; los datos personales se centralizan.
- El **código de producto** es único en toda la base.
- No se puede **eliminar** un producto, marca o categoría que tenga referencias (movimientos, productos asociados); en su lugar, **desactiva** el registro.
- Para **categorías**, una categoría no puede ser padre de sí misma ni de uno de sus descendientes.
- En **compatibilidad vehicular**, el `año desde` no puede ser mayor que `año hasta`.
- Las **comisiones de vendedor** están entre 0 y 100%.
- Los **descuentos por defecto** de cliente están entre 0 y 100%.

---

## Próximas fases

| Fase | Contenido |
|------|-----------|
| **Fase 4** | Inventario, kardex, transferencias entre bodegas, ajustes, toma física |
| Fase 5 | Compras, ingreso de productos, devoluciones, cuentas por pagar |
| Fase 6 | Ventas, cotizaciones, facturas, caja, notas de crédito |
| Fase 7 | **Facturación electrónica completa** (XML, firma, envío SRI, autorización, RIDE) |
| Fase 8 | Pasarelas de pago, botón de pago, webhooks |
| Fase 9 | Bancos, conciliación, CxC/CxP completo |
| Fase 10 | Contabilidad, plan de cuentas, asientos, estados financieros |
| Fase 11 | Reportes y dashboard gerencial |
| Fase 12 | E-commerce y aplicación móvil |

---

## Comandos útiles

```bash
# Levantar en desarrollo
make up-dev

# Detener
make down

# Ver logs
make logs

# Reset total de la base de datos
make reset-db

# Ejecutar tests del backend
make test-backend

# Limpiar todo (volúmenes incluidos)
make clean
```
