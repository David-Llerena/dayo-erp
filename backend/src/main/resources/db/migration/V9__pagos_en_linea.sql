-- ============================================
-- DAYO ERP - Fase 8: Pagos en linea
-- Version: V9
-- ============================================

-- ============================================
-- PASARELAS DE PAGO (configuracion)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_pasarela_pago (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(30)   NOT NULL UNIQUE,
    nombre              VARCHAR(150)  NOT NULL,
    proveedor           VARCHAR(30)   NOT NULL,
    activo              BOOLEAN       NOT NULL DEFAULT FALSE,
    ambiente            VARCHAR(15)   NOT NULL DEFAULT 'PRUEBAS',

    api_key             VARCHAR(500),
    api_secret          VARCHAR(500),
    merchant_id         VARCHAR(150),
    webhook_secret      VARCHAR(500),

    url_base_pruebas    VARCHAR(300),
    url_base_produccion VARCHAR(300),

    config_extra        TEXT,

    moneda              VARCHAR(3)    NOT NULL DEFAULT 'USD',
    comision_porcentaje NUMERIC(5,2)  NOT NULL DEFAULT 0,
    comision_fija       NUMERIC(10,2) NOT NULL DEFAULT 0,

    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion  TIMESTAMPTZ
);

CREATE INDEX idx_pasarela_proveedor ON dayo.tb_m_pasarela_pago(proveedor);
CREATE INDEX idx_pasarela_activo ON dayo.tb_m_pasarela_pago(activo);

COMMENT ON COLUMN dayo.tb_m_pasarela_pago.proveedor IS 'PAYPHONE, DATAFAST, KUSHKI, PLACETOPAY, NUVEI, PAYPAL, MANUAL';
COMMENT ON COLUMN dayo.tb_m_pasarela_pago.ambiente IS 'PRUEBAS, PRODUCCION';

-- Pasarelas iniciales (sin credenciales)
INSERT INTO dayo.tb_m_pasarela_pago (codigo, nombre, proveedor, activo, ambiente, moneda, comision_porcentaje) VALUES
    ('PAYPHONE_PRUEBAS', 'PayPhone (Pruebas)', 'PAYPHONE', false, 'PRUEBAS', 'USD', 3.50),
    ('DATAFAST_PRUEBAS', 'Datafast (Pruebas)', 'DATAFAST', false, 'PRUEBAS', 'USD', 4.20),
    ('KUSHKI_PRUEBAS',   'Kushki (Pruebas)',   'KUSHKI',   false, 'PRUEBAS', 'USD', 3.99),
    ('TRANSFERENCIA_MANUAL', 'Transferencia bancaria manual', 'MANUAL', true,  'PRODUCCION', 'USD', 0.00)
ON CONFLICT (codigo) DO NOTHING;

