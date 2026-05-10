import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { App as AntApp } from 'antd';
import { AuthGuard } from './components/auth/AuthGuard';
import { MainLayout } from './components/layout/MainLayout';
import { LoginPage } from './pages/LoginPage';
import { CambiarPasswordPage } from './pages/CambiarPasswordPage';
import { DashboardPage } from './pages/DashboardPage';
import { PerfilPage } from './pages/PerfilPage';
import { UsuariosPage } from './pages/admin/UsuariosPage';
import { RolesPage } from './pages/admin/RolesPage';
import { AuditoriaPage } from './pages/admin/AuditoriaPage';

// Configuracion (Fase 2)
import { EmpresaPage }           from './pages/configuracion/EmpresaPage';
import { SucursalesPage }        from './pages/configuracion/SucursalesPage';
import { BodegasPage }           from './pages/configuracion/BodegasPage';
import { CajasPage }             from './pages/configuracion/CajasPage';
import { EstablecimientosPage }  from './pages/configuracion/EstablecimientosPage';
import { SecuencialesPage }      from './pages/configuracion/SecuencialesPage';
import { FirmaPage }             from './pages/configuracion/FirmaPage';
import { ParametrosPage }        from './pages/configuracion/ParametrosPage';

// Maestros (Fase 3)
import { ClientesPage }           from './pages/maestros/ClientesPage';
import { ProveedoresPage }        from './pages/maestros/ProveedoresPage';
import { VendedoresPage }         from './pages/maestros/VendedoresPage';
import { ProductosPage }          from './pages/maestros/ProductosPage';
import { MarcasProductoPage }     from './pages/maestros/MarcasProductoPage';
import { CategoriasProductoPage } from './pages/maestros/CategoriasProductoPage';
import { UnidadesMedidaPage }     from './pages/maestros/UnidadesMedidaPage';
import { VehiculosPage }          from './pages/maestros/VehiculosPage';

// Inventario (Fase 4)
import { StockPage }        from './pages/inventario/StockPage';
import { KardexPage }       from './pages/inventario/KardexPage';
import { MovimientosPage }  from './pages/inventario/MovimientosPage';
import { TomaFisicaPage }   from './pages/inventario/TomaFisicaPage';

// Compras (Fase 5)
import { ComprasPage }      from './pages/compras/ComprasPage';
import { CxpPage }          from './pages/financiero/CxpPage';

// Ventas + Caja (Fase 6)
import { VentasPage }       from './pages/ventas/VentasPage';
import { CotizacionesPage } from './pages/ventas/CotizacionesPage';
import { CxcPage }          from './pages/financiero/CxcPage';
import { CajaPage }         from './pages/caja/CajaPage';

// Facturacion electronica (Fase 7)
import { ComprobantesPage } from './pages/facturacion/ComprobantesPage';
import { CertificadoPage }  from './pages/facturacion/CertificadoPage';

// Pagos en linea (Fase 8)
import { PasarelasPage }    from './pages/pagos/PasarelasPage';
import { OrdenesPagoPage }  from './pages/pagos/OrdenesPagoPage';
import { ConciliacionPage } from './pages/pagos/ConciliacionPage';
import { WebhooksPage }     from './pages/pagos/WebhooksPage';
import { PagoPublicoPage }  from './pages/publico/PagoPublicoPage';

// Bancos (Fase 9)
import { CuentasBancariasPage }     from './pages/bancos/CuentasBancariasPage';
import { MovimientosBancariosPage } from './pages/bancos/MovimientosBancariosPage';
import { ConciliacionBancariaPage } from './pages/bancos/ConciliacionBancariaPage';

// Contabilidad (Fase 10)
import { PlanCuentasPage }         from './pages/contabilidad/PlanCuentasPage';
import { AsientosPage }            from './pages/contabilidad/AsientosPage';
import { PeriodosContablesPage }   from './pages/contabilidad/PeriodosContablesPage';
import { ReportesContablesPage }   from './pages/contabilidad/ReportesContablesPage';

// Reportes y Dashboard (Fase 11)
import { DashboardPage }           from './pages/dashboard/DashboardPage';
import { ReportesOperativosPage }  from './pages/reportes/ReportesOperativosPage';

