-- ============================================
-- DAYO ERP - Fase 7: Facturacion Electronica Ecuador
-- Version: V8
-- ============================================

-- ============================================
-- COMPROBANTE ELECTRONICO
-- Tabla unificada para todos los tipos: factura, NC, ND, GR, retencion
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_comprobante_electronico (
    id                          BIGSERIAL PRIMARY KEY,

    -- Tipo y referencia al documento origen del ERP
    tipo_comprobante            VARCHAR(20)   NOT NULL,
    documento_tipo              VARCHAR(20)   NOT NULL,
    documento_id                BIGINT        NOT NULL,
    documento_numero            VARCHAR(50)   NOT NULL,

    -- Identificacion del comprobante
    establecimiento             VARCHAR(3)    NOT NULL,
    punto_emision               VARCHAR(3)    NOT NULL,
    secuencial                  VARCHAR(9)    NOT NULL,
    numero_completo             VARCHAR(20)   NOT NULL,
    clave_acceso                VARCHAR(49)   NOT NULL UNIQUE,

    -- Ambiente y emision
    ambiente                    VARCHAR(2)    NOT NULL,
    tipo_emision                VARCHAR(1)    NOT NULL DEFAULT '1',
    ruc_emisor                  VARCHAR(13)   NOT NULL,
    razon_social_emisor         VARCHAR(300)  NOT NULL,
    nombre_comercial            VARCHAR(300),
    direccion_matriz            VARCHAR(300),
    direccion_establecimiento   VARCHAR(300),
    obligado_contabilidad       VARCHAR(2)    DEFAULT 'NO',
    contribuyente_especial      VARCHAR(13),

    -- Receptor
    tipo_identificacion_receptor VARCHAR(2),
    identificacion_receptor      VARCHAR(20),
    razon_social_receptor        VARCHAR(300),
    direccion_receptor           VARCHAR(300),
    email_receptor               VARCHAR(150),

    -- Fechas
    fecha_emision               DATE          NOT NULL,

    -- Totales
    total_sin_impuestos         NUMERIC(14,2) NOT NULL,
    total_descuento             NUMERIC(14,2) NOT NULL DEFAULT 0,
    valor_iva                   NUMERIC(14,2) NOT NULL DEFAULT 0,
    valor_ice                   NUMERIC(14,2) NOT NULL DEFAULT 0,
    importe_total               NUMERIC(14,2) NOT NULL,

    -- XML y respuesta SRI
    xml_generado                TEXT,
    xml_firmado                 TEXT,
    xml_autorizado              TEXT,
    numero_autorizacion         VARCHAR(49),
    fecha_autorizacion          TIMESTAMPTZ,

    -- Estado del flujo
    estado                      VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR',
    motivo_rechazo              VARCHAR(1000),
    intentos_envio              INTEGER       NOT NULL DEFAULT 0,
    fecha_ultimo_intento        TIMESTAMPTZ,

    -- Email
    email_enviado               BOOLEAN       NOT NULL DEFAULT FALSE,
    fecha_email                 TIMESTAMPTZ,

    -- Auditoria
    fecha_creacion              TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id                  BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_comprobante_documento ON dayo.tb_m_comprobante_electronico(documento_tipo, documento_id);
CREATE INDEX idx_comprobante_estado ON dayo.tb_m_comprobante_electronico(estado);
CREATE INDEX idx_comprobante_fecha ON dayo.tb_m_comprobante_electronico(fecha_emision);
CREATE UNIQUE INDEX idx_comprobante_clave ON dayo.tb_m_comprobante_electronico(clave_acceso);

COMMENT ON COLUMN dayo.tb_m_comprobante_electronico.tipo_comprobante IS 'FACTURA, NOTA_CREDITO, NOTA_DEBITO, GUIA_REMISION, RETENCION, LIQUIDACION';
COMMENT ON COLUMN dayo.tb_m_comprobante_electronico.estado IS 'BORRADOR, GENERADO, FIRMADO, ENVIADO, RECIBIDO, AUTORIZADO, NO_AUTORIZADO, DEVUELTO, ANULADO, ERROR';
COMMENT ON COLUMN dayo.tb_m_comprobante_electronico.ambiente IS '1=PRUEBAS, 2=PRODUCCION';
COMMENT ON COLUMN dayo.tb_m_comprobante_electronico.tipo_emision IS '1=NORMAL, 2=CONTINGENCIA';

-- ============================================
-- HISTORIAL DE RESPUESTAS DEL SRI
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_h_respuesta_sri (
    id                          BIGSERIAL PRIMARY KEY,
    comprobante_id              BIGINT        NOT NULL REFERENCES dayo.tb_m_comprobante_electronico(id),
    operacion                   VARCHAR(30)   NOT NULL,
    estado_respuesta            VARCHAR(50),
    mensaje                     TEXT,
    detalle_xml                 TEXT,
    fecha                       TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_resp_sri_comprobante ON dayo.tb_h_respuesta_sri(comprobante_id);

COMMENT ON COLUMN dayo.tb_h_respuesta_sri.operacion IS 'RECEPCION, AUTORIZACION';

-- ============================================
-- CERTIFICADO DIGITAL (configuracion)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_certificado_digital (
    id                  BIGSERIAL PRIMARY KEY,
    empresa_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_empresa(id) UNIQUE,
    nombre_archivo      VARCHAR(200),
    contenido_p12       BYTEA,
    password_cifrado    VARCHAR(500),
    razon_social        VARCHAR(200),
    serial              VARCHAR(50),
    fecha_emision       DATE,
    fecha_expiracion    DATE,
    activo              BOOLEAN       NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- SECUENCIALES DE COMPROBANTES
-- La tabla tb_m_secuencial ya existe desde Fase 2 (V3__configuracion_ecuador.sql)
-- Solo nos aseguramos de tener secuenciales por defecto en ambiente PRUEBAS
-- ============================================

INSERT INTO dayo.tb_m_secuencial
    (empresa_id, establecimiento, punto_emision, tipo_comprobante, ambiente, secuencia_actual)
SELECT e.id, '001', '001', tc, '1', 0
FROM dayo.tb_m_empresa e,
     (VALUES ('FACTURA'), ('NOTA_CREDITO'), ('NOTA_DEBITO'),
             ('GUIA_REMISION'), ('RETENCION'), ('LIQUIDACION')) AS t(tc)
ON CONFLICT DO NOTHING;

-- ============================================
-- PARAMETROS NUEVOS
-- ============================================

INSERT INTO dayo.tb_m_parametro (clave, valor, descripcion, tipo_dato, grupo, editable) VALUES
    ('sri.ambiente_default',          '1',
     'Ambiente SRI por defecto: 1=PRUEBAS, 2=PRODUCCION', 'STRING', 'SRI', true),
    ('sri.url_recepcion_pruebas',     'https://celcer.sri.gob.ec/comprobantes-electronicos-ws/RecepcionComprobantesOffline?wsdl',
     'URL del servicio de recepcion en PRUEBAS', 'STRING', 'SRI', true),
    ('sri.url_autorizacion_pruebas',  'https://celcer.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline?wsdl',
     'URL del servicio de autorizacion en PRUEBAS', 'STRING', 'SRI', true),
    ('sri.url_recepcion_produccion',  'https://cel.sri.gob.ec/comprobantes-electronicos-ws/RecepcionComprobantesOffline?wsdl',
     'URL del servicio de recepcion en PRODUCCION', 'STRING', 'SRI', true),
    ('sri.url_autorizacion_produccion','https://cel.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline?wsdl',
     'URL del servicio de autorizacion en PRODUCCION', 'STRING', 'SRI', true),
    ('sri.modo_simulacion',           'true',
     'Si true, simula respuestas del SRI sin enviar realmente (para desarrollo)', 'BOOLEAN', 'SRI', true),
    ('sri.reintentos_max',            '3',
     'Numero maximo de reintentos al enviar al SRI', 'INTEGER', 'SRI', true),
    ('sri.envio_email_automatico',    'true',
     'Enviar comprobante autorizado al cliente por email automaticamente', 'BOOLEAN', 'SRI', true)
ON CONFLICT (clave) DO NOTHING;

-- ============================================
-- PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('FACTURACION_VER',         'Ver comprobantes electronicos',  'FACTURACION', 'Consultar comprobantes y su estado'),
    ('FACTURACION_EMITIR',      'Emitir comprobantes',             'FACTURACION', 'Generar, firmar y enviar al SRI'),
    ('FACTURACION_REENVIAR',    'Reenviar comprobantes',           'FACTURACION', 'Reintentar envio de comprobantes con error'),
    ('CERTIFICADO_GESTIONAR',   'Gestionar certificado digital',   'FACTURACION', 'Cargar y administrar certificado .p12')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('FACTURACION_VER', 'FACTURACION_EMITIR', 'FACTURACION_REENVIAR', 'CERTIFICADO_GESTIONAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 7' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.8.0' WHERE clave = 'app.version';
