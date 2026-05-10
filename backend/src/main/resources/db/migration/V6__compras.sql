-- ============================================
-- DAYO ERP - Fase 5: Compras y Cuentas por Pagar
-- Version: V6
-- ============================================

-- ============================================
-- COMPRAS
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_compra_cab (
    id                       BIGSERIAL PRIMARY KEY,
    numero                   VARCHAR(20)   NOT NULL UNIQUE,
    proveedor_id             BIGINT        NOT NULL REFERENCES dayo.tb_m_proveedor(id),
    bodega_id                BIGINT        NOT NULL REFERENCES dayo.tb_m_bodega(id),

    -- Datos del documento del proveedor
    tipo_documento           VARCHAR(20)   NOT NULL DEFAULT 'FACTURA',
    serie_documento          VARCHAR(20),
    numero_documento         VARCHAR(50),
    fecha_emision            DATE          NOT NULL,
    fecha_recepcion          DATE          NOT NULL DEFAULT CURRENT_DATE,
    autorizacion_sri         VARCHAR(50),

    -- Condiciones
    forma_pago               VARCHAR(20)   NOT NULL DEFAULT 'CONTADO',
    plazo_dias               INTEGER       NOT NULL DEFAULT 0,
    fecha_vencimiento        DATE,

    -- Totales
    subtotal                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    descuento                NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_iva                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    base_no_iva              NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    ice                      NUMERIC(14,2) NOT NULL DEFAULT 0,
    total                    NUMERIC(14,2) NOT NULL DEFAULT 0,

    estado                   VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR',
    observacion              VARCHAR(500),

    fecha_creacion           TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aplicacion         TIMESTAMPTZ,
    fecha_anulacion          TIMESTAMPTZ,
    motivo_anulacion         VARCHAR(300),

    usuario_id               BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_compra_proveedor ON dayo.tb_m_compra_cab(proveedor_id);
CREATE INDEX idx_compra_estado ON dayo.tb_m_compra_cab(estado);
CREATE INDEX idx_compra_fecha ON dayo.tb_m_compra_cab(fecha_emision);
CREATE UNIQUE INDEX idx_compra_doc_unico ON dayo.tb_m_compra_cab(proveedor_id, serie_documento, numero_documento)
    WHERE serie_documento IS NOT NULL AND numero_documento IS NOT NULL AND estado <> 'ANULADA';

COMMENT ON COLUMN dayo.tb_m_compra_cab.estado IS 'BORRADOR, APLICADA, ANULADA';
COMMENT ON COLUMN dayo.tb_m_compra_cab.tipo_documento IS 'FACTURA, NOTA_VENTA, LIQUIDACION, OTRO';
COMMENT ON COLUMN dayo.tb_m_compra_cab.forma_pago IS 'CONTADO, CREDITO';

CREATE TABLE IF NOT EXISTS dayo.tb_m_compra_det (
    id                  BIGSERIAL PRIMARY KEY,
    compra_id           BIGINT        NOT NULL REFERENCES dayo.tb_m_compra_cab(id) ON DELETE CASCADE,
    producto_id         BIGINT        NOT NULL REFERENCES dayo.tb_m_producto(id),
    cantidad            NUMERIC(14,4) NOT NULL CHECK (cantidad > 0),
    costo_unitario      NUMERIC(14,4) NOT NULL CHECK (costo_unitario >= 0),
    descuento_porcentaje NUMERIC(5,2)  NOT NULL DEFAULT 0,
    descuento_valor     NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva_tarifa_id       BIGINT        REFERENCES dayo.tb_m_tarifa_impuesto(id),
    iva_porcentaje      NUMERIC(5,2)  NOT NULL DEFAULT 0,
    subtotal            NUMERIC(14,2) NOT NULL DEFAULT 0,
    iva                 NUMERIC(14,2) NOT NULL DEFAULT 0,
    total               NUMERIC(14,2) NOT NULL DEFAULT 0
);

CREATE INDEX idx_compra_det_compra ON dayo.tb_m_compra_det(compra_id);
CREATE INDEX idx_compra_det_producto ON dayo.tb_m_compra_det(producto_id);

-- ============================================
-- CUENTAS POR PAGAR
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_cuenta_pagar (
    id                  BIGSERIAL PRIMARY KEY,
    proveedor_id        BIGINT        NOT NULL REFERENCES dayo.tb_m_proveedor(id),
    documento_tipo      VARCHAR(20)   NOT NULL,
    documento_id        BIGINT        NOT NULL,
    documento_numero    VARCHAR(50)   NOT NULL,
    fecha_emision       DATE          NOT NULL,
    fecha_vencimiento   DATE          NOT NULL,
    monto_total         NUMERIC(14,2) NOT NULL,
    monto_pagado        NUMERIC(14,2) NOT NULL DEFAULT 0,
    saldo               NUMERIC(14,2) NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    observacion         VARCHAR(300),
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cxp_proveedor ON dayo.tb_m_cuenta_pagar(proveedor_id);
CREATE INDEX idx_cxp_estado ON dayo.tb_m_cuenta_pagar(estado);
CREATE INDEX idx_cxp_vencimiento ON dayo.tb_m_cuenta_pagar(fecha_vencimiento);

COMMENT ON COLUMN dayo.tb_m_cuenta_pagar.estado IS 'PENDIENTE, PARCIAL, PAGADA, ANULADA';
COMMENT ON COLUMN dayo.tb_m_cuenta_pagar.documento_tipo IS 'COMPRA, NOTA_DEBITO';

-- ============================================
-- PAGOS A PROVEEDORES (registros, sin afectacion bancaria aún - eso es Fase 9)
-- ============================================

CREATE TABLE IF NOT EXISTS dayo.tb_m_pago (
    id                  BIGSERIAL PRIMARY KEY,
    cuenta_pagar_id     BIGINT        NOT NULL REFERENCES dayo.tb_m_cuenta_pagar(id),
    fecha               DATE          NOT NULL,
    monto               NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    forma_pago          VARCHAR(20)   NOT NULL,
    referencia          VARCHAR(100),
    observacion         VARCHAR(300),
    fecha_creacion      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id          BIGINT        NOT NULL REFERENCES dayo.tb_m_usuario(id)
);

CREATE INDEX idx_pago_cxp ON dayo.tb_m_pago(cuenta_pagar_id);

COMMENT ON COLUMN dayo.tb_m_pago.forma_pago IS 'EFECTIVO, TRANSFERENCIA, CHEQUE, TARJETA, OTRO';

-- ============================================
-- PERMISOS NUEVOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('COMPRA_VER',          'Ver compras',           'COMPRAS', 'Consultar compras'),
    ('COMPRA_GESTIONAR',    'Gestionar compras',     'COMPRAS', 'Crear, editar, aplicar y anular compras'),
    ('CXP_VER',             'Ver cuentas por pagar', 'COMPRAS', 'Consultar saldos pendientes a proveedores'),
    ('CXP_PAGAR',           'Registrar pagos',       'COMPRAS', 'Registrar pagos a proveedores')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('COMPRA_VER', 'COMPRA_GESTIONAR', 'CXP_VER', 'CXP_PAGAR')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 5' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.6.0' WHERE clave = 'app.version';
