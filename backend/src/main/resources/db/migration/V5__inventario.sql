-- ============================================
-- DAYO ERP - Fase 4: Inventario y Kardex
-- Version: V5
-- ============================================

-- ====================
-- STOCK por bodega
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_stock (
    id                  BIGSERIAL PRIMARY KEY,
    producto_id         BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id),
    bodega_id           BIGINT NOT NULL REFERENCES dayo.tb_m_bodega(id),
    cantidad            NUMERIC(14,4) NOT NULL DEFAULT 0,
    costo_promedio      NUMERIC(14,4) NOT NULL DEFAULT 0,
    fecha_actualizacion TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (producto_id, bodega_id)
);

CREATE INDEX idx_stock_producto ON dayo.tb_m_stock(producto_id);
CREATE INDEX idx_stock_bodega ON dayo.tb_m_stock(bodega_id);

COMMENT ON TABLE dayo.tb_m_stock IS 'Stock actual por (producto, bodega) con costo promedio ponderado';

-- ====================
-- KARDEX: historial inmutable de movimientos
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_h_kardex (
    id                          BIGSERIAL PRIMARY KEY,
    producto_id                 BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id),
    bodega_id                   BIGINT NOT NULL REFERENCES dayo.tb_m_bodega(id),
    fecha                       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_movimiento             VARCHAR(40) NOT NULL,
    referencia_tipo             VARCHAR(40),
    referencia_id               BIGINT,
    referencia_numero           VARCHAR(50),
    cantidad                    NUMERIC(14,4) NOT NULL,
    costo_unitario              NUMERIC(14,4) NOT NULL DEFAULT 0,
    saldo_cantidad              NUMERIC(14,4) NOT NULL,
    costo_promedio_resultante   NUMERIC(14,4) NOT NULL DEFAULT 0,
    saldo_valor                 NUMERIC(14,4) NOT NULL DEFAULT 0,
    usuario                     VARCHAR(50),
    observaciones               VARCHAR(500)
);

CREATE INDEX idx_kardex_producto ON dayo.tb_h_kardex(producto_id);
CREATE INDEX idx_kardex_bodega ON dayo.tb_h_kardex(bodega_id);
CREATE INDEX idx_kardex_fecha ON dayo.tb_h_kardex(fecha);
CREATE INDEX idx_kardex_referencia ON dayo.tb_h_kardex(referencia_tipo, referencia_id);

COMMENT ON TABLE dayo.tb_h_kardex IS 'Historial inmutable de todos los movimientos de stock';
COMMENT ON COLUMN dayo.tb_h_kardex.cantidad IS 'Cantidad con signo: + ingreso, - egreso';
COMMENT ON COLUMN dayo.tb_h_kardex.tipo_movimiento IS 'INGRESO_COMPRA, EGRESO_VENTA, TRANSFERENCIA_*, AJUSTE_*, INGRESO_INICIAL, etc.';

-- ====================
-- MOVIMIENTOS DE INVENTARIO (cabecera + detalle)
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_movimiento_inventario_cab (
    id                      BIGSERIAL PRIMARY KEY,
    numero                  VARCHAR(20)  NOT NULL UNIQUE,
    fecha                   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo                    VARCHAR(40)  NOT NULL,
    bodega_origen_id        BIGINT       REFERENCES dayo.tb_m_bodega(id),
    bodega_destino_id       BIGINT       REFERENCES dayo.tb_m_bodega(id),
    estado                  VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
    motivo                  VARCHAR(500),
    observaciones           VARCHAR(1000),
    usuario_creacion        VARCHAR(50)  NOT NULL,
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_confirmacion    VARCHAR(50),
    fecha_confirmacion      TIMESTAMPTZ,
    usuario_anulacion       VARCHAR(50),
    fecha_anulacion         TIMESTAMPTZ,
    movimiento_anula_id     BIGINT       REFERENCES dayo.tb_m_movimiento_inventario_cab(id),
    CHECK (estado IN ('BORRADOR', 'CONFIRMADO', 'ANULADO'))
);

CREATE INDEX idx_mov_inv_fecha ON dayo.tb_m_movimiento_inventario_cab(fecha);
CREATE INDEX idx_mov_inv_estado ON dayo.tb_m_movimiento_inventario_cab(estado);
CREATE INDEX idx_mov_inv_tipo ON dayo.tb_m_movimiento_inventario_cab(tipo);

CREATE TABLE IF NOT EXISTS dayo.tb_m_movimiento_inventario_det (
    id                  BIGSERIAL PRIMARY KEY,
    movimiento_id       BIGINT NOT NULL REFERENCES dayo.tb_m_movimiento_inventario_cab(id) ON DELETE CASCADE,
    producto_id         BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad            NUMERIC(14,4) NOT NULL,
    costo_unitario      NUMERIC(14,4) NOT NULL DEFAULT 0,
    observaciones       VARCHAR(300),
    CHECK (cantidad > 0)
);

