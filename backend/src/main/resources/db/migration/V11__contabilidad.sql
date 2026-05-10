-- ============================================
-- DAYO ERP - Fase 10: Contabilidad
-- Version: V11
-- ============================================

-- ============================================
-- PLAN DE CUENTAS
-- Estructura jerarquica con codigos punteados (1, 1.1, 1.1.01)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_plan_cuenta (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(30)  NOT NULL UNIQUE,
    nombre          VARCHAR(200) NOT NULL,
    padre_id        BIGINT       REFERENCES dayo.tb_m_plan_cuenta(id),
    nivel           INTEGER      NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,
    naturaleza      VARCHAR(15)  NOT NULL,
    movimiento      BOOLEAN      NOT NULL DEFAULT TRUE,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    descripcion     VARCHAR(500),
    saldo           NUMERIC(14,2) NOT NULL DEFAULT 0,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pc_padre ON dayo.tb_m_plan_cuenta(padre_id);
CREATE INDEX idx_pc_tipo ON dayo.tb_m_plan_cuenta(tipo);
CREATE INDEX idx_pc_activo ON dayo.tb_m_plan_cuenta(activo);

COMMENT ON COLUMN dayo.tb_m_plan_cuenta.tipo IS 'ACTIVO, PASIVO, PATRIMONIO, INGRESO, GASTO, COSTO, ORDEN';
COMMENT ON COLUMN dayo.tb_m_plan_cuenta.naturaleza IS 'DEUDORA o ACREEDORA';
COMMENT ON COLUMN dayo.tb_m_plan_cuenta.movimiento IS 'Si true, acepta movimientos directos; si false, es cuenta agrupadora';

-- Plan de cuentas base ecuatoriano (estructurado segun NIIF/Ecuador)
INSERT INTO dayo.tb_m_plan_cuenta (codigo, nombre, padre_id, nivel, tipo, naturaleza, movimiento) VALUES
-- ACTIVO
('1',         'ACTIVO',                                   NULL, 1, 'ACTIVO',     'DEUDORA',   false),
('1.1',       'ACTIVO CORRIENTE',                         NULL, 2, 'ACTIVO',     'DEUDORA',   false),
('1.1.01',    'EFECTIVO Y EQUIVALENTES',                  NULL, 3, 'ACTIVO',     'DEUDORA',   false),
('1.1.01.001','Caja general',                             NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.01.002','Caja chica',                               NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.01.003','Bancos',                                   NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.02',    'CUENTAS POR COBRAR',                       NULL, 3, 'ACTIVO',     'DEUDORA',   false),
('1.1.02.001','Clientes',                                 NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.02.002','Anticipos a proveedores',                  NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.03',    'INVENTARIOS',                              NULL, 3, 'ACTIVO',     'DEUDORA',   false),
('1.1.03.001','Inventario de mercaderia',                 NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.04',    'IMPUESTOS POR COBRAR',                     NULL, 3, 'ACTIVO',     'DEUDORA',   false),
('1.1.04.001','IVA en compras (credito tributario)',      NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.04.002','Retenciones IVA recibidas',                NULL, 4, 'ACTIVO',     'DEUDORA',   true),
('1.1.04.003','Retenciones IR recibidas',                 NULL, 4, 'ACTIVO',     'DEUDORA',   true),
-- PASIVO
('2',         'PASIVO',                                   NULL, 1, 'PASIVO',     'ACREEDORA', false),
('2.1',       'PASIVO CORRIENTE',                         NULL, 2, 'PASIVO',     'ACREEDORA', false),
('2.1.01',    'CUENTAS POR PAGAR',                        NULL, 3, 'PASIVO',     'ACREEDORA', false),
('2.1.01.001','Proveedores',                              NULL, 4, 'PASIVO',     'ACREEDORA', true),
('2.1.01.002','Anticipos de clientes',                    NULL, 4, 'PASIVO',     'ACREEDORA', true),
('2.1.02',    'IMPUESTOS POR PAGAR',                      NULL, 3, 'PASIVO',     'ACREEDORA', false),
('2.1.02.001','IVA en ventas',                            NULL, 4, 'PASIVO',     'ACREEDORA', true),
('2.1.02.002','Retenciones IVA por pagar',                NULL, 4, 'PASIVO',     'ACREEDORA', true),
('2.1.02.003','Retenciones IR por pagar',                 NULL, 4, 'PASIVO',     'ACREEDORA', true),
-- PATRIMONIO
('3',         'PATRIMONIO',                               NULL, 1, 'PATRIMONIO', 'ACREEDORA', false),
('3.1',       'CAPITAL',                                  NULL, 2, 'PATRIMONIO', 'ACREEDORA', false),
('3.1.01',    'Capital social',                           NULL, 3, 'PATRIMONIO', 'ACREEDORA', true),
('3.2',       'RESULTADOS',                               NULL, 2, 'PATRIMONIO', 'ACREEDORA', false),
('3.2.01',    'Utilidades acumuladas',                    NULL, 3, 'PATRIMONIO', 'ACREEDORA', true),
('3.2.02',    'Utilidad del ejercicio',                   NULL, 3, 'PATRIMONIO', 'ACREEDORA', true),
-- INGRESOS
('4',         'INGRESOS',                                 NULL, 1, 'INGRESO',    'ACREEDORA', false),
('4.1',       'INGRESOS OPERACIONALES',                   NULL, 2, 'INGRESO',    'ACREEDORA', false),
('4.1.01',    'Ventas de mercaderia',                     NULL, 3, 'INGRESO',    'ACREEDORA', true),
('4.1.02',    'Devoluciones en ventas',                   NULL, 3, 'INGRESO',    'DEUDORA',   true),
('4.1.03',    'Descuentos en ventas',                     NULL, 3, 'INGRESO',    'DEUDORA',   true),
-- COSTOS
('5',         'COSTOS',                                   NULL, 1, 'COSTO',      'DEUDORA',   false),
('5.1',       'COSTO DE VENTAS',                          NULL, 2, 'COSTO',      'DEUDORA',   false),
('5.1.01',    'Costo de mercaderia vendida',              NULL, 3, 'COSTO',      'DEUDORA',   true),
-- GASTOS
('6',         'GASTOS',                                   NULL, 1, 'GASTO',      'DEUDORA',   false),
('6.1',       'GASTOS OPERATIVOS',                        NULL, 2, 'GASTO',      'DEUDORA',   false),
('6.1.01',    'Sueldos y salarios',                       NULL, 3, 'GASTO',      'DEUDORA',   true),
('6.1.02',    'Servicios basicos',                        NULL, 3, 'GASTO',      'DEUDORA',   true),
('6.1.03',    'Arriendos',                                NULL, 3, 'GASTO',      'DEUDORA',   true),
('6.1.04',    'Comisiones bancarias',                     NULL, 3, 'GASTO',      'DEUDORA',   true),
('6.1.05',    'Otros gastos operativos',                  NULL, 3, 'GASTO',      'DEUDORA',   true)
ON CONFLICT (codigo) DO NOTHING;

-- Asignar padres por jerarquia de codigos
UPDATE dayo.tb_m_plan_cuenta SET padre_id = (
    SELECT id FROM dayo.tb_m_plan_cuenta p
    WHERE p.codigo = (
        CASE
            WHEN array_length(string_to_array(tb_m_plan_cuenta.codigo, '.'), 1) = 1 THEN NULL
            ELSE array_to_string(
                (string_to_array(tb_m_plan_cuenta.codigo, '.'))[1:array_length(string_to_array(tb_m_plan_cuenta.codigo, '.'), 1) - 1],
                '.'
            )
        END
    )
)
WHERE padre_id IS NULL AND nivel > 1;

-- ============================================
-- PERIODO CONTABLE
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_periodo_contable (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(50)  NOT NULL UNIQUE,
    anio            INTEGER      NOT NULL,
    mes             INTEGER,
    fecha_inicio    DATE         NOT NULL,
    fecha_fin       DATE         NOT NULL,
    estado          VARCHAR(15)  NOT NULL DEFAULT 'ABIERTO',
    fecha_cierre    TIMESTAMPTZ,
    usuario_cierre  BIGINT       REFERENCES dayo.tb_m_usuario(id),
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (fecha_fin >= fecha_inicio),
    CHECK (mes IS NULL OR (mes >= 1 AND mes <= 12))
);

CREATE INDEX idx_periodo_estado ON dayo.tb_m_periodo_contable(estado);
CREATE INDEX idx_periodo_fechas ON dayo.tb_m_periodo_contable(fecha_inicio, fecha_fin);

COMMENT ON COLUMN dayo.tb_m_periodo_contable.estado IS 'ABIERTO, CERRADO';

-- Crear periodo del año actual y mes actual
INSERT INTO dayo.tb_m_periodo_contable (nombre, anio, mes, fecha_inicio, fecha_fin)
VALUES
    ('2026',         2026, NULL, '2026-01-01', '2026-12-31'),
    ('2026-ENE',     2026, 1,    '2026-01-01', '2026-01-31'),
    ('2026-FEB',     2026, 2,    '2026-02-01', '2026-02-28'),
    ('2026-MAR',     2026, 3,    '2026-03-01', '2026-03-31'),
    ('2026-ABR',     2026, 4,    '2026-04-01', '2026-04-30'),
    ('2026-MAY',     2026, 5,    '2026-05-01', '2026-05-31'),
    ('2026-JUN',     2026, 6,    '2026-06-01', '2026-06-30'),
    ('2026-JUL',     2026, 7,    '2026-07-01', '2026-07-31'),
    ('2026-AGO',     2026, 8,    '2026-08-01', '2026-08-31'),
    ('2026-SEP',     2026, 9,    '2026-09-01', '2026-09-30'),
    ('2026-OCT',     2026, 10,   '2026-10-01', '2026-10-31'),
    ('2026-NOV',     2026, 11,   '2026-11-01', '2026-11-30'),
    ('2026-DIC',     2026, 12,   '2026-12-01', '2026-12-31')
ON CONFLICT (nombre) DO NOTHING;

-- ============================================
-- ASIENTO CONTABLE (cabecera)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_asiento_cab (
    id                  BIGSERIAL PRIMARY KEY,
    numero              VARCHAR(20)   NOT NULL UNIQUE,
    fecha               DATE          NOT NULL,
    periodo_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_periodo_contable(id),
    tipo                VARCHAR(20)   NOT NULL,
    descripcion         VARCHAR(500)  NOT NULL,
    referencia          VARCHAR(100),
    documento_tipo      VARCHAR(30),
    documento_id        BIGINT,
    documento_numero    VARCHAR(50),
    total_debe          NUMERIC(14,2) NOT NULL,
    total_haber         NUMERIC(14,2) NOT NULL,
    estado              VARCHAR(15)   NOT NULL DEFAULT 'CONTABILIZADO',
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id),
    fecha_anulacion     TIMESTAMPTZ,
    motivo_anulacion    VARCHAR(500),
    -- Asiento de reversa (si este asiento fue anulado)
    asiento_reversa_id  BIGINT        REFERENCES dayo.tb_m_asiento_cab(id),
    -- Asiento original (si este asiento es una reversa)
    asiento_original_id BIGINT        REFERENCES dayo.tb_m_asiento_cab(id),
    CHECK (total_debe = total_haber)
);

CREATE INDEX idx_asiento_fecha ON dayo.tb_m_asiento_cab(fecha);
CREATE INDEX idx_asiento_periodo ON dayo.tb_m_asiento_cab(periodo_id);
CREATE INDEX idx_asiento_tipo ON dayo.tb_m_asiento_cab(tipo);
CREATE INDEX idx_asiento_doc ON dayo.tb_m_asiento_cab(documento_tipo, documento_id);

COMMENT ON COLUMN dayo.tb_m_asiento_cab.tipo IS 'MANUAL, VENTA, COMPRA, COBRO, PAGO, TRANSFERENCIA, AJUSTE_INVENTARIO, NOTA_CREDITO, APERTURA, CIERRE, REVERSA';
COMMENT ON COLUMN dayo.tb_m_asiento_cab.estado IS 'CONTABILIZADO, ANULADO';

-- ============================================
-- ASIENTO DETALLE (lineas)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_asiento_det (
    id                  BIGSERIAL PRIMARY KEY,
    asiento_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_asiento_cab(id) ON DELETE CASCADE,
    cuenta_id           BIGINT        NOT NULL REFERENCES dayo.tb_m_plan_cuenta(id),
    debe                NUMERIC(14,2) NOT NULL DEFAULT 0,
    haber               NUMERIC(14,2) NOT NULL DEFAULT 0,
    descripcion         VARCHAR(300),
    -- Para detalle por entidad (cliente, proveedor, etc)
    entidad_tipo        VARCHAR(30),
    entidad_id          BIGINT,
    orden               INTEGER       NOT NULL DEFAULT 0,
    CHECK ((debe > 0 AND haber = 0) OR (haber > 0 AND debe = 0))
);

CREATE INDEX idx_asto_cab ON dayo.tb_m_asiento_det(asiento_id);
CREATE INDEX idx_asto_cuenta ON dayo.tb_m_asiento_det(cuenta_id);
CREATE INDEX idx_asto_entidad ON dayo.tb_m_asiento_det(entidad_tipo, entidad_id);

-- ============================================
-- CONFIGURACION DE CUENTAS POR DEFECTO
-- Mapea conceptos del ERP a cuentas del plan contable
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cuenta_default (
    id              BIGSERIAL PRIMARY KEY,
    concepto        VARCHAR(50)  NOT NULL UNIQUE,
    cuenta_id       BIGINT       REFERENCES dayo.tb_m_plan_cuenta(id),
    descripcion     VARCHAR(300)
);

INSERT INTO dayo.tb_m_cuenta_default (concepto, descripcion) VALUES
    ('CAJA',                       'Cuenta para movimientos de caja general'),
    ('BANCOS',                     'Cuenta para movimientos bancarios'),
    ('CLIENTES',                   'Cuentas por cobrar a clientes'),
    ('PROVEEDORES',                'Cuentas por pagar a proveedores'),
    ('INVENTARIO',                 'Inventario de mercaderia'),
    ('VENTAS',                     'Ingresos por ventas'),
    ('COSTO_VENTAS',               'Costo de mercaderia vendida'),
    ('IVA_VENTAS',                 'IVA cobrado en ventas (por pagar)'),
    ('IVA_COMPRAS',                'IVA pagado en compras (credito tributario)'),
    ('DEVOLUCIONES_VENTAS',        'Devoluciones en ventas (notas de credito)'),
    ('DESCUENTOS_VENTAS',          'Descuentos otorgados en ventas')
ON CONFLICT (concepto) DO NOTHING;

-- Asociar cuentas iniciales por codigo
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '1.1.01.001')
WHERE concepto = 'CAJA';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '1.1.01.003')
WHERE concepto = 'BANCOS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '1.1.02.001')
WHERE concepto = 'CLIENTES';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '2.1.01.001')
WHERE concepto = 'PROVEEDORES';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '1.1.03.001')
WHERE concepto = 'INVENTARIO';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '4.1.01')
WHERE concepto = 'VENTAS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '5.1.01')
WHERE concepto = 'COSTO_VENTAS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '2.1.02.001')
WHERE concepto = 'IVA_VENTAS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '1.1.04.001')
WHERE concepto = 'IVA_COMPRAS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '4.1.02')
WHERE concepto = 'DEVOLUCIONES_VENTAS';
UPDATE dayo.tb_m_cuenta_default cd SET cuenta_id = (SELECT id FROM dayo.tb_m_plan_cuenta WHERE codigo = '4.1.03')
WHERE concepto = 'DESCUENTOS_VENTAS';

