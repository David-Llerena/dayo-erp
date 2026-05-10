-- ============================================
-- DAYO ERP - Fase 6: Ventas, Caja y CxC
-- Version: V7
-- ============================================

-- ============================================
-- COTIZACIONES
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cotizacion_cab (
    id                  BIGSERIAL PRIMARY KEY,
    numero              VARCHAR(20)   NOT NULL UNIQUE,
    cliente_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_cliente(id),
    vendedor_id         BIGINT        REFERENCES dayo.tb_m_vendedor(id),
    bodega_id           BIGINT        NOT NULL REFERENCES dayo.tb_m_bodega(id),
    fecha               DATE          NOT NULL DEFAULT CURRENT_DATE,
    fecha_validez       DATE          NOT NULL,
    observacion         VARCHAR(500),
    subtotal            NUMERIC(14,2) NOT NULL DEFAULT 0,
    descuento           NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_iva            NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_no_iva         NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    total               NUMERIC(14,2) NOT NULL DEFAULT 0,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'VIGENTE',
    venta_id            BIGINT,
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_cotizacion_cliente ON dayo.tb_m_cotizacion_cab(cliente_id);
CREATE INDEX idx_cotizacion_estado ON dayo.tb_m_cotizacion_cab(estado);
CREATE INDEX idx_cotizacion_fecha ON dayo.tb_m_cotizacion_cab(fecha);
COMMENT ON COLUMN dayo.tb_m_cotizacion_cab.estado IS 'VIGENTE, CONVERTIDA, EXPIRADA, ANULADA';

CREATE TABLE IF NOT EXISTS dayo.tb_m_cotizacion_det (
    id                       BIGSERIAL PRIMARY KEY,
    cotizacion_id            BIGINT        NOT NULL REFERENCES dayo.tb_m_cotizacion_cab(id) ON DELETE CASCADE,
    producto_id              BIGINT        NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad                 NUMERIC(14,4) NOT NULL CHECK (cantidad > 0),
    precio_unitario          NUMERIC(14,4) NOT NULL CHECK (precio_unitario >= 0),
    descuento_porcentaje     NUMERIC(5,2)  NOT NULL DEFAULT 0,
    descuento_valor          NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva_tarifa_id            BIGINT        REFERENCES dayo.tb_m_tarifa_impuesto(id),
    iva_porcentaje           NUMERIC(5,2)  NOT NULL DEFAULT 0,
    subtotal                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    total                    NUMERIC(14,2) NOT NULL DEFAULT 0
);

CREATE INDEX idx_cot_det ON dayo.tb_m_cotizacion_det(cotizacion_id);

-- ============================================
-- VENTAS
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_venta_cab (
    id                       BIGSERIAL PRIMARY KEY,
    numero                   VARCHAR(20)   NOT NULL UNIQUE,

    cliente_id               BIGINT        NOT NULL REFERENCES dayo.tb_m_cliente(id),
    vendedor_id              BIGINT        REFERENCES dayo.tb_m_vendedor(id),
    bodega_id                BIGINT        NOT NULL REFERENCES dayo.tb_m_bodega(id),

    -- Si la venta sale de una caja
    apertura_caja_id         BIGINT,

    -- Tipo de comprobante (referencia al SRI, fase 7 lo emitirá realmente)
    tipo_comprobante         VARCHAR(20)   NOT NULL DEFAULT 'FACTURA',
    serie_documento          VARCHAR(20),
    numero_documento         VARCHAR(50),

    fecha_emision            DATE          NOT NULL DEFAULT CURRENT_DATE,

    forma_pago               VARCHAR(20)   NOT NULL DEFAULT 'CONTADO',
    plazo_dias               INTEGER       NOT NULL DEFAULT 0,
    fecha_vencimiento        DATE,

    subtotal                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    descuento                NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_iva                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_no_iva              NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    total                    NUMERIC(14,2) NOT NULL DEFAULT 0,
    total_pagado             NUMERIC(14,2) NOT NULL DEFAULT 0,

    observacion              VARCHAR(500),
    estado                   VARCHAR(20)   NOT NULL DEFAULT 'EMITIDA',

    fecha_anulacion          TIMESTAMPTZ,
    motivo_anulacion         VARCHAR(300),

    fecha_creacion           TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id               BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_venta_cliente ON dayo.tb_m_venta_cab(cliente_id);
CREATE INDEX idx_venta_estado ON dayo.tb_m_venta_cab(estado);
CREATE INDEX idx_venta_fecha ON dayo.tb_m_venta_cab(fecha_emision);
CREATE INDEX idx_venta_caja ON dayo.tb_m_venta_cab(apertura_caja_id);
COMMENT ON COLUMN dayo.tb_m_venta_cab.estado IS 'EMITIDA, ANULADA, DEVUELTA';
COMMENT ON COLUMN dayo.tb_m_venta_cab.tipo_comprobante IS 'FACTURA, NOTA_VENTA';

CREATE TABLE IF NOT EXISTS dayo.tb_m_venta_det (
    id                       BIGSERIAL PRIMARY KEY,
    venta_id                 BIGINT        NOT NULL REFERENCES dayo.tb_m_venta_cab(id) ON DELETE CASCADE,
    producto_id              BIGINT        NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad                 NUMERIC(14,4) NOT NULL CHECK (cantidad > 0),
    precio_unitario          NUMERIC(14,4) NOT NULL CHECK (precio_unitario >= 0),
    costo_unitario           NUMERIC(14,4) NOT NULL DEFAULT 0,
    descuento_porcentaje     NUMERIC(5,2)  NOT NULL DEFAULT 0,
    descuento_valor          NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva_tarifa_id            BIGINT        REFERENCES dayo.tb_m_tarifa_impuesto(id),
    iva_porcentaje           NUMERIC(5,2)  NOT NULL DEFAULT 0,
    subtotal                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    total                    NUMERIC(14,2) NOT NULL DEFAULT 0,
    cantidad_devuelta        NUMERIC(14,4) NOT NULL DEFAULT 0
);

CREATE INDEX idx_venta_det ON dayo.tb_m_venta_det(venta_id);

-- Pagos de la venta (para soportar formas mixtas: parte efectivo + parte tarjeta + parte credito)
CREATE TABLE IF NOT EXISTS dayo.tb_m_venta_pago (
    id              BIGSERIAL PRIMARY KEY,
    venta_id        BIGINT        NOT NULL REFERENCES dayo.tb_m_venta_cab(id) ON DELETE CASCADE,
    forma_pago      VARCHAR(20)   NOT NULL,
    monto           NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    referencia      VARCHAR(100)
);

CREATE INDEX idx_venta_pago ON dayo.tb_m_venta_pago(venta_id);
COMMENT ON COLUMN dayo.tb_m_venta_pago.forma_pago IS 'EFECTIVO, TARJETA, TRANSFERENCIA, CHEQUE, CREDITO';

-- ============================================
-- CAJA
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_apertura_caja (
    id                  BIGSERIAL PRIMARY KEY,
    caja_id             BIGINT        NOT NULL REFERENCES dayo.tb_m_caja(id),
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id),
    fecha_apertura      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    monto_inicial       NUMERIC(14,2) NOT NULL DEFAULT 0,
    fecha_cierre        TIMESTAMPTZ,
    monto_esperado      NUMERIC(14,2),
    monto_fisico        NUMERIC(14,2),
    diferencia          NUMERIC(14,2),
    observacion_apertura VARCHAR(300),
    observacion_cierre  VARCHAR(300),
    estado              VARCHAR(20)   NOT NULL DEFAULT 'ABIERTA'
);

CREATE INDEX idx_apertura_caja ON dayo.tb_m_apertura_caja(caja_id);
CREATE INDEX idx_apertura_usuario ON dayo.tb_m_apertura_caja(usuario_id);
CREATE UNIQUE INDEX idx_caja_abierta_usuario ON dayo.tb_m_apertura_caja(usuario_id) WHERE estado = 'ABIERTA';
COMMENT ON COLUMN dayo.tb_m_apertura_caja.estado IS 'ABIERTA, CERRADA';

CREATE TABLE IF NOT EXISTS dayo.tb_m_movimiento_caja (
    id                  BIGSERIAL PRIMARY KEY,
    apertura_caja_id    BIGINT        NOT NULL REFERENCES dayo.tb_m_apertura_caja(id),
    tipo                VARCHAR(20)   NOT NULL,
    monto               NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    forma_pago          VARCHAR(20)   NOT NULL DEFAULT 'EFECTIVO',
    descripcion         VARCHAR(300)  NOT NULL,
    documento_tipo      VARCHAR(30),
    documento_id        BIGINT,
    documento_numero    VARCHAR(50),
    fecha               TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mov_caja ON dayo.tb_m_movimiento_caja(apertura_caja_id);
COMMENT ON COLUMN dayo.tb_m_movimiento_caja.tipo IS 'INGRESO, EGRESO, VENTA, COBRO';

-- ============================================
-- CUENTAS POR COBRAR
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cuenta_cobrar (
    id                  BIGSERIAL PRIMARY KEY,
    cliente_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_cliente(id),
    documento_tipo      VARCHAR(20)   NOT NULL,
    documento_id        BIGINT        NOT NULL,
    documento_numero    VARCHAR(50)   NOT NULL,
    fecha_emision       DATE          NOT NULL,
    fecha_vencimiento   DATE          NOT NULL,
    monto_total         NUMERIC(14,2) NOT NULL,
    monto_cobrado       NUMERIC(14,2) NOT NULL DEFAULT 0,
    saldo               NUMERIC(14,2) NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    observacion         VARCHAR(300),
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cxc_cliente ON dayo.tb_m_cuenta_cobrar(cliente_id);
CREATE INDEX idx_cxc_estado ON dayo.tb_m_cuenta_cobrar(estado);
CREATE INDEX idx_cxc_vencimiento ON dayo.tb_m_cuenta_cobrar(fecha_vencimiento);
COMMENT ON COLUMN dayo.tb_m_cuenta_cobrar.estado IS 'PENDIENTE, PARCIAL, COBRADA, ANULADA';
COMMENT ON COLUMN dayo.tb_m_cuenta_cobrar.documento_tipo IS 'VENTA, NOTA_DEBITO';

CREATE TABLE IF NOT EXISTS dayo.tb_m_cobro (
    id                  BIGSERIAL PRIMARY KEY,
    cuenta_cobrar_id    BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_cobrar(id),
    apertura_caja_id    BIGINT        REFERENCES dayo.tb_m_apertura_caja(id),
    fecha               DATE          NOT NULL,
    monto               NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    forma_pago          VARCHAR(20)   NOT NULL,
    referencia          VARCHAR(100),
    observacion         VARCHAR(300),
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_cobro_cxc ON dayo.tb_m_cobro(cuenta_cobrar_id);

-- ============================================
-- NOTAS DE CREDITO
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_nota_credito_cab (
    id                       BIGSERIAL PRIMARY KEY,
    numero                   VARCHAR(20)   NOT NULL UNIQUE,
    venta_id                 BIGINT        NOT NULL REFERENCES dayo.tb_m_venta_cab(id),
    fecha                    DATE          NOT NULL DEFAULT CURRENT_DATE,
    motivo                   VARCHAR(300)  NOT NULL,
    devuelve_a_inventario    BOOLEAN       NOT NULL DEFAULT TRUE,
    subtotal                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    total                    NUMERIC(14,2) NOT NULL DEFAULT 0,
    estado                   VARCHAR(20)   NOT NULL DEFAULT 'EMITIDA',
    fecha_creacion           TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id               BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_nc_venta ON dayo.tb_m_nota_credito_cab(venta_id);

CREATE TABLE IF NOT EXISTS dayo.tb_m_nota_credito_det (
    id                  BIGSERIAL PRIMARY KEY,
    nota_credito_id     BIGINT        NOT NULL REFERENCES dayo.tb_m_nota_credito_cab(id) ON DELETE CASCADE,
    venta_det_id        BIGINT        NOT NULL REFERENCES dayo.tb_m_venta_det(id),
    producto_id         BIGINT        NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad            NUMERIC(14,4) NOT NULL CHECK (cantidad > 0),
    precio_unitario     NUMERIC(14,4) NOT NULL,
    iva_porcentaje      NUMERIC(5,2)  NOT NULL DEFAULT 0,
    subtotal            NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    total               NUMERIC(14,2) NOT NULL DEFAULT 0
);

CREATE INDEX idx_nc_det ON dayo.tb_m_nota_credito_det(nota_credito_id);

-- ============================================
-- PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('VENTA_VER',           'Ver ventas',            'VENTAS', 'Consultar ventas y cotizaciones'),
    ('VENTA_GESTIONAR',     'Crear ventas',          'VENTAS', 'Emitir cotizaciones y ventas'),
    ('VENTA_ANULAR',        'Anular ventas',         'VENTAS', 'Anular ventas emitidas'),
    ('NOTA_CREDITO_GESTIONAR','Notas de credito',    'VENTAS', 'Emitir notas de credito por devoluciones'),
    ('CAJA_OPERAR',         'Operar caja',           'CAJA',   'Abrir, cerrar y mover caja'),
    ('CAJA_VER',            'Ver cajas',             'CAJA',   'Consultar movimientos de caja'),
    ('CXC_VER',             'Ver cuentas por cobrar','VENTAS', 'Consultar saldos de clientes'),
    ('CXC_COBRAR',          'Registrar cobros',      'VENTAS', 'Registrar cobros a clientes')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('VENTA_VER', 'VENTA_GESTIONAR', 'VENTA_ANULAR', 'NOTA_CREDITO_GESTIONAR',
                   'CAJA_OPERAR', 'CAJA_VER', 'CXC_VER', 'CXC_COBRAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 6' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.7.0' WHERE clave = 'app.version';
