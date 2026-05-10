-- ============================================
-- DAYO ERP - Fase 9: Bancos y conciliacion bancaria
-- Version: V10
-- ============================================

-- ============================================
-- BANCO (catalogo)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_banco (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(20)  NOT NULL UNIQUE,
    nombre          VARCHAR(150) NOT NULL,
    swift           VARCHAR(15),
    pais            VARCHAR(2)   NOT NULL DEFAULT 'EC',
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO dayo.tb_m_banco (codigo, nombre, swift) VALUES
    ('PIC', 'Banco Pichincha',           'PICHECEQ'),
    ('GUA', 'Banco Guayaquil',           'GUAYECEG'),
    ('PAC', 'Banco del Pacifico',        'PACIECEG'),
    ('PRD', 'Produbanco',                'PRODECEQ'),
    ('INT', 'Banco Internacional',       'BINTECEQ'),
    ('BOL', 'Banco Bolivariano',         'BOLVECEG'),
    ('AUS', 'Banco del Austro',          'AUSTECEG'),
    ('AMA', 'Banco Amazonas',            NULL),
    ('JEP', 'Cooperativa JEP',           NULL),
    ('CAC', 'Cooperativa CACPECO',       NULL),
    ('OTR', 'Otro',                      NULL)
ON CONFLICT (codigo) DO NOTHING;

-- ============================================
-- CUENTA BANCARIA
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cuenta_bancaria (
    id                  BIGSERIAL PRIMARY KEY,
    empresa_id          BIGINT       NOT NULL REFERENCES dayo.tb_m_empresa(id),
    banco_id            BIGINT       NOT NULL REFERENCES dayo.tb_m_banco(id),
    alias               VARCHAR(100) NOT NULL,
    numero_cuenta       VARCHAR(40)  NOT NULL,
    tipo_cuenta         VARCHAR(20)  NOT NULL,
    titular             VARCHAR(200) NOT NULL,
    moneda              VARCHAR(3)   NOT NULL DEFAULT 'USD',
    saldo_inicial       NUMERIC(14,2) NOT NULL DEFAULT 0,
    saldo_actual        NUMERIC(14,2) NOT NULL DEFAULT 0,
    saldo_conciliado    NUMERIC(14,2) NOT NULL DEFAULT 0,
    fecha_apertura      DATE,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    observacion         VARCHAR(500),
    fecha_creacion      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (empresa_id, banco_id, numero_cuenta)
);

CREATE INDEX idx_cuenta_banco ON dayo.tb_m_cuenta_bancaria(banco_id);
CREATE INDEX idx_cuenta_activo ON dayo.tb_m_cuenta_bancaria(activo);

COMMENT ON COLUMN dayo.tb_m_cuenta_bancaria.tipo_cuenta IS 'CORRIENTE, AHORROS, INVERSION';
COMMENT ON COLUMN dayo.tb_m_cuenta_bancaria.saldo_actual IS 'Saldo segun los movimientos del ERP (puede no estar conciliado)';
COMMENT ON COLUMN dayo.tb_m_cuenta_bancaria.saldo_conciliado IS 'Saldo segun ultima conciliacion bancaria';

-- ============================================
-- MOVIMIENTO BANCARIO
-- Cualquier transaccion sobre la cuenta: deposito, retiro, transferencia, comision, etc.
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_movimiento_bancario (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(30)   NOT NULL UNIQUE,
    cuenta_bancaria_id  BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_bancaria(id),
    fecha               DATE          NOT NULL,
    tipo                VARCHAR(30)   NOT NULL,
    monto               NUMERIC(14,2) NOT NULL,
    saldo_despues       NUMERIC(14,2) NOT NULL,
    descripcion         VARCHAR(300)  NOT NULL,
    referencia          VARCHAR(100),
    documento_tipo      VARCHAR(30),
    documento_id        BIGINT,
    documento_numero    VARCHAR(50),
    cobro_id            BIGINT        REFERENCES dayo.tb_m_cobro(id),
    pago_id             BIGINT        REFERENCES dayo.tb_m_pago(id),
    transaccion_pago_id BIGINT        REFERENCES dayo.tb_m_transaccion_pago(id),
    transferencia_id    BIGINT,
    conciliado          BOOLEAN       NOT NULL DEFAULT FALSE,
    conciliacion_id     BIGINT,
    observacion         VARCHAR(500),
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_movbco_cuenta ON dayo.tb_m_movimiento_bancario(cuenta_bancaria_id);
CREATE INDEX idx_movbco_fecha ON dayo.tb_m_movimiento_bancario(fecha);
CREATE INDEX idx_movbco_tipo ON dayo.tb_m_movimiento_bancario(tipo);
CREATE INDEX idx_movbco_conciliado ON dayo.tb_m_movimiento_bancario(conciliado);
CREATE INDEX idx_movbco_doc ON dayo.tb_m_movimiento_bancario(documento_tipo, documento_id);

COMMENT ON COLUMN dayo.tb_m_movimiento_bancario.tipo IS 'DEPOSITO, RETIRO, TRANSF_ENVIADA, TRANSF_RECIBIDA, PAGO_PROVEEDOR, COBRO_CLIENTE, COMISION, INTERES, CHEQUE_EMITIDO, CHEQUE_DEPOSITADO, AJUSTE_POS, AJUSTE_NEG, OTRO';

-- ============================================
-- TRANSFERENCIA ENTRE CUENTAS
-- Una transferencia genera DOS movimientos enlazados (envio + recepcion)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_transferencia_bancaria (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(30)   NOT NULL UNIQUE,
    cuenta_origen_id        BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_bancaria(id),
    cuenta_destino_id       BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_bancaria(id),
    fecha                   DATE          NOT NULL,
    monto                   NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    referencia              VARCHAR(100),
    descripcion             VARCHAR(300)  NOT NULL,
    movimiento_envio_id     BIGINT        REFERENCES dayo.tb_m_movimiento_bancario(id),
    movimiento_recepcion_id BIGINT        REFERENCES dayo.tb_m_movimiento_bancario(id),
    usuario_id              BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id),
    fecha_creacion          TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (cuenta_origen_id <> cuenta_destino_id)
);

CREATE INDEX idx_transf_origen ON dayo.tb_m_transferencia_bancaria(cuenta_origen_id);
CREATE INDEX idx_transf_destino ON dayo.tb_m_transferencia_bancaria(cuenta_destino_id);

-- ============================================
-- CONCILIACION BANCARIA
-- Una conciliacion compara movimientos del ERP contra extracto del banco en un periodo
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_conciliacion_bancaria (
    id                          BIGSERIAL PRIMARY KEY,
    codigo                      VARCHAR(30)   NOT NULL UNIQUE,
    cuenta_bancaria_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_bancaria(id),
    fecha_inicio                DATE          NOT NULL,
    fecha_fin                   DATE          NOT NULL,
    saldo_inicial_extracto      NUMERIC(14,2) NOT NULL,
    saldo_final_extracto        NUMERIC(14,2) NOT NULL,
    saldo_inicial_erp           NUMERIC(14,2) NOT NULL,
    saldo_final_erp             NUMERIC(14,2) NOT NULL,
    diferencia                  NUMERIC(14,2) NOT NULL DEFAULT 0,
    movimientos_conciliados     INTEGER       NOT NULL DEFAULT 0,
    estado                      VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR',
    observacion                 VARCHAR(1000),
    fecha_cierre                TIMESTAMPTZ,
    fecha_creacion              TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id                  BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id),
    CHECK (fecha_fin >= fecha_inicio)
);