-- ============================================
-- ORDEN DE PAGO
-- Una orden de pago representa una intencion de cobrar X monto a alguien
-- Puede generar un link compartible o un boton embebido
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_orden_pago (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(40)   NOT NULL UNIQUE,
    token_publico       VARCHAR(60)   NOT NULL UNIQUE,

    documento_tipo      VARCHAR(30),
    documento_id        BIGINT,
    documento_numero    VARCHAR(50),

    cliente_id          BIGINT        REFERENCES dayo.tb_m_cliente(id),
    cliente_email       VARCHAR(150),
    cliente_nombre      VARCHAR(300),
    cliente_identif     VARCHAR(20),

    monto               NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    moneda              VARCHAR(3)    NOT NULL DEFAULT 'USD',
    descripcion         VARCHAR(300)  NOT NULL,
    referencia_externa  VARCHAR(100),

    fecha_expiracion    TIMESTAMPTZ,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',

    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_orden_pago_token ON dayo.tb_m_orden_pago(token_publico);
CREATE INDEX idx_orden_pago_doc ON dayo.tb_m_orden_pago(documento_tipo, documento_id);
CREATE INDEX idx_orden_pago_cliente ON dayo.tb_m_orden_pago(cliente_id);
CREATE INDEX idx_orden_pago_estado ON dayo.tb_m_orden_pago(estado);
COMMENT ON COLUMN dayo.tb_m_orden_pago.estado IS 'PENDIENTE, APROBADA, RECHAZADA, EXPIRADA, ANULADA';
COMMENT ON COLUMN dayo.tb_m_orden_pago.documento_tipo IS 'CXC, VENTA, OTRO (sin documento)';

-- ============================================
-- TRANSACCION DE PAGO
-- Cada intento de pago contra una pasarela
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_transaccion_pago (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(40)   NOT NULL UNIQUE,
    orden_pago_id       BIGINT        NOT NULL REFERENCES dayo.tb_m_orden_pago(id),
    pasarela_id         BIGINT        NOT NULL REFERENCES dayo.tb_m_pasarela_pago(id),

    monto               NUMERIC(14,2) NOT NULL,
    moneda              VARCHAR(3)    NOT NULL DEFAULT 'USD',

    referencia_pasarela VARCHAR(150),
    payment_id          VARCHAR(150),
    authorization_code  VARCHAR(60),
    metodo_pago         VARCHAR(40),
    ultimos_4_tarjeta   VARCHAR(4),
    marca_tarjeta       VARCHAR(20),

    estado              VARCHAR(20)   NOT NULL DEFAULT 'INICIADA',
    mensaje_pasarela    VARCHAR(1000),

    request_payload     TEXT,
    response_payload    TEXT,

    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aprobacion    TIMESTAMPTZ,

    -- Resultado de la conciliacion al CxC
    cobro_id            BIGINT        REFERENCES dayo.tb_m_cobro(id),
    conciliada          BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_transaccion_orden ON dayo.tb_m_transaccion_pago(orden_pago_id);
CREATE INDEX idx_transaccion_pasarela ON dayo.tb_m_transaccion_pago(pasarela_id);
CREATE INDEX idx_transaccion_estado ON dayo.tb_m_transaccion_pago(estado);
CREATE INDEX idx_transaccion_payment_id ON dayo.tb_m_transaccion_pago(payment_id);

COMMENT ON COLUMN dayo.tb_m_transaccion_pago.estado IS 'INICIADA, EN_PROCESO, APROBADA, RECHAZADA, REVERSADA, ERROR';

-- ============================================
-- HISTORIAL DE WEBHOOKS RECIBIDOS
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_h_webhook_pago (
    id                      BIGSERIAL PRIMARY KEY,
    pasarela_id             BIGINT        REFERENCES dayo.tb_m_pasarela_pago(id),
    transaccion_id          BIGINT        REFERENCES dayo.tb_m_transaccion_pago(id),

    proveedor               VARCHAR(30)   NOT NULL,
    evento_tipo             VARCHAR(50),

    headers_json            TEXT,
    payload                 TEXT          NOT NULL,
    firma_recibida          VARCHAR(500),
    firma_valida            BOOLEAN       NOT NULL DEFAULT FALSE,

    estado_procesamiento    VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    mensaje_procesamiento   VARCHAR(1000),

    intentos                INTEGER       NOT NULL DEFAULT 0,
    ip_origen               VARCHAR(45),

    fecha_recepcion         TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_procesamiento     TIMESTAMPTZ
);

CREATE INDEX idx_webhook_pasarela ON dayo.tb_h_webhook_pago(pasarela_id);
CREATE INDEX idx_webhook_transaccion ON dayo.tb_h_webhook_pago(transaccion_id);
CREATE INDEX idx_webhook_estado ON dayo.tb_h_webhook_pago(estado_procesamiento);

COMMENT ON COLUMN dayo.tb_h_webhook_pago.estado_procesamiento IS 'PENDIENTE, PROCESADO, ERROR, IGNORADO, FIRMA_INVALIDA';

-- ============================================
-- PARAMETROS NUEVOS
-- ============================================

INSERT INTO dayo.tb_m_parametro (clave, valor, descripcion, tipo_dato, grupo, editable) VALUES
    ('pagos.url_base_publica',
     'http://localhost:5173',
     'URL base publica donde los clientes acceden a los links de pago (debe ser HTTPS en produccion)',
     'STRING', 'PAGOS', true),
    ('pagos.expiracion_horas_default', '72',
     'Horas de vigencia por defecto de un link de pago',
     'INTEGER', 'PAGOS', true),
    ('pagos.modo_simulacion',          'true',
     'Si true, simula respuestas de pasarelas sin conectar realmente',
     'BOOLEAN', 'PAGOS', true),
    ('pagos.email_notificar_aprobado', 'true',
     'Enviar email de confirmacion al cliente cuando un pago es aprobado',
     'BOOLEAN', 'PAGOS', true)
ON CONFLICT (clave) DO NOTHING;

-- ============================================
-- PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('PAGOS_VER',           'Ver pagos en linea',     'PAGOS', 'Consultar ordenes y transacciones'),
    ('PAGOS_GENERAR',       'Generar links de pago',  'PAGOS', 'Crear ordenes de pago para clientes'),
    ('PAGOS_ANULAR',        'Anular ordenes de pago', 'PAGOS', 'Cancelar ordenes pendientes'),
    ('PASARELAS_GESTIONAR', 'Gestionar pasarelas',    'PAGOS', 'Configurar credenciales y activar pasarelas'),
    ('PAGOS_CONCILIAR',     'Conciliar pagos',        'PAGOS', 'Marcar manualmente transacciones como conciliadas')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('PAGOS_VER', 'PAGOS_GENERAR', 'PAGOS_ANULAR', 'PASARELAS_GESTIONAR', 'PAGOS_CONCILIAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 8' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.9.0' WHERE clave = 'app.version';
