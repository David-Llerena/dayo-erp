-- ============================================
-- DAYO ERP - Migracion inicial
-- Version: V1
-- Fase: 0 - Base tecnica
-- ============================================
-- Esta migracion solo crea la estructura base de esquemas.
-- Las tablas reales se crean en Fase 1 (seguridad) y siguientes.

-- Esquema principal de la aplicacion
CREATE SCHEMA IF NOT EXISTS dayo;

-- Tabla de prueba para validar que Flyway funciona correctamente
CREATE TABLE IF NOT EXISTS dayo.tb_sistema_info (
    id           BIGSERIAL PRIMARY KEY,
    clave        VARCHAR(50)  NOT NULL UNIQUE,
    valor        VARCHAR(255) NOT NULL,
    descripcion  VARCHAR(500),
    fecha_creacion TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Datos iniciales del sistema
INSERT INTO dayo.tb_sistema_info (clave, valor, descripcion) VALUES
    ('app.nombre',      'Dayo ERP',     'Nombre del sistema'),
    ('app.version',     '0.1.0',        'Version actual'),
    ('app.fase',        'Fase 0',       'Fase de desarrollo activa'),
    ('app.ambiente',    'desarrollo',   'Ambiente de ejecucion')
ON CONFLICT (clave) DO NOTHING;

COMMENT ON SCHEMA dayo IS 'Esquema principal del ERP Dayo Repuestos';
COMMENT ON TABLE dayo.tb_sistema_info IS 'Tabla de prueba inicial - parametros del sistema';