CREATE INDEX idx_conc_cuenta ON dayo.tb_m_conciliacion_bancaria(cuenta_bancaria_id);
CREATE INDEX idx_conc_estado ON dayo.tb_m_conciliacion_bancaria(estado);

COMMENT ON COLUMN dayo.tb_m_conciliacion_bancaria.estado IS 'BORRADOR, EN_PROGRESO, CERRADA, ANULADA';

-- Foreign key tardia para movimiento.conciliacion_id
ALTER TABLE dayo.tb_m_movimiento_bancario
    ADD CONSTRAINT fk_movbco_conciliacion
    FOREIGN KEY (conciliacion_id) REFERENCES dayo.tb_m_conciliacion_bancaria(id);

ALTER TABLE dayo.tb_m_movimiento_bancario
    ADD CONSTRAINT fk_movbco_transferencia
    FOREIGN KEY (transferencia_id) REFERENCES dayo.tb_m_transferencia_bancaria(id);

-- ============================================
-- LINEAS DEL EXTRACTO BANCARIO
-- Cada linea del archivo importado del banco antes de matchearse contra movimientos del ERP
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_extracto_linea (
    id                      BIGSERIAL PRIMARY KEY,
    conciliacion_id         BIGINT        NOT NULL REFERENCES dayo.tb_m_conciliacion_bancaria(id),
    fecha                   DATE          NOT NULL,
    descripcion             VARCHAR(500)  NOT NULL,
    referencia              VARCHAR(100),
    monto                   NUMERIC(14,2) NOT NULL,
    tipo                    VARCHAR(15)   NOT NULL,
    movimiento_matched_id   BIGINT        REFERENCES dayo.tb_m_movimiento_bancario(id),
    estado                  VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    observacion             VARCHAR(500),
    fecha_creacion          TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_extracto_conc ON dayo.tb_m_extracto_linea(conciliacion_id);
CREATE INDEX idx_extracto_estado ON dayo.tb_m_extracto_linea(estado);
CREATE INDEX idx_extracto_match ON dayo.tb_m_extracto_linea(movimiento_matched_id);

COMMENT ON COLUMN dayo.tb_m_extracto_linea.tipo IS 'CREDITO (entra), DEBITO (sale)';
COMMENT ON COLUMN dayo.tb_m_extracto_linea.estado IS 'PENDIENTE, MATCHEADO, NO_ENCONTRADO, IGNORADO';

-- ============================================
-- PARAMETROS Y PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_parametro (clave, valor, descripcion, tipo_dato, grupo, editable) VALUES
    ('bancos.tolerancia_match_dias',  '3',
     'Dias de tolerancia para matchear extracto vs movimiento ERP por fecha',
     'INTEGER', 'BANCOS', true),
    ('bancos.tolerancia_match_monto', '0.01',
     'Tolerancia de monto en USD para considerar coincidencia (centavos)',
     'DECIMAL', 'BANCOS', true)
ON CONFLICT (clave) DO NOTHING;

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('BANCO_VER',           'Ver bancos y cuentas',         'BANCOS', 'Consultar cuentas, movimientos, conciliaciones'),
    ('BANCO_GESTIONAR',     'Gestionar cuentas bancarias',  'BANCOS', 'Crear/editar cuentas y bancos del catalogo'),
    ('BANCO_MOVIMIENTO',    'Registrar movimientos',        'BANCOS', 'Crear depositos, retiros, ajustes y transferencias'),
    ('BANCO_CONCILIAR',     'Conciliar bancos',             'BANCOS', 'Crear conciliaciones y matchear extractos')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('BANCO_VER', 'BANCO_GESTIONAR', 'BANCO_MOVIMIENTO', 'BANCO_CONCILIAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 9' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.10.0' WHERE clave = 'app.version';