-- ============================================
-- PARAMETROS Y PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_parametro (clave, valor, descripcion, tipo_dato, grupo, editable) VALUES
    ('contabilidad.generar_automatica', 'true',
     'Generar asientos contables automaticamente al registrar ventas, compras, cobros, pagos',
     'BOOLEAN', 'CONTABILIDAD', true),
    ('contabilidad.fail_si_falta_cuenta', 'false',
     'Si true, falla la operacion si no hay cuenta default configurada. Si false, registra warning y continua',
     'BOOLEAN', 'CONTABILIDAD', true)
ON CONFLICT (clave) DO NOTHING;

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('CONTABILIDAD_VER',         'Ver contabilidad',         'CONTABILIDAD', 'Consultar plan de cuentas, asientos y reportes'),
    ('PLAN_CUENTAS_GESTIONAR',   'Gestionar plan de cuentas','CONTABILIDAD', 'Crear y editar cuentas contables'),
    ('ASIENTO_MANUAL',           'Asientos manuales',        'CONTABILIDAD', 'Crear, editar y anular asientos manuales'),
    ('PERIODO_CERRAR',           'Cerrar periodos',          'CONTABILIDAD', 'Cerrar periodos contables'),
    ('CONTABILIDAD_CONFIG',      'Configurar contabilidad',  'CONTABILIDAD', 'Configurar cuentas por defecto y parametros')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('CONTABILIDAD_VER', 'PLAN_CUENTAS_GESTIONAR', 'ASIENTO_MANUAL',
                    'PERIODO_CERRAR', 'CONTABILIDAD_CONFIG')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 10' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.11.1' WHERE clave = 'app.version';
