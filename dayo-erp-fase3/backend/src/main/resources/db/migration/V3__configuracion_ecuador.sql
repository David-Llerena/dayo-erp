-- ============================================
-- DAYO ERP - Fase 2: Configuracion Ecuador
-- Version: V3
-- ============================================

-- ====================
-- CATALOGOS SRI
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_tipo_comprobante (
    codigo      VARCHAR(2)   PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    abreviatura VARCHAR(10),
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_tipo_identificacion (
    codigo      VARCHAR(2)   PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    longitud    INTEGER,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_tipo_impuesto (
    codigo      VARCHAR(2)   PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_tarifa_impuesto (
    id              BIGSERIAL PRIMARY KEY,
    tipo_impuesto   VARCHAR(2)    NOT NULL REFERENCES dayo.tb_m_tipo_impuesto(codigo),
    codigo          VARCHAR(10)   NOT NULL,
    nombre          VARCHAR(80)   NOT NULL,
    porcentaje      NUMERIC(5,2)  NOT NULL,
    activo          BOOLEAN       NOT NULL DEFAULT TRUE,
    UNIQUE (tipo_impuesto, codigo)
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_forma_pago (
    codigo      VARCHAR(2)   PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ====================
-- EMPRESA Y ESTRUCTURA
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_empresa (
    id                       BIGSERIAL PRIMARY KEY,
    ruc                      VARCHAR(13)  NOT NULL UNIQUE,
    razon_social             VARCHAR(300) NOT NULL,
    nombre_comercial         VARCHAR(300),
    direccion_matriz         VARCHAR(300) NOT NULL,
    telefono                 VARCHAR(50),
    email                    VARCHAR(150),
    sitio_web                VARCHAR(150),
    obligado_contabilidad    BOOLEAN      NOT NULL DEFAULT FALSE,
    contribuyente_especial   VARCHAR(20),
    agente_retencion         VARCHAR(20),
    regimen_rimpe            BOOLEAN      NOT NULL DEFAULT FALSE,
    logo_path                VARCHAR(300),
    ambiente_sri             VARCHAR(1)   NOT NULL DEFAULT '1',
    tipo_emision             VARCHAR(1)   NOT NULL DEFAULT '1',
    activo                   BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion           TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion       TIMESTAMPTZ
);

COMMENT ON COLUMN dayo.tb_m_empresa.ambiente_sri IS '1=Pruebas, 2=Produccion';
COMMENT ON COLUMN dayo.tb_m_empresa.tipo_emision IS '1=Normal (online), 2=Contingencia';

CREATE TABLE IF NOT EXISTS dayo.tb_m_sucursal (
    id              BIGSERIAL PRIMARY KEY,
    empresa_id      BIGINT       NOT NULL REFERENCES dayo.tb_m_empresa(id),
    codigo          VARCHAR(20)  NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    direccion       VARCHAR(300),
    telefono        VARCHAR(50),
    es_matriz       BOOLEAN      NOT NULL DEFAULT FALSE,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (empresa_id, codigo)
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_bodega (
    id              BIGSERIAL PRIMARY KEY,
    sucursal_id     BIGINT       NOT NULL REFERENCES dayo.tb_m_sucursal(id),
    codigo          VARCHAR(20)  NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    direccion       VARCHAR(300),
    es_principal    BOOLEAN      NOT NULL DEFAULT FALSE,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (sucursal_id, codigo)
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_caja (
    id              BIGSERIAL PRIMARY KEY,
    sucursal_id     BIGINT       NOT NULL REFERENCES dayo.tb_m_sucursal(id),
    codigo          VARCHAR(20)  NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    descripcion     VARCHAR(300),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (sucursal_id, codigo)
);

-- ====================
-- ESTABLECIMIENTOS Y SECUENCIALES SRI
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_establecimiento (
    id              BIGSERIAL PRIMARY KEY,
    empresa_id      BIGINT       NOT NULL REFERENCES dayo.tb_m_empresa(id),
    sucursal_id     BIGINT       REFERENCES dayo.tb_m_sucursal(id),
    codigo          VARCHAR(3)   NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    direccion       VARCHAR(300) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (empresa_id, codigo),
    CHECK (codigo ~ '^[0-9]{3}$')
);

COMMENT ON COLUMN dayo.tb_m_establecimiento.codigo IS 'Codigo SRI 001-999';

CREATE TABLE IF NOT EXISTS dayo.tb_m_punto_emision (
    id                  BIGSERIAL PRIMARY KEY,
    establecimiento_id  BIGINT       NOT NULL REFERENCES dayo.tb_m_establecimiento(id),
    codigo              VARCHAR(3)   NOT NULL,
    descripcion         VARCHAR(150) NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (establecimiento_id, codigo),
    CHECK (codigo ~ '^[0-9]{3}$')
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_secuencial (
    id                  BIGSERIAL PRIMARY KEY,
    empresa_id          BIGINT       NOT NULL REFERENCES dayo.tb_m_empresa(id),
    establecimiento     VARCHAR(3)   NOT NULL,
    punto_emision       VARCHAR(3)   NOT NULL,
    tipo_comprobante    VARCHAR(2)   NOT NULL REFERENCES dayo.tb_m_tipo_comprobante(codigo),
    ambiente            VARCHAR(1)   NOT NULL,
    secuencia_actual    BIGINT       NOT NULL DEFAULT 0,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion  TIMESTAMPTZ,
    UNIQUE (empresa_id, establecimiento, punto_emision, tipo_comprobante, ambiente)
);

CREATE INDEX idx_secuencial_busqueda ON dayo.tb_m_secuencial(empresa_id, establecimiento, punto_emision, tipo_comprobante, ambiente);

COMMENT ON COLUMN dayo.tb_m_secuencial.secuencia_actual IS 'Ultimo secuencial emitido. El siguiente sera secuencia_actual + 1';

-- Historial de cambios manuales de secuenciales (auditable)
CREATE TABLE IF NOT EXISTS dayo.tb_h_secuencial (
    id                  BIGSERIAL PRIMARY KEY,
    secuencial_id       BIGINT       NOT NULL,
    secuencia_anterior  BIGINT       NOT NULL,
    secuencia_nueva     BIGINT       NOT NULL,
    motivo              VARCHAR(300),
    usuario             VARCHAR(50)  NOT NULL,
    fecha               TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ====================
-- FIRMA ELECTRONICA
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_firma_electronica (
    id                  BIGSERIAL PRIMARY KEY,
    empresa_id          BIGINT       NOT NULL REFERENCES dayo.tb_m_empresa(id),
    nombre_firmante     VARCHAR(300) NOT NULL,
    cedula_firmante     VARCHAR(20),
    emisor              VARCHAR(150),
    archivo_cifrado     BYTEA        NOT NULL,
    password_cifrado    VARCHAR(500) NOT NULL,
    fecha_emision       TIMESTAMPTZ,
    fecha_caducidad     TIMESTAMPTZ  NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    creado_por          VARCHAR(50)
);

CREATE INDEX idx_firma_empresa_activo ON dayo.tb_m_firma_electronica(empresa_id, activo);

-- ====================
-- PARAMETROS DEL SISTEMA
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_parametro (
    id              BIGSERIAL PRIMARY KEY,
    clave           VARCHAR(80)  NOT NULL UNIQUE,
    valor           VARCHAR(500),
    descripcion     VARCHAR(300),
    tipo_dato       VARCHAR(20)  NOT NULL DEFAULT 'STRING',
    grupo           VARCHAR(50),
    editable        BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_modificacion TIMESTAMPTZ,
    modificado_por  VARCHAR(50)
);

COMMENT ON COLUMN dayo.tb_m_parametro.tipo_dato IS 'STRING, NUMBER, BOOLEAN, JSON';

-- ============================================
-- DATOS SEMILLA: CATALOGOS SRI
-- ============================================

INSERT INTO dayo.tb_m_tipo_comprobante (codigo, nombre, abreviatura) VALUES
    ('01', 'Factura',                   'FAC'),
    ('03', 'Liquidacion de compra',     'LIQ'),
    ('04', 'Nota de credito',           'NC'),
    ('05', 'Nota de debito',            'ND'),
    ('06', 'Guia de remision',          'GR'),
    ('07', 'Comprobante de retencion',  'RET')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_m_tipo_identificacion (codigo, nombre, longitud) VALUES
    ('04', 'RUC',                       13),
    ('05', 'Cedula',                    10),
    ('06', 'Pasaporte',                 NULL),
    ('07', 'Consumidor final',          NULL),
    ('08', 'Identificacion exterior',   NULL)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_m_tipo_impuesto (codigo, nombre) VALUES
    ('2', 'IVA'),
    ('3', 'ICE'),
    ('5', 'IRBPNR'),
    ('6', 'Renta')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_m_tarifa_impuesto (tipo_impuesto, codigo, nombre, porcentaje) VALUES
    ('2', '0',    'IVA 0%',           0.00),
    ('2', '2',    'IVA 12%',         12.00),
    ('2', '3',    'IVA 14%',         14.00),
    ('2', '4',    'IVA 15%',         15.00),
    ('2', '5',    'IVA 5%',           5.00),
    ('2', '6',    'No objeto de IVA', 0.00),
    ('2', '7',    'Exento de IVA',    0.00),
    ('2', '8',    'IVA diferenciado', 0.00)
ON CONFLICT DO NOTHING;

INSERT INTO dayo.tb_m_forma_pago (codigo, nombre) VALUES
    ('01', 'Sin utilizacion del sistema financiero'),
    ('15', 'Compensacion de deudas'),
    ('16', 'Tarjeta de debito'),
    ('17', 'Dinero electronico'),
    ('18', 'Tarjeta prepago'),
    ('19', 'Tarjeta de credito'),
    ('20', 'Otros con utilizacion del sistema financiero'),
    ('21', 'Endoso de titulos')
ON CONFLICT (codigo) DO NOTHING;

-- ============================================
-- DATOS SEMILLA: PARAMETROS POR DEFECTO
-- ============================================

INSERT INTO dayo.tb_m_parametro (clave, valor, descripcion, tipo_dato, grupo, editable) VALUES
    ('sri.ambiente',                '1',                'Ambiente SRI: 1=Pruebas, 2=Produccion',  'STRING',  'SRI',         TRUE),
    ('sri.url.recepcion.pruebas',   'https://celcer.sri.gob.ec/comprobantes-electronicos-ws/RecepcionComprobantesOffline?wsdl', 'WSDL recepcion pruebas', 'STRING', 'SRI', TRUE),
    ('sri.url.autorizacion.pruebas','https://celcer.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline?wsdl', 'WSDL autorizacion pruebas', 'STRING', 'SRI', TRUE),
    ('sri.url.recepcion.produccion','https://cel.sri.gob.ec/comprobantes-electronicos-ws/RecepcionComprobantesOffline?wsdl', 'WSDL recepcion produccion', 'STRING', 'SRI', TRUE),
    ('sri.url.autorizacion.produccion','https://cel.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline?wsdl', 'WSDL autorizacion produccion', 'STRING', 'SRI', TRUE),
    ('iva.tarifa.defecto',          '4',                'Codigo de tarifa IVA por defecto (4=15%)', 'STRING', 'IMPUESTOS',   TRUE),
    ('iva.porcentaje.defecto',      '15.00',            'Porcentaje IVA actual',                  'NUMBER',  'IMPUESTOS',   TRUE),
    ('email.notificaciones',        'noreply@dayoerp.local', 'Email para notificaciones',         'STRING',  'EMAIL',       TRUE),
    ('factura.dias.vencimiento',    '30',               'Dias de credito por defecto en facturas',  'NUMBER',  'VENTAS',      TRUE),
    ('inventario.permite.negativo', 'false',            'Permitir vender sin stock',                'BOOLEAN', 'INVENTARIO',  TRUE)
ON CONFLICT (clave) DO NOTHING;

-- ============================================
-- PERMISOS NUEVOS DE LA FASE 2
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('EMPRESA_CONFIGURAR',       'Configurar empresa',              'CONFIGURACION', 'Modificar datos fiscales de la empresa'),
    ('SUCURSAL_GESTIONAR',       'Gestionar sucursales',            'CONFIGURACION', 'CRUD de sucursales'),
    ('BODEGA_GESTIONAR',         'Gestionar bodegas',               'CONFIGURACION', 'CRUD de bodegas'),
    ('CAJA_GESTIONAR',           'Gestionar cajas',                 'CONFIGURACION', 'CRUD de cajas'),
    ('ESTABLECIMIENTO_GESTIONAR','Gestionar establecimientos SRI',  'SRI',           'CRUD de establecimientos y puntos de emision'),
    ('SECUENCIAL_VER',           'Ver secuenciales',                'SRI',           'Consultar secuenciales'),
    ('SECUENCIAL_GESTIONAR',     'Gestionar secuenciales',          'SRI',           'Modificar secuenciales (sensible)'),
    ('FIRMA_GESTIONAR',          'Gestionar firma electronica',     'SRI',           'Subir y administrar el certificado .p12'),
    ('PARAMETRO_VER',            'Ver parametros',                  'SISTEMA',       'Consultar parametros del sistema'),
    ('PARAMETRO_GESTIONAR',      'Gestionar parametros',            'SISTEMA',       'Modificar parametros del sistema'),
    ('CATALOGO_VER',             'Ver catalogos',                   'SISTEMA',       'Consultar catalogos SRI')
ON CONFLICT (codigo) DO NOTHING;

-- Asignar todos los permisos nuevos al SUPER_ADMIN
INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('EMPRESA_CONFIGURAR', 'SUCURSAL_GESTIONAR', 'BODEGA_GESTIONAR',
                   'CAJA_GESTIONAR', 'ESTABLECIMIENTO_GESTIONAR', 'SECUENCIAL_VER',
                   'SECUENCIAL_GESTIONAR', 'FIRMA_GESTIONAR', 'PARAMETRO_VER',
                   'PARAMETRO_GESTIONAR', 'CATALOGO_VER')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 2' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.3.0' WHERE clave = 'app.version';
