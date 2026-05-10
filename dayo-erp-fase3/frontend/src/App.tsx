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

function App() {
  return (
    <AntApp>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />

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
