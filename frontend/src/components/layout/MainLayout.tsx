import { useMemo, useState } from 'react';
import { Layout, Menu, Avatar, Dropdown, Typography, Tag, theme, Button } from 'antd';
import type { MenuProps } from 'antd';
import {
  DashboardOutlined, TeamOutlined, SafetyOutlined, AuditOutlined,
  UserOutlined, LogoutOutlined, KeyOutlined, MenuFoldOutlined, MenuUnfoldOutlined,
  SettingOutlined, ShopOutlined, BranchesOutlined, DatabaseOutlined,
  DollarOutlined, BankOutlined, NumberOutlined, FileProtectOutlined, SlidersOutlined,
  AppstoreOutlined, TagsOutlined, ApartmentOutlined, ColumnHeightOutlined,
  CarOutlined, SolutionOutlined, ContactsOutlined, ContainerOutlined,
  InboxOutlined, FileTextOutlined, SwapOutlined, ScheduleOutlined,
  ShoppingCartOutlined, BankOutlined as BankCxpOutlined,
  ShoppingOutlined, WalletOutlined, FileDoneOutlined, BankOutlined as BankCxcOutlined,
  SafetyCertificateOutlined,
  ApiOutlined, CreditCardOutlined, NotificationOutlined,
  BankOutlined as BankBancoOutlined, LinkOutlined, AccountBookOutlined,
  CalendarOutlined, FileSearchOutlined,
  DashboardOutlined, BarChartOutlined,
} from '@ant-design/icons';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';

const { Header, Sider, Content } = Layout;
const { Text } = Typography;

interface LeafItem { type?: 'leaf'; key: string; icon: React.ReactNode; label: string; permiso?: string; }
interface GroupItem { type: 'group'; key: string; icon: React.ReactNode; label: string; children: LeafItem[]; }
type Item = LeafItem | GroupItem;

