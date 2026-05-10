-- ============================================
-- DAYO ERP - Fase 1: Seguridad
-- Version: V2
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_permiso (
    id            BIGSERIAL PRIMARY KEY,
    codigo        VARCHAR(80)  NOT NULL UNIQUE,
    nombre        VARCHAR(150) NOT NULL,
    modulo        VARCHAR(50)  NOT NULL,
    descripcion   VARCHAR(300),
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_permiso_modulo ON dayo.tb_m_permiso(modulo);

CREATE TABLE IF NOT EXISTS dayo.tb_m_rol (
    id             BIGSERIAL PRIMARY KEY,
    codigo         VARCHAR(50)  NOT NULL UNIQUE,
    nombre         VARCHAR(100) NOT NULL,
    descripcion    VARCHAR(300),
    es_sistema     BOOLEAN      NOT NULL DEFAULT FALSE,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_usuario (
    id                BIGSERIAL PRIMARY KEY,
    username          VARCHAR(50)  NOT NULL UNIQUE,
    password_hash     VARCHAR(255) NOT NULL,
    email             VARCHAR(150) NOT NULL UNIQUE,
    nombres           VARCHAR(100) NOT NULL,
    apellidos         VARCHAR(100) NOT NULL,
    telefono          VARCHAR(20),
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    bloqueado         BOOLEAN      NOT NULL DEFAULT FALSE,
    intentos_fallidos INTEGER      NOT NULL DEFAULT 0,
    debe_cambiar_password BOOLEAN  NOT NULL DEFAULT TRUE,
    ultimo_login      TIMESTAMPTZ,
    fecha_creacion    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMPTZ,
    creado_por        VARCHAR(50),
    modificado_por    VARCHAR(50)
);
CREATE INDEX idx_usuario_email ON dayo.tb_m_usuario(email);
CREATE INDEX idx_usuario_activo ON dayo.tb_m_usuario(activo);

CREATE TABLE IF NOT EXISTS dayo.tb_r_rol_permiso (
    rol_id      BIGINT NOT NULL REFERENCES dayo.tb_m_rol(id) ON DELETE CASCADE,
    permiso_id  BIGINT NOT NULL REFERENCES dayo.tb_m_permiso(id) ON DELETE CASCADE,
    fecha_asignacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (rol_id, permiso_id)
);

CREATE TABLE IF NOT EXISTS dayo.tb_r_usuario_rol (
    usuario_id  BIGINT NOT NULL REFERENCES dayo.tb_m_usuario(id) ON DELETE CASCADE,
    rol_id      BIGINT NOT NULL REFERENCES dayo.tb_m_rol(id) ON DELETE CASCADE,
    fecha_asignacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    asignado_por VARCHAR(50),
    PRIMARY KEY (usuario_id, rol_id)
);

CREATE TABLE IF NOT EXISTS dayo.tb_h_login (
    id           BIGSERIAL PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL,
    usuario_id   BIGINT,
    exitoso      BOOLEAN      NOT NULL,
    motivo_fallo VARCHAR(150),
    ip_origen    VARCHAR(45),
    user_agent   VARCHAR(300),
    fecha        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_login_username ON dayo.tb_h_login(username);
CREATE INDEX idx_login_fecha ON dayo.tb_h_login(fecha DESC);

CREATE TABLE IF NOT EXISTS dayo.tb_h_auditoria (
    id          BIGSERIAL PRIMARY KEY,
    usuario     VARCHAR(50)  NOT NULL,
    accion      VARCHAR(50)  NOT NULL,
    entidad     VARCHAR(80)  NOT NULL,
    entidad_id  VARCHAR(80),
    descripcion VARCHAR(500),
    datos_antes TEXT,
    datos_despues TEXT,
    ip_origen   VARCHAR(45),
    fecha       TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_auditoria_usuario ON dayo.tb_h_auditoria(usuario);
CREATE INDEX idx_auditoria_entidad ON dayo.tb_h_auditoria(entidad, entidad_id);
CREATE INDEX idx_auditoria_fecha ON dayo.tb_h_auditoria(fecha DESC);

CREATE TABLE IF NOT EXISTS dayo.tb_m_token_recuperacion (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT       NOT NULL REFERENCES dayo.tb_m_usuario(id) ON DELETE CASCADE,
    token       VARCHAR(100) NOT NULL UNIQUE,
    expira      TIMESTAMPTZ  NOT NULL,
    usado       BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_token_recuperacion_token ON dayo.tb_m_token_recuperacion(token);

-- ============================================
-- DATOS SEMILLA
-- ============================================
INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('USUARIO_VER',         'Ver usuarios',         'SEGURIDAD', 'Listar y consultar usuarios'),
    ('USUARIO_CREAR',       'Crear usuarios',       'SEGURIDAD', 'Crear nuevos usuarios'),
    ('USUARIO_EDITAR',      'Editar usuarios',      'SEGURIDAD', 'Modificar datos de usuarios'),
    ('USUARIO_ELIMINAR',    'Eliminar usuarios',    'SEGURIDAD', 'Eliminar usuarios'),
    ('USUARIO_BLOQUEAR',    'Bloquear usuarios',    'SEGURIDAD', 'Bloquear o desbloquear usuarios'),
    ('ROL_VER',             'Ver roles',            'SEGURIDAD', 'Listar y consultar roles'),
    ('ROL_GESTIONAR',       'Gestionar roles',      'SEGURIDAD', 'Crear, editar, eliminar roles y asignar permisos'),
    ('PERMISO_VER',         'Ver permisos',         'SEGURIDAD', 'Listar permisos disponibles'),
    ('AUDITORIA_VER',       'Ver auditoria',        'SEGURIDAD', 'Consultar bitacora de cambios y logins'),
    ('CONFIG_EMPRESA',      'Configurar empresa',   'CONFIGURACION', 'Modificar datos de la empresa'),
    ('CONFIG_SUCURSAL',     'Gestionar sucursales', 'CONFIGURACION', 'CRUD de sucursales'),
    ('CONFIG_BODEGA',       'Gestionar bodegas',    'CONFIGURACION', 'CRUD de bodegas'),
    ('PRODUCTO_VER',        'Ver productos',        'PRODUCTOS', 'Listar y consultar productos'),
    ('PRODUCTO_GESTIONAR',  'Gestionar productos',  'PRODUCTOS', 'Crear, editar, eliminar productos'),
    ('INVENTARIO_VER',      'Ver inventario',       'INVENTARIO', 'Consultar stock y kardex'),
    ('INVENTARIO_AJUSTAR',  'Ajustar inventario',   'INVENTARIO', 'Realizar ajustes y transferencias'),
    ('COMPRA_VER',          'Ver compras',          'COMPRAS', 'Listar compras'),
    ('COMPRA_REGISTRAR',    'Registrar compras',    'COMPRAS', 'Crear facturas de compra'),
    ('VENTA_VER',           'Ver ventas',           'VENTAS', 'Listar ventas'),
    ('VENTA_FACTURAR',      'Facturar ventas',      'VENTAS', 'Emitir facturas'),
    ('VENTA_ANULAR',        'Anular ventas',        'VENTAS', 'Anular o emitir notas de credito'),
    ('CAJA_ABRIR',          'Abrir caja',           'CAJA', 'Apertura de caja'),
    ('CAJA_CERRAR',         'Cerrar caja',          'CAJA', 'Cierre y arqueo de caja'),
    ('REPORTE_VER',         'Ver reportes',         'REPORTES', 'Acceso a reportes'),
    ('DASHBOARD_VER',       'Ver dashboard',        'DASHBOARD', 'Acceso al dashboard gerencial')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_m_rol (codigo, nombre, descripcion, es_sistema) VALUES
    ('SUPER_ADMIN', 'Super Administrador', 'Control total del sistema. No se puede eliminar.', TRUE),
    ('ADMIN',       'Administrador',       'Gestion general del ERP', FALSE),
    ('VENDEDOR',    'Vendedor',            'Personal de ventas y facturacion', FALSE),
    ('CAJERO',      'Cajero',              'Apertura y cierre de caja, cobros', FALSE),
    ('CONTADOR',    'Contador',            'Acceso a contabilidad y reportes financieros', FALSE),
    ('BODEGUERO',   'Bodeguero',           'Gestion de inventario y movimientos', FALSE)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
ON CONFLICT DO NOTHING;

-- Usuario admin / password: Admin2024!
INSERT INTO dayo.tb_m_usuario (
    username, password_hash, email, nombres, apellidos,
    activo, bloqueado, debe_cambiar_password, creado_por
) VALUES (
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'admin@dayoerp.local',
    'Administrador', 'Sistema',
    TRUE, FALSE, TRUE, 'SISTEMA'
) ON CONFLICT (username) DO NOTHING;

INSERT INTO dayo.tb_r_usuario_rol (usuario_id, rol_id, asignado_por)
SELECT u.id, r.id, 'SISTEMA'
FROM dayo.tb_m_usuario u, dayo.tb_m_rol r
WHERE u.username = 'admin' AND r.codigo = 'SUPER_ADMIN'
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 1' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.2.0' WHERE clave = 'app.version';