function App() {
  return (
    <AntApp>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />

          {/* Pago publico (Fase 8) - SIN autenticacion */}
          <Route path="/pagar/:token" element={<PagoPublicoPage />} />

          <Route path="/cambiar-password" element={
            <AuthGuard><CambiarPasswordPage /></AuthGuard>
          } />

          <Route element={<AuthGuard><MainLayout /></AuthGuard>}>
            <Route index element={<DashboardPage />} />
            <Route path="/perfil" element={<PerfilPage />} />

            {/* Maestros */}
            <Route path="/maestros/clientes" element={
              <AuthGuard permiso="CLIENTE_VER"><ClientesPage /></AuthGuard>
            } />
            <Route path="/maestros/proveedores" element={
              <AuthGuard permiso="PROVEEDOR_VER"><ProveedoresPage /></AuthGuard>
            } />
            <Route path="/maestros/vendedores" element={
              <AuthGuard permiso="VENDEDOR_VER"><VendedoresPage /></AuthGuard>
            } />
            <Route path="/maestros/productos" element={
              <AuthGuard permiso="PRODUCTO_VER"><ProductosPage /></AuthGuard>
            } />
            <Route path="/maestros/marcas-producto" element={
              <AuthGuard permiso="MAESTRO_PRODUCTO_GESTIONAR"><MarcasProductoPage /></AuthGuard>
            } />
            <Route path="/maestros/categorias" element={
              <AuthGuard permiso="MAESTRO_PRODUCTO_GESTIONAR"><CategoriasProductoPage /></AuthGuard>
            } />
            <Route path="/maestros/unidades" element={
              <AuthGuard permiso="MAESTRO_PRODUCTO_GESTIONAR"><UnidadesMedidaPage /></AuthGuard>
            } />
            <Route path="/maestros/vehiculos" element={
              <AuthGuard permiso="VEHICULO_GESTIONAR"><VehiculosPage /></AuthGuard>
            } />

            {/* Inventario */}
            <Route path="/inventario/stock" element={
              <AuthGuard permiso="INVENTARIO_VER"><StockPage /></AuthGuard>
            } />
            <Route path="/inventario/kardex" element={
              <AuthGuard permiso="INVENTARIO_VER"><KardexPage /></AuthGuard>
            } />
            <Route path="/inventario/movimientos" element={
              <AuthGuard permiso="INVENTARIO_VER"><MovimientosPage /></AuthGuard>
            } />
            <Route path="/inventario/toma-fisica" element={
              <AuthGuard permiso="INVENTARIO_VER"><TomaFisicaPage /></AuthGuard>
            } />

            {/* Compras */}
            <Route path="/compras" element={
              <AuthGuard permiso="COMPRA_VER"><ComprasPage /></AuthGuard>
            } />
            <Route path="/financiero/cxp" element={
              <AuthGuard permiso="CXP_VER"><CxpPage /></AuthGuard>
            } />

            {/* Ventas (Fase 6) */}
            <Route path="/ventas" element={
              <AuthGuard permiso="VENTA_VER"><VentasPage /></AuthGuard>
            } />
            <Route path="/ventas/cotizaciones" element={
              <AuthGuard permiso="VENTA_VER"><CotizacionesPage /></AuthGuard>
            } />
            <Route path="/financiero/cxc" element={
              <AuthGuard permiso="CXC_VER"><CxcPage /></AuthGuard>
            } />
            <Route path="/caja" element={
              <AuthGuard permiso="CAJA_OPERAR"><CajaPage /></AuthGuard>
            } />

            {/* Facturacion electronica (Fase 7) */}
            <Route path="/facturacion/comprobantes" element={
              <AuthGuard permiso="FACTURACION_VER"><ComprobantesPage /></AuthGuard>
            } />
            <Route path="/facturacion/certificado" element={
              <AuthGuard permiso="CERTIFICADO_GESTIONAR"><CertificadoPage /></AuthGuard>
            } />

            {/* Pagos en linea (Fase 8) */}
            <Route path="/pagos/pasarelas" element={
              <AuthGuard permiso="PAGOS_VER"><PasarelasPage /></AuthGuard>
            } />
            <Route path="/pagos/ordenes" element={
              <AuthGuard permiso="PAGOS_VER"><OrdenesPagoPage /></AuthGuard>
            } />
            <Route path="/pagos/conciliacion" element={
              <AuthGuard permiso="PAGOS_VER"><ConciliacionPage /></AuthGuard>
            } />
            <Route path="/pagos/webhooks" element={
              <AuthGuard permiso="PAGOS_VER"><WebhooksPage /></AuthGuard>
            } />

            {/* Bancos (Fase 9) */}
            <Route path="/bancos/cuentas" element={
              <AuthGuard permiso="BANCO_VER"><CuentasBancariasPage /></AuthGuard>
            } />
            <Route path="/bancos/movimientos" element={
              <AuthGuard permiso="BANCO_VER"><MovimientosBancariosPage /></AuthGuard>
            } />
            <Route path="/bancos/conciliaciones" element={
              <AuthGuard permiso="BANCO_VER"><ConciliacionBancariaPage /></AuthGuard>
            } />

            {/* Contabilidad (Fase 10) */}
            <Route path="/contabilidad/plan-cuentas" element={
              <AuthGuard permiso="CONTABILIDAD_VER"><PlanCuentasPage /></AuthGuard>
            } />
            <Route path="/contabilidad/asientos" element={
              <AuthGuard permiso="CONTABILIDAD_VER"><AsientosPage /></AuthGuard>
            } />
            <Route path="/contabilidad/periodos" element={
              <AuthGuard permiso="CONTABILIDAD_VER"><PeriodosContablesPage /></AuthGuard>
            } />
            <Route path="/contabilidad/reportes" element={
              <AuthGuard permiso="CONTABILIDAD_VER"><ReportesContablesPage /></AuthGuard>
            } />

            {/* Dashboard y Reportes (Fase 11) */}
            <Route path="/dashboard" element={
              <AuthGuard permiso="DASHBOARD_VER"><DashboardPage /></AuthGuard>
            } />
            <Route path="/reportes" element={
              <AuthGuard permiso="REPORTE_VENTAS"><ReportesOperativosPage /></AuthGuard>
            } />

            {/* Configuracion */}
            <Route path="/configuracion/empresa" element={
              <AuthGuard permiso="EMPRESA_CONFIGURAR"><EmpresaPage /></AuthGuard>
            } />
            <Route path="/configuracion/sucursales" element={
              <AuthGuard permiso="SUCURSAL_GESTIONAR"><SucursalesPage /></AuthGuard>
            } />
            <Route path="/configuracion/bodegas" element={
              <AuthGuard permiso="BODEGA_GESTIONAR"><BodegasPage /></AuthGuard>
            } />
            <Route path="/configuracion/cajas" element={
              <AuthGuard permiso="CAJA_GESTIONAR"><CajasPage /></AuthGuard>
            } />
            <Route path="/configuracion/establecimientos" element={
              <AuthGuard permiso="ESTABLECIMIENTO_GESTIONAR"><EstablecimientosPage /></AuthGuard>
            } />
            <Route path="/configuracion/secuenciales" element={
              <AuthGuard permiso="SECUENCIAL_VER"><SecuencialesPage /></AuthGuard>
            } />
            <Route path="/configuracion/firma" element={
              <AuthGuard permiso="FIRMA_GESTIONAR"><FirmaPage /></AuthGuard>
            } />
            <Route path="/configuracion/parametros" element={
              <AuthGuard permiso="PARAMETRO_VER"><ParametrosPage /></AuthGuard>
            } />

            {/* Administracion */}
            <Route path="/admin/usuarios" element={
              <AuthGuard permiso="USUARIO_VER"><UsuariosPage /></AuthGuard>
            } />
            <Route path="/admin/roles" element={
              <AuthGuard permiso="ROL_VER"><RolesPage /></AuthGuard>
            } />
            <Route path="/admin/auditoria" element={
              <AuthGuard permiso="AUDITORIA_VER"><AuditoriaPage /></AuthGuard>
            } />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AntApp>
  );
}

export default App;