const ALL_ITEMS: Item[] = [
  { key: '/dashboard', icon: <DashboardOutlined />, label: 'Dashboard', permiso: 'DASHBOARD_VER' },
  { key: '/reportes',  icon: <BarChartOutlined />, label: 'Reportes',  permiso: 'REPORTE_VENTAS' },
  {
    type: 'group', key: 'maestros', icon: <ContainerOutlined />, label: 'Maestros',
    children: [
      { key: '/maestros/clientes',          icon: <ContactsOutlined />,    label: 'Clientes',          permiso: 'CLIENTE_VER' },
      { key: '/maestros/proveedores',       icon: <ShopOutlined />,        label: 'Proveedores',       permiso: 'PROVEEDOR_VER' },
      { key: '/maestros/vendedores',        icon: <SolutionOutlined />,    label: 'Vendedores',        permiso: 'VENDEDOR_VER' },
      { key: '/maestros/productos',         icon: <AppstoreOutlined />,    label: 'Productos',         permiso: 'PRODUCTO_VER' },
      { key: '/maestros/marcas-producto',   icon: <TagsOutlined />,        label: 'Marcas',            permiso: 'MAESTRO_PRODUCTO_GESTIONAR' },
      { key: '/maestros/categorias',        icon: <ApartmentOutlined />,   label: 'Categorias',        permiso: 'MAESTRO_PRODUCTO_GESTIONAR' },
      { key: '/maestros/unidades',          icon: <ColumnHeightOutlined />, label: 'Unidades de medida', permiso: 'MAESTRO_PRODUCTO_GESTIONAR' },
      { key: '/maestros/vehiculos',         icon: <CarOutlined />,         label: 'Vehiculos',         permiso: 'VEHICULO_GESTIONAR' },
    ]
  },
  {
    type: 'group', key: 'inventario', icon: <InboxOutlined />, label: 'Inventario',
    children: [
      { key: '/inventario/stock',         icon: <DatabaseOutlined />,    label: 'Stock por bodega',  permiso: 'INVENTARIO_VER' },
      { key: '/inventario/kardex',        icon: <FileTextOutlined />,    label: 'Kardex',            permiso: 'INVENTARIO_VER' },
      { key: '/inventario/movimientos',   icon: <SwapOutlined />,        label: 'Movimientos',       permiso: 'INVENTARIO_VER' },
      { key: '/inventario/toma-fisica',   icon: <ScheduleOutlined />,    label: 'Toma fisica',       permiso: 'INVENTARIO_VER' },
    ]
  },
  {
    type: 'group', key: 'compras', icon: <ShoppingCartOutlined />, label: 'Compras',
    children: [
      { key: '/compras',           icon: <ShoppingCartOutlined />, label: 'Compras',          permiso: 'COMPRA_VER' },
      { key: '/financiero/cxp',    icon: <BankCxpOutlined />,      label: 'Cuentas por pagar', permiso: 'CXP_VER' },
    ]
  },
  {
    type: 'group', key: 'ventas', icon: <ShoppingOutlined />, label: 'Ventas',
    children: [
      { key: '/ventas',              icon: <ShoppingOutlined />,  label: 'Ventas',           permiso: 'VENTA_VER' },
      { key: '/ventas/cotizaciones', icon: <FileDoneOutlined />,  label: 'Cotizaciones',     permiso: 'VENTA_VER' },
      { key: '/financiero/cxc',      icon: <BankCxcOutlined />,   label: 'Cuentas por cobrar', permiso: 'CXC_VER' },
    ]
  },
  {
    type: 'group', key: 'caja', icon: <WalletOutlined />, label: 'Caja',
    children: [
      { key: '/caja', icon: <WalletOutlined />, label: 'Mi caja', permiso: 'CAJA_OPERAR' },
    ]
  },
  {
    type: 'group', key: 'facturacion', icon: <FileProtectOutlined />, label: 'Facturacion electronica',
    children: [
      { key: '/facturacion/comprobantes', icon: <FileProtectOutlined />,      label: 'Comprobantes',  permiso: 'FACTURACION_VER' },
      { key: '/facturacion/certificado',  icon: <SafetyCertificateOutlined />, label: 'Certificado',   permiso: 'CERTIFICADO_GESTIONAR' },
    ]
  },
  {
    type: 'group', key: 'pagos', icon: <CreditCardOutlined />, label: 'Pagos en linea',
    children: [
      { key: '/pagos/pasarelas',     icon: <ApiOutlined />,          label: 'Pasarelas',      permiso: 'PAGOS_VER' },
      { key: '/pagos/ordenes',       icon: <CreditCardOutlined />,   label: 'Ordenes de pago', permiso: 'PAGOS_VER' },
      { key: '/pagos/conciliacion',  icon: <SwapOutlined />,         label: 'Conciliacion',   permiso: 'PAGOS_VER' },
      { key: '/pagos/webhooks',      icon: <NotificationOutlined />, label: 'Webhooks',       permiso: 'PAGOS_VER' },
    ]
  },
  {
    type: 'group', key: 'bancos', icon: <BankBancoOutlined />, label: 'Bancos',
    children: [
      { key: '/bancos/cuentas',       icon: <AccountBookOutlined />, label: 'Cuentas bancarias',   permiso: 'BANCO_VER' },
      { key: '/bancos/movimientos',   icon: <SwapOutlined />,         label: 'Movimientos',         permiso: 'BANCO_VER' },
      { key: '/bancos/conciliaciones',icon: <LinkOutlined />,         label: 'Conciliacion bancaria', permiso: 'BANCO_VER' },
    ]
  },
  {
    type: 'group', key: 'contabilidad', icon: <FileSearchOutlined />, label: 'Contabilidad',
    children: [
      { key: '/contabilidad/plan-cuentas', icon: <AccountBookOutlined />, label: 'Plan de cuentas',     permiso: 'CONTABILIDAD_VER' },
      { key: '/contabilidad/asientos',     icon: <FileTextOutlined />,    label: 'Asientos',            permiso: 'CONTABILIDAD_VER' },
      { key: '/contabilidad/periodos',     icon: <CalendarOutlined />,    label: 'Periodos',            permiso: 'CONTABILIDAD_VER' },
      { key: '/contabilidad/reportes',     icon: <FileSearchOutlined />,  label: 'Reportes contables',  permiso: 'CONTABILIDAD_VER' },
    ]
  },
  {
    type: 'group', key: 'configuracion', icon: <SettingOutlined />, label: 'Configuracion',
    children: [
      { key: '/configuracion/empresa',           icon: <ShopOutlined />,         label: 'Empresa',          permiso: 'EMPRESA_CONFIGURAR' },
      { key: '/configuracion/sucursales',        icon: <BranchesOutlined />,     label: 'Sucursales',       permiso: 'SUCURSAL_GESTIONAR' },
      { key: '/configuracion/bodegas',           icon: <DatabaseOutlined />,     label: 'Bodegas',          permiso: 'BODEGA_GESTIONAR' },
      { key: '/configuracion/cajas',             icon: <DollarOutlined />,       label: 'Cajas',            permiso: 'CAJA_GESTIONAR' },
      { key: '/configuracion/establecimientos',  icon: <BankOutlined />,         label: 'Establecimientos', permiso: 'ESTABLECIMIENTO_GESTIONAR' },
      { key: '/configuracion/secuenciales',      icon: <NumberOutlined />,       label: 'Secuenciales',     permiso: 'SECUENCIAL_VER' },
      { key: '/configuracion/firma',             icon: <FileProtectOutlined />,  label: 'Firma electronica',permiso: 'FIRMA_GESTIONAR' },
      { key: '/configuracion/parametros',        icon: <SlidersOutlined />,      label: 'Parametros',       permiso: 'PARAMETRO_VER' },
    ]
  },
  {
    type: 'group', key: 'admin', icon: <SafetyOutlined />, label: 'Administracion',
    children: [
      { key: '/admin/usuarios',  icon: <TeamOutlined />,   label: 'Usuarios',  permiso: 'USUARIO_VER' },
      { key: '/admin/roles',     icon: <SafetyOutlined />, label: 'Roles',     permiso: 'ROL_VER' },
      { key: '/admin/auditoria', icon: <AuditOutlined />,  label: 'Auditoria', permiso: 'AUDITORIA_VER' },
    ]
  },
];

