-- ============================================
-- DAYO ERP - Fase 3: Maestros
-- Version: V4
-- ============================================

-- ====================
-- PERSONAS (base comun para clientes, proveedores, empleados)
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_persona (
    id                      BIGSERIAL PRIMARY KEY,
    tipo_identificacion     VARCHAR(2)   NOT NULL REFERENCES dayo.tb_m_tipo_identificacion(codigo),
    identificacion          VARCHAR(20)  NOT NULL,
    razon_social            VARCHAR(300) NOT NULL,
    nombre_comercial        VARCHAR(300),
    email                   VARCHAR(150),
    telefono                VARCHAR(50),
    celular                 VARCHAR(50),
    direccion               VARCHAR(300),
    ciudad                  VARCHAR(100),
    provincia               VARCHAR(100),
    activo                  BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion      TIMESTAMPTZ,
    UNIQUE (tipo_identificacion, identificacion)
);

CREATE INDEX idx_persona_identificacion ON dayo.tb_m_persona(identificacion);
CREATE INDEX idx_persona_razon_social ON dayo.tb_m_persona(LOWER(razon_social));

-- ====================
-- CLIENTES
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cliente (
    id                      BIGSERIAL PRIMARY KEY,
    persona_id              BIGINT       NOT NULL UNIQUE REFERENCES dayo.tb_m_persona(id),
    tipo_cliente            VARCHAR(20)  NOT NULL DEFAULT 'FINAL',
    limite_credito          NUMERIC(14,2) NOT NULL DEFAULT 0,
    dias_credito            INTEGER      NOT NULL DEFAULT 0,
    descuento_defecto       NUMERIC(5,2) NOT NULL DEFAULT 0,
    vendedor_id             BIGINT,
    observaciones           VARCHAR(500),
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON COLUMN dayo.tb_m_cliente.tipo_cliente IS 'FINAL, MAYORISTA, ESPECIAL';

-- ====================
-- PROVEEDORES
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_proveedor (
    id                      BIGSERIAL PRIMARY KEY,
    persona_id              BIGINT       NOT NULL UNIQUE REFERENCES dayo.tb_m_persona(id),
    contacto_comercial      VARCHAR(200),
    telefono_contacto       VARCHAR(50),
    email_contacto          VARCHAR(150),
    plazo_pago_dias         INTEGER      NOT NULL DEFAULT 0,
    cuenta_contable         VARCHAR(20),
    observaciones           VARCHAR(500),
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ====================
-- VENDEDORES
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_vendedor (
    id                      BIGSERIAL PRIMARY KEY,
    persona_id              BIGINT       NOT NULL UNIQUE REFERENCES dayo.tb_m_persona(id),
    codigo                  VARCHAR(20)  NOT NULL UNIQUE,
    sucursal_id             BIGINT       REFERENCES dayo.tb_m_sucursal(id),
    porcentaje_comision     NUMERIC(5,2) NOT NULL DEFAULT 0,
    meta_mensual            NUMERIC(14,2) NOT NULL DEFAULT 0,
    activo                  BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (porcentaje_comision >= 0 AND porcentaje_comision <= 100)
);

-- FK desde cliente a vendedor (se agrega despues de crear vendedor)
ALTER TABLE dayo.tb_m_cliente
    ADD CONSTRAINT fk_cliente_vendedor FOREIGN KEY (vendedor_id) REFERENCES dayo.tb_m_vendedor(id);

-- ====================
-- MAESTROS DE PRODUCTO
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_marca_producto (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL UNIQUE,
    descripcion     VARCHAR(300),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_categoria_producto (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    padre_id        BIGINT REFERENCES dayo.tb_m_categoria_producto(id),
    descripcion     VARCHAR(300),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (nombre, padre_id)
);

CREATE INDEX idx_categoria_padre ON dayo.tb_m_categoria_producto(padre_id);

CREATE TABLE IF NOT EXISTS dayo.tb_m_unidad_medida (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(10)  NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    permite_decimales BOOLEAN    NOT NULL DEFAULT FALSE,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ====================
-- PRODUCTOS
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_producto (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(50)  NOT NULL UNIQUE,
    codigo_barras           VARCHAR(50),
    codigo_fabricante       VARCHAR(50),
    nombre                  VARCHAR(300) NOT NULL,
    descripcion             VARCHAR(1000),
    marca_id                BIGINT       REFERENCES dayo.tb_m_marca_producto(id),
    categoria_id            BIGINT       REFERENCES dayo.tb_m_categoria_producto(id),
    unidad_medida_id        BIGINT       NOT NULL REFERENCES dayo.tb_m_unidad_medida(id),
    costo_promedio          NUMERIC(14,4) NOT NULL DEFAULT 0,
    costo_ultima_compra     NUMERIC(14,4) NOT NULL DEFAULT 0,
    precio_minorista        NUMERIC(14,4) NOT NULL DEFAULT 0,
    precio_mayorista        NUMERIC(14,4) NOT NULL DEFAULT 0,
    precio_especial         NUMERIC(14,4) NOT NULL DEFAULT 0,
    iva_tarifa_id           BIGINT       REFERENCES dayo.tb_m_tarifa_impuesto(id),
    ice_tarifa_id           BIGINT       REFERENCES dayo.tb_m_tarifa_impuesto(id),
    irbpnr_tarifa_id        BIGINT       REFERENCES dayo.tb_m_tarifa_impuesto(id),
    stock_minimo            NUMERIC(14,4) NOT NULL DEFAULT 0,
    stock_maximo            NUMERIC(14,4) NOT NULL DEFAULT 0,
    controla_stock          BOOLEAN      NOT NULL DEFAULT TRUE,
    permite_decimales       BOOLEAN      NOT NULL DEFAULT FALSE,
    imagen_path             VARCHAR(300),
    observaciones           VARCHAR(1000),
    activo                  BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion      TIMESTAMPTZ,
    creado_por              VARCHAR(50)
);

CREATE INDEX idx_producto_codigo ON dayo.tb_m_producto(codigo);
CREATE INDEX idx_producto_codigo_barras ON dayo.tb_m_producto(codigo_barras);
CREATE INDEX idx_producto_nombre ON dayo.tb_m_producto(LOWER(nombre));
CREATE INDEX idx_producto_marca ON dayo.tb_m_producto(marca_id);
CREATE INDEX idx_producto_categoria ON dayo.tb_m_producto(categoria_id);

-- Codigos alternos del producto (OEM, fabricante, etc.)
CREATE TABLE IF NOT EXISTS dayo.tb_m_codigo_alterno (
    id              BIGSERIAL PRIMARY KEY,
    producto_id     BIGINT       NOT NULL REFERENCES dayo.tb_m_producto(id) ON DELETE CASCADE,
    tipo            VARCHAR(20)  NOT NULL,
    codigo          VARCHAR(80)  NOT NULL,
    descripcion     VARCHAR(200),
    UNIQUE (producto_id, tipo, codigo)
);

CREATE INDEX idx_codigo_alterno_codigo ON dayo.tb_m_codigo_alterno(codigo);
COMMENT ON COLUMN dayo.tb_m_codigo_alterno.tipo IS 'OEM, FABRICANTE, ANTIGUO, PROVEEDOR';

-- Productos equivalentes / sustitutos
CREATE TABLE IF NOT EXISTS dayo.tb_r_producto_equivalente (
    producto_id         BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id) ON DELETE CASCADE,
    equivalente_id      BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id) ON DELETE CASCADE,
    observaciones       VARCHAR(300),
    PRIMARY KEY (producto_id, equivalente_id),
    CHECK (producto_id <> equivalente_id)
);

-- ====================
-- COMPATIBILIDAD VEHICULAR
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_marca_vehiculo (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL UNIQUE,
    pais_origen     VARCHAR(80),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_modelo_vehiculo (
    id              BIGSERIAL PRIMARY KEY,
    marca_id        BIGINT       NOT NULL REFERENCES dayo.tb_m_marca_vehiculo(id),
    nombre          VARCHAR(100) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (marca_id, nombre)
);

CREATE INDEX idx_modelo_marca ON dayo.tb_m_modelo_vehiculo(marca_id);

CREATE TABLE IF NOT EXISTS dayo.tb_r_producto_vehiculo (
    id              BIGSERIAL PRIMARY KEY,
    producto_id     BIGINT       NOT NULL REFERENCES dayo.tb_m_producto(id) ON DELETE CASCADE,
    modelo_id       BIGINT       NOT NULL REFERENCES dayo.tb_m_modelo_vehiculo(id),
    anio_desde      INTEGER,
    anio_hasta      INTEGER,
    observaciones   VARCHAR(300),
    UNIQUE (producto_id, modelo_id, anio_desde, anio_hasta),
    CHECK (anio_desde IS NULL OR anio_hasta IS NULL OR anio_desde <= anio_hasta)
);

CREATE INDEX idx_compat_producto ON dayo.tb_r_producto_vehiculo(producto_id);
CREATE INDEX idx_compat_modelo ON dayo.tb_r_producto_vehiculo(modelo_id);

-- ============================================
-- DATOS SEMILLA
-- ============================================

-- Unidades de medida basicas
INSERT INTO dayo.tb_m_unidad_medida (codigo, nombre, permite_decimales) VALUES
    ('UND',  'Unidad',      FALSE),
    ('CAJ',  'Caja',        FALSE),
    ('PAR',  'Par',         FALSE),
    ('JGO',  'Juego',       FALSE),
    ('LT',   'Litro',       TRUE),
    ('GAL',  'Galon',       TRUE),
    ('ML',   'Mililitro',   TRUE),
    ('KG',   'Kilogramo',   TRUE),
    ('GR',   'Gramo',       TRUE),
    ('MT',   'Metro',       TRUE),
    ('SRV',  'Servicio',    FALSE)
ON CONFLICT (codigo) DO NOTHING;

-- Marcas de productos comunes en repuestos
INSERT INTO dayo.tb_m_marca_producto (nombre, descripcion) VALUES
    ('Bosch',         'Componentes electricos y de inyeccion'),
    ('NGK',           'Bujias y cables'),
    ('Denso',         'Componentes electricos y AC'),
    ('Mann Filter',   'Filtros'),
    ('Mahle',         'Filtros y pistones'),
    ('Brembo',        'Frenos'),
    ('Gates',         'Bandas y mangueras'),
    ('SKF',           'Rodamientos'),
    ('Valeo',         'Embragues, alternadores, AC'),
    ('Generico',      'Productos sin marca especifica')
ON CONFLICT (nombre) DO NOTHING;

-- Categorias raiz para repuestos
INSERT INTO dayo.tb_m_categoria_producto (nombre, padre_id, descripcion) VALUES
    ('Motor',           NULL, 'Componentes del motor'),
    ('Frenos',          NULL, 'Sistema de frenos'),
    ('Suspension',      NULL, 'Sistema de suspension'),
    ('Transmision',     NULL, 'Caja de cambios y embrague'),
    ('Electrico',       NULL, 'Sistema electrico'),
    ('Filtros',         NULL, 'Filtros varios'),
    ('Lubricantes',     NULL, 'Aceites y lubricantes'),
    ('Carroceria',      NULL, 'Componentes de carroceria'),
    ('Accesorios',      NULL, 'Accesorios del vehiculo'),
    ('Servicios',       NULL, 'Servicios de taller')
ON CONFLICT DO NOTHING;

-- Marcas de vehiculos comunes en Ecuador
INSERT INTO dayo.tb_m_marca_vehiculo (nombre, pais_origen) VALUES
    ('Chevrolet',     'Estados Unidos'),
    ('Toyota',        'Japon'),
    ('Hyundai',       'Corea del Sur'),
    ('Kia',           'Corea del Sur'),
    ('Nissan',        'Japon'),
    ('Mazda',         'Japon'),
    ('Suzuki',        'Japon'),
    ('Ford',          'Estados Unidos'),
    ('Renault',       'Francia'),
    ('Volkswagen',    'Alemania'),
    ('Mitsubishi',    'Japon'),
    ('Honda',         'Japon'),
    ('Great Wall',    'China'),
    ('Chery',         'China'),
    ('JAC',           'China')
ON CONFLICT (nombre) DO NOTHING;

-- ============================================
-- PERMISOS NUEVOS DE LA FASE 3
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('CLIENTE_VER',                'Ver clientes',              'MAESTROS', 'Consultar clientes'),
    ('CLIENTE_GESTIONAR',          'Gestionar clientes',        'MAESTROS', 'CRUD de clientes'),
    ('PROVEEDOR_VER',              'Ver proveedores',           'MAESTROS', 'Consultar proveedores'),
    ('PROVEEDOR_GESTIONAR',        'Gestionar proveedores',     'MAESTROS', 'CRUD de proveedores'),
    ('VENDEDOR_VER',               'Ver vendedores',            'MAESTROS', 'Consultar vendedores'),
    ('VENDEDOR_GESTIONAR',         'Gestionar vendedores',      'MAESTROS', 'CRUD de vendedores'),
    ('PRODUCTO_VER',               'Ver productos',             'MAESTROS', 'Consultar catalogo de productos'),
    ('PRODUCTO_GESTIONAR',         'Gestionar productos',       'MAESTROS', 'CRUD de productos'),
    ('MAESTRO_PRODUCTO_GESTIONAR', 'Gestionar maestros de producto', 'MAESTROS', 'Marcas, categorias, unidades'),
    ('VEHICULO_GESTIONAR',         'Gestionar catalogo vehicular',   'MAESTROS', 'Marcas y modelos de vehiculos')
ON CONFLICT (codigo) DO NOTHING;

-- Asignar a SUPER_ADMIN
INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('CLIENTE_VER', 'CLIENTE_GESTIONAR', 'PROVEEDOR_VER', 'PROVEEDOR_GESTIONAR',
                   'VENDEDOR_VER', 'VENDEDOR_GESTIONAR', 'PRODUCTO_VER', 'PRODUCTO_GESTIONAR',
                   'MAESTRO_PRODUCTO_GESTIONAR', 'VEHICULO_GESTIONAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 3' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.4.0' WHERE clave = 'app.version';