CREATE INDEX idx_mov_inv_det_movimiento ON dayo.tb_m_movimiento_inventario_det(movimiento_id);

-- ====================
-- SECUENCIAL para numerar movimientos
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_secuencial_movimiento (
    id              BIGSERIAL PRIMARY KEY,
    tipo            VARCHAR(40)  NOT NULL UNIQUE,
    prefijo         VARCHAR(10)  NOT NULL,
    siguiente       BIGINT       NOT NULL DEFAULT 1
);

INSERT INTO dayo.tb_m_secuencial_movimiento (tipo, prefijo, siguiente) VALUES
    ('INGRESO',         'IN-',  1),
    ('EGRESO',          'EG-',  1),
    ('TRANSFERENCIA',   'TR-',  1),
    ('AJUSTE',          'AJ-',  1),
    ('TOMA_FISICA',     'TF-',  1)
ON CONFLICT (tipo) DO NOTHING;

-- ====================
-- TOMA FISICA (cabecera + detalle)
-- ====================

CREATE TABLE IF NOT EXISTS dayo.tb_m_toma_fisica_cab (
    id                  BIGSERIAL PRIMARY KEY,
    numero              VARCHAR(20)  NOT NULL UNIQUE,
    fecha               TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    bodega_id           BIGINT       NOT NULL REFERENCES dayo.tb_m_bodega(id),
    estado              VARCHAR(20)  NOT NULL DEFAULT 'EN_PROCESO',
    descripcion         VARCHAR(500),
    usuario_creacion    VARCHAR(50)  NOT NULL,
    fecha_creacion      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_aplicacion  VARCHAR(50),
    fecha_aplicacion    TIMESTAMPTZ,
    movimiento_id       BIGINT       REFERENCES dayo.tb_m_movimiento_inventario_cab(id),
    CHECK (estado IN ('EN_PROCESO', 'APLICADA', 'CANCELADA'))
);

CREATE TABLE IF NOT EXISTS dayo.tb_m_toma_fisica_det (
    id                      BIGSERIAL PRIMARY KEY,
    toma_id                 BIGINT NOT NULL REFERENCES dayo.tb_m_toma_fisica_cab(id) ON DELETE CASCADE,
    producto_id             BIGINT NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad_sistema        NUMERIC(14,4) NOT NULL DEFAULT 0,
    cantidad_fisica         NUMERIC(14,4) NOT NULL DEFAULT 0,
    diferencia              NUMERIC(14,4) NOT NULL DEFAULT 0,
    observaciones           VARCHAR(300),
    UNIQUE (toma_id, producto_id)
);

CREATE INDEX idx_toma_det_toma ON dayo.tb_m_toma_fisica_det(toma_id);

-- ============================================
-- PERMISOS NUEVOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('STOCK_VER',                       'Ver stock',                   'INVENTARIO', 'Consultar stock por bodega'),
    ('STOCK_CONSULTAR_OTRAS_BODEGAS',   'Ver stock de otras bodegas',  'INVENTARIO', 'Consultar stock fuera de su bodega asignada'),
    ('KARDEX_VER',                      'Ver kardex',                  'INVENTARIO', 'Consultar kardex de productos'),
    ('MOVIMIENTO_INVENTARIO_VER',       'Ver movimientos',             'INVENTARIO', 'Consultar movimientos de inventario'),
    ('MOVIMIENTO_INVENTARIO_GESTIONAR', 'Gestionar movimientos',       'INVENTARIO', 'Crear y confirmar ingresos/egresos manuales'),
    ('TRANSFERENCIA_GESTIONAR',         'Gestionar transferencias',    'INVENTARIO', 'Mover stock entre bodegas'),
    ('AJUSTE_INVENTARIO_GESTIONAR',     'Gestionar ajustes',           'INVENTARIO', 'Ajustes manuales de inventario'),
    ('TOMA_FISICA_GESTIONAR',           'Gestionar toma fisica',       'INVENTARIO', 'Realizar conteos y aplicar diferencias'),
    ('INVENTARIO_VENDER_BAJO_CERO',     'Vender bajo stock',           'INVENTARIO', 'Permite vender aunque no haya stock')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('STOCK_VER', 'STOCK_CONSULTAR_OTRAS_BODEGAS', 'KARDEX_VER',
                   'MOVIMIENTO_INVENTARIO_VER', 'MOVIMIENTO_INVENTARIO_GESTIONAR',
                   'TRANSFERENCIA_GESTIONAR', 'AJUSTE_INVENTARIO_GESTIONAR',
                   'TOMA_FISICA_GESTIONAR', 'INVENTARIO_VENDER_BAJO_CERO')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 4' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.5.0' WHERE clave = 'app.version';