export const MainLayout = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { usuario, hasPermiso, logout } = useAuth();
  const [collapsed, setCollapsed] = useState(false);
  const { token } = theme.useToken();

  const menuItems: MenuProps['items'] = useMemo(() => {
    const result: MenuProps['items'] = [];
    for (const it of ALL_ITEMS) {
      if (!('type' in it) || it.type === 'leaf' || it.type === undefined) {
        const leaf = it as LeafItem;
        if (!leaf.permiso || hasPermiso(leaf.permiso)) {
          result.push({ key: leaf.key, icon: leaf.icon, label: leaf.label });
        }
      } else {
        const group = it as GroupItem;
        const visibles = group.children.filter(c => !c.permiso || hasPermiso(c.permiso));
        if (visibles.length > 0) {
          result.push({
            key: group.key, icon: group.icon, label: group.label,
            children: visibles.map(c => ({ key: c.key, icon: c.icon, label: c.label })),
          });
        }
      }
    }
    return result;
  }, [usuario]);

  const openKeys = useMemo(() => {
    for (const it of ALL_ITEMS) {
      if ('type' in it && it.type === 'group') {
        if ((it as GroupItem).children.some(c => location.pathname.startsWith(c.key))) {
          return [it.key];
        }
      }
    }
    return [];
  }, [location.pathname]);

  const handleLogout = () => { logout(); navigate('/login', { replace: true }); };

  const userMenu = {
    items: [
      { key: 'perfil',   icon: <UserOutlined />,   label: 'Mi perfil',          onClick: () => navigate('/perfil') },
      { key: 'password', icon: <KeyOutlined />,    label: 'Cambiar contrasena', onClick: () => navigate('/cambiar-password') },
      { type: 'divider' as const },
      { key: 'logout',   icon: <LogoutOutlined />, label: 'Cerrar sesion',      onClick: handleLogout },
    ],
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed} theme="dark"
             style={{ position: 'sticky', top: 0, height: '100vh', overflow: 'auto' }}>
        <div style={{
          height: 64, color: 'white', display: 'flex', alignItems: 'center',
          justifyContent: 'center', fontSize: collapsed ? 16 : 20, fontWeight: 700, letterSpacing: 1,
        }}>
          {collapsed ? 'D' : 'DAYO ERP'}
        </div>
        <Menu
          theme="dark" mode="inline"
          selectedKeys={[location.pathname]}
          defaultOpenKeys={openKeys}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>

      <Layout>
        <Header style={{
          background: token.colorBgContainer, padding: '0 16px',
          display: 'flex', alignItems: 'center', justifyContent: 'space-between',
          borderBottom: `1px solid ${token.colorBorderSecondary}`,
        }}>
          <Button type="text" icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
                  onClick={() => setCollapsed(!collapsed)} style={{ fontSize: 16 }} />

          <Dropdown menu={userMenu} placement="bottomRight">
            <div style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 8 }}>
              <Avatar style={{ background: token.colorPrimary }} icon={<UserOutlined />} />
              <div style={{ display: 'flex', flexDirection: 'column', lineHeight: 1.2 }}>
                <Text strong>{usuario?.nombres} {usuario?.apellidos}</Text>
                <Text type="secondary" style={{ fontSize: 12 }}>
                  {usuario?.roles?.map((r) => (<Tag key={r} color="blue" style={{ marginRight: 4 }}>{r}</Tag>))}
                </Text>
              </div>
            </div>
          </Dropdown>
        </Header>

        <Content style={{ padding: 24, background: '#f5f5f5' }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
};
