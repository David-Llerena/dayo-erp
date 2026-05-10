-- ============================================
-- DAYO ERP - Fase 11: Reportes operativos y Dashboard
-- Version: V12
-- ============================================

-- ============================================
-- PERMISOS
-- ============================================

INSERT INTO dayo.tb_m_permiso (codigo, nombre, modulo, descripcion) VALUES
    ('REPORTE_VENTAS',     'Reportes de ventas',     'REPORTES', 'Reporte de ventas por periodo, vendedor, cliente, producto'),
    ('REPORTE_COMPRAS',    'Reportes de compras',    'REPORTES', 'Reporte de compras por periodo y proveedor'),
    ('REPORTE_INVENTARIO', 'Reportes de inventario', 'REPORTES', 'Rotacion, productos sin movimiento, valorizado'),
    ('REPORTE_FINANCIERO', 'Reportes financieros',   'REPORTES', 'Antiguedad de cartera CxC y CxP, flujo de caja'),
    ('DASHBOARD_VER',      'Ver dashboard',          'DASHBOARD', 'Dashboard gerencial con KPIs en tiempo real')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO dayo.tb_r_rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM dayo.tb_m_rol r CROSS JOIN dayo.tb_m_permiso p
WHERE r.codigo = 'SUPER_ADMIN'
  AND p.codigo IN ('REPORTE_VENTAS', 'REPORTE_COMPRAS', 'REPORTE_INVENTARIO',
                    'REPORTE_FINANCIERO', 'DASHBOARD_VER')
ON CONFLICT DO NOTHING;

UPDATE dayo.tb_sistema_info SET valor = 'Fase 11' WHERE clave = 'app.fase';
UPDATE dayo.tb_sistema_info SET valor = '0.12.0' WHERE clave = 'app.version';
