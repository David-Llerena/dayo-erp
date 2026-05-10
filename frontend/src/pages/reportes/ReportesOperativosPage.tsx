import { useEffect, useState } from 'react';
import {
  Card, Tabs, Table, DatePicker, Button, Space, Typography, Row, Col, Statistic,
  message, Tag, Empty, InputNumber,
} from 'antd';
import { ReloadOutlined, FileSearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { reportesApi } from '../../api/reportes';
import type {
  ResumenVentas, VentasPorVendedor, VentasPorCliente, VentasPorProducto,
  ResumenCompras, ComprasPorProveedor, InventarioValorizado,
  RotacionProducto, ProductoSinMovimiento, StockBajo, AntiguedadCartera,
} from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;
const fmt = (v: number) => `$${Number(v || 0).toFixed(2)}`;

// ============ VENTAS ============
const TabVentas = () => {
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs()]);
  const [resumen, setResumen] = useState<ResumenVentas | null>(null);
  const [vendedores, setVendedores] = useState<VentasPorVendedor[]>([]);
  const [clientes, setClientes] = useState<VentasPorCliente[]>([]);
  const [productos, setProductos] = useState<VentasPorProducto[]>([]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    if (!rango?.[0] || !rango?.[1]) return;
    setLoading(true);
    const desde = rango[0].format('YYYY-MM-DD');
    const hasta = rango[1].format('YYYY-MM-DD');
    try {
      const [r, v, c, p] = await Promise.all([
        reportesApi.resumenVentas(desde, hasta),
        reportesApi.ventasPorVendedor(desde, hasta),
        reportesApi.ventasPorCliente(desde, hasta),
        reportesApi.ventasPorProducto(desde, hasta),
      ]);
      setResumen(r); setVendedores(v); setClientes(c); setProductos(p);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar} loading={loading}>Generar</Button>
      </Space>

      {resumen && (
        <Row gutter={16} style={{ marginBottom: 16 }}>
          <Col span={6}><Card><Statistic title="Ventas emitidas" value={resumen.cantidadVentas} /></Card></Col>
          <Col span={6}><Card><Statistic title="Total neto" value={resumen.totalNeto} precision={2} prefix="$" /></Card></Col>
          <Col span={6}><Card><Statistic title="Ticket promedio" value={resumen.ticketPromedio} precision={2} prefix="$" /></Card></Col>
          <Col span={6}><Card><Statistic title="Margen" value={resumen.margenPct} precision={1} suffix="%"
                                          valueStyle={{ color: resumen.margenPct >= 0 ? '#52c41a' : '#ff4d4f' }} /></Card></Col>
        </Row>
      )}

      <Tabs items={[
        { key: 'vend', label: `Por vendedor (${vendedores.length})`, children: (
          <Table dataSource={vendedores} rowKey="vendedorId" size="small" pagination={false}
                 columns={[
                   { title: 'Vendedor', dataIndex: 'vendedorNombre' },
                   { title: 'Ventas', dataIndex: 'cantidadVentas', width: 100, align: 'right' },
                   { title: 'Neto', dataIndex: 'totalNeto', width: 130, align: 'right', render: fmt },
                   { title: 'Utilidad', dataIndex: 'utilidad', width: 130, align: 'right',
                     render: (v: number) => <Text strong style={{ color: v >= 0 ? '#52c41a' : '#ff4d4f' }}>{fmt(v)}</Text> },
                 ]} />
        )},
        { key: 'cli', label: `Por cliente (${clientes.length})`, children: (
          <Table dataSource={clientes} rowKey="clienteId" size="small" pagination={{ pageSize: 20 }}
                 columns={[
                   { title: 'Identificacion', dataIndex: 'identificacion', width: 140,
                     render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Cliente', dataIndex: 'clienteNombre', ellipsis: true },
                   { title: 'Ventas', dataIndex: 'cantidadVentas', width: 80, align: 'right' },
                   { title: 'Total', dataIndex: 'totalNeto', width: 130, align: 'right',
                     render: (v: number) => <Text strong>{fmt(v)}</Text> },
                   { title: 'Ult. compra', dataIndex: 'ultimaCompra', width: 110,
                     render: (v) => v ? dayjs(v).format('DD/MM/YYYY') : '-' },
                 ]} />
        )},
        { key: 'prod', label: `Por producto (${productos.length})`, children: (
          <Table dataSource={productos} rowKey="productoId" size="small" pagination={{ pageSize: 20 }}
                 columns={[
                   { title: 'Codigo', dataIndex: 'codigo', width: 120,
                     render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Producto', dataIndex: 'nombre', ellipsis: true },
                   { title: 'Cantidad', dataIndex: 'cantidadVendida', width: 100, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Total', dataIndex: 'totalNeto', width: 130, align: 'right',
                     render: (v: number) => <Text strong>{fmt(v)}</Text> },
                   { title: 'Utilidad', dataIndex: 'utilidad', width: 130, align: 'right',
                     render: (v: number) => <Text style={{ color: v >= 0 ? '#52c41a' : '#ff4d4f' }}>{fmt(v)}</Text> },
                   { title: 'Margen', dataIndex: 'margenPct', width: 90, align: 'right',
                     render: (v: number) => `${Number(v).toFixed(1)}%` },
                 ]} />
        )},
      ]} />
    </div>
  );
};

// ============ COMPRAS ============
const TabCompras = () => {
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs()]);
  const [resumen, setResumen] = useState<ResumenCompras | null>(null);
  const [proveedores, setProveedores] = useState<ComprasPorProveedor[]>([]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    if (!rango?.[0] || !rango?.[1]) return;
    setLoading(true);
    const desde = rango[0].format('YYYY-MM-DD');
    const hasta = rango[1].format('YYYY-MM-DD');
    try {
      const [r, p] = await Promise.all([
        reportesApi.resumenCompras(desde, hasta),
        reportesApi.comprasPorProveedor(desde, hasta),
      ]);
      setResumen(r); setProveedores(p);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar} loading={loading}>Generar</Button>
      </Space>

      {resumen && (
        <Row gutter={16} style={{ marginBottom: 16 }}>
          <Col span={8}><Card><Statistic title="Compras aplicadas" value={resumen.cantidadCompras} /></Card></Col>
          <Col span={8}><Card><Statistic title="Subtotal" value={resumen.totalBruto} precision={2} prefix="$" /></Card></Col>
          <Col span={8}><Card><Statistic title="Total neto" value={resumen.totalNeto} precision={2} prefix="$" /></Card></Col>
        </Row>
      )}

      <Card title={`Compras por proveedor (${proveedores.length})`}>
        <Table dataSource={proveedores} rowKey="proveedorId" size="small" pagination={{ pageSize: 20 }}
               columns={[
                 { title: 'Identificacion', dataIndex: 'identificacion', width: 140,
                   render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                 { title: 'Proveedor', dataIndex: 'proveedorNombre', ellipsis: true },
                 { title: 'Compras', dataIndex: 'cantidadCompras', width: 100, align: 'right' },
                 { title: 'Total', dataIndex: 'totalNeto', width: 130, align: 'right',
                   render: (v: number) => <Text strong>{fmt(v)}</Text> },
                 { title: 'Ult. compra', dataIndex: 'ultimaCompra', width: 110,
                   render: (v) => v ? dayjs(v).format('DD/MM/YYYY') : '-' },
               ]} />
      </Card>
    </div>
  );
};

// ============ INVENTARIO ============
const TabInventario = () => {
  const [valorizado, setValorizado] = useState<InventarioValorizado[]>([]);
  const [rotacion, setRotacion] = useState<RotacionProducto[]>([]);
  const [sinMov, setSinMov] = useState<ProductoSinMovimiento[]>([]);
  const [stockBajo, setStockBajo] = useState<StockBajo[]>([]);
  const [diasMin, setDiasMin] = useState(60);
  const [rangoRot, setRangoRot] = useState<any>([dayjs().subtract(3, 'month'), dayjs()]);
  const [loading, setLoading] = useState(false);

  const cargarValorizado = async () => {
    setLoading(true);
    try { setValorizado(await reportesApi.inventarioValorizado()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  const cargarRotacion = async () => {
    if (!rangoRot?.[0] || !rangoRot?.[1]) return;
    setLoading(true);
    try {
      setRotacion(await reportesApi.rotacion(
        rangoRot[0].format('YYYY-MM-DD'), rangoRot[1].format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  const cargarSinMov = async () => {
    setLoading(true);
    try { setSinMov(await reportesApi.sinMovimiento(diasMin)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  const cargarStockBajo = async () => {
    setLoading(true);
    try { setStockBajo(await reportesApi.stockBajo()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargarValorizado(); cargarRotacion(); cargarSinMov(); cargarStockBajo(); }, []);

  const totalValorizado = valorizado.reduce((s, v) => s + Number(v.valorTotal), 0);
  const totalInmovilizado = sinMov.reduce((s, v) => s + Number(v.valorInmovilizado), 0);

  return (
    <Tabs items={[
      { key: 'val', label: `Valorizado (${valorizado.length})`, children: (
        <>
          <Card style={{ marginBottom: 16 }}>
            <Space>
              <Statistic title="Valor total inventario" value={totalValorizado} precision={2} prefix="$"
                          valueStyle={{ color: '#1677ff' }} />
              <Button icon={<ReloadOutlined />} onClick={cargarValorizado}>Actualizar</Button>
            </Space>
          </Card>
          <Table dataSource={valorizado} rowKey="productoId" size="small" pagination={{ pageSize: 30 }}
                 columns={[
                   { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Producto', dataIndex: 'nombre', ellipsis: true },
                   { title: 'Marca', dataIndex: 'marca', width: 110, render: (v) => v || '-' },
                   { title: 'Stock', dataIndex: 'stockTotal', width: 90, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Costo', dataIndex: 'costoPromedio', width: 100, align: 'right', render: fmt },
                   { title: 'Valor', dataIndex: 'valorTotal', width: 130, align: 'right',
                     render: (v: number) => <Text strong>{fmt(v)}</Text> },
                   { title: 'Margen', dataIndex: 'margenPct', width: 90, align: 'right',
                     render: (v: number) => `${Number(v).toFixed(1)}%` },
                 ]} />
        </>
      )},
      { key: 'rot', label: `Rotacion (${rotacion.length})`, children: (
        <>
          <Space style={{ marginBottom: 16 }}>
            <DatePicker.RangePicker value={rangoRot} onChange={setRangoRot} format="DD/MM/YYYY" />
            <Button type="primary" icon={<ReloadOutlined />} onClick={cargarRotacion}>Generar</Button>
          </Space>
          <Table dataSource={rotacion} rowKey="productoId" size="small" pagination={{ pageSize: 30 }}
                 columns={[
                   { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Producto', dataIndex: 'nombre', ellipsis: true },
                   { title: 'Stock', dataIndex: 'stockActual', width: 90, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Vendido', dataIndex: 'cantidadVendida', width: 100, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Rotacion', dataIndex: 'rotacion', width: 100, align: 'right',
                     render: (v: number) => <Text strong>{Number(v).toFixed(2)}</Text> },
                   { title: 'Dias inv.', dataIndex: 'diasInventario', width: 100, align: 'right' },
                 ]} />
        </>
      )},
      { key: 'sin', label: `Sin movimiento (${sinMov.length})`, children: (
        <>
          <Space style={{ marginBottom: 16 }}>
            <Text>Mostrar productos sin movimiento por más de:</Text>
            <InputNumber value={diasMin} onChange={(v) => setDiasMin(v || 60)} min={1} max={9999} addonAfter="dias" />
            <Button type="primary" icon={<ReloadOutlined />} onClick={cargarSinMov}>Generar</Button>
          </Space>
          <Card style={{ marginBottom: 16, background: '#fff7e6' }}>
            <Statistic title="Capital inmovilizado" value={totalInmovilizado} precision={2} prefix="$"
                        valueStyle={{ color: '#fa8c16' }} />
          </Card>
          <Table dataSource={sinMov} rowKey="productoId" size="small" pagination={{ pageSize: 20 }}
                 columns={[
                   { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Producto', dataIndex: 'nombre', ellipsis: true },
                   { title: 'Stock', dataIndex: 'stockActual', width: 90, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Valor', dataIndex: 'valorInmovilizado', width: 130, align: 'right',
                     render: (v: number) => <Text strong style={{ color: '#fa8c16' }}>{fmt(v)}</Text> },
                   { title: 'Ult. mov.', dataIndex: 'ultimoMovimiento', width: 120,
                     render: (v) => v ? dayjs(v).format('DD/MM/YYYY') : 'Nunca' },
                   { title: 'Dias', dataIndex: 'diasSinMovimiento', width: 80, align: 'right',
                     render: (v: number) => <Tag color={v > 180 ? 'red' : v > 90 ? 'orange' : 'default'}>{v}</Tag> },
                 ]} />
        </>
      )},
      { key: 'bajo', label: `Stock bajo (${stockBajo.length})`, children: (
        <>
          <Button icon={<ReloadOutlined />} onClick={cargarStockBajo} style={{ marginBottom: 16 }}>Actualizar</Button>
          <Table dataSource={stockBajo} rowKey="productoId" size="small" pagination={{ pageSize: 30 }}
                 columns={[
                   { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
                   { title: 'Producto', dataIndex: 'nombre', ellipsis: true },
                   { title: 'Stock', dataIndex: 'stockActual', width: 90, align: 'right',
                     render: (v: number) => <Text strong style={{ color: '#ff4d4f' }}>{Number(v).toFixed(0)}</Text> },
                   { title: 'Min', dataIndex: 'stockMinimo', width: 90, align: 'right',
                     render: (v: number) => Number(v).toFixed(0) },
                   { title: 'Faltante', dataIndex: 'faltante', width: 110, align: 'right',
                     render: (v: number) => <Tag color="red">{Number(v).toFixed(0)}</Tag> },
                 ]} />
        </>
      )},
    ]} />
  );
};

// ============ FINANCIERO ============
const TabFinanciero = () => {
  const [cxc, setCxc] = useState<AntiguedadCartera[]>([]);
  const [cxp, setCxp] = useState<AntiguedadCartera[]>([]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try {
      const [a, b] = await Promise.all([reportesApi.antiguedadCxC(), reportesApi.antiguedadCxP()]);
      setCxc(a); setCxp(b);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const totalesCxc = cxc.reduce((acc, c) => ({
    corr: acc.corr + Number(c.corriente), h30: acc.h30 + Number(c.hasta30),
    h60: acc.h60 + Number(c.hasta60), h90: acc.h90 + Number(c.hasta90),
    m90: acc.m90 + Number(c.mas90), tot: acc.tot + Number(c.total),
  }), { corr: 0, h30: 0, h60: 0, h90: 0, m90: 0, tot: 0 });

  const renderColAntiguedad = (titulo: string, data: AntiguedadCartera[]) => (
    <Card title={`${titulo} (${data.length})`} style={{ marginBottom: 16 }}>
      <Table dataSource={data} rowKey="entidadId" size="small" pagination={{ pageSize: 20 }}
             columns={[
               { title: 'Identif.', dataIndex: 'identificacion', width: 130,
                 render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
               { title: 'Nombre', dataIndex: 'nombre', ellipsis: true },
               { title: 'Corriente', dataIndex: 'corriente', width: 100, align: 'right',
                 render: (v: number) => v > 0 ? fmt(v) : '-' },
               { title: '1-30', dataIndex: 'hasta30', width: 100, align: 'right',
                 render: (v: number) => v > 0 ? <Text style={{ color: '#fa8c16' }}>{fmt(v)}</Text> : '-' },
               { title: '31-60', dataIndex: 'hasta60', width: 100, align: 'right',
                 render: (v: number) => v > 0 ? <Text style={{ color: '#fa541c' }}>{fmt(v)}</Text> : '-' },
               { title: '61-90', dataIndex: 'hasta90', width: 100, align: 'right',
                 render: (v: number) => v > 0 ? <Text style={{ color: '#ff4d4f' }}>{fmt(v)}</Text> : '-' },
               { title: '+90', dataIndex: 'mas90', width: 100, align: 'right',
                 render: (v: number) => v > 0 ? <Text strong style={{ color: '#ff4d4f' }}>{fmt(v)}</Text> : '-' },
               { title: 'Total', dataIndex: 'total', width: 120, align: 'right',
                 render: (v: number) => <Text strong>{fmt(v)}</Text> },
             ]} />
    </Card>
  );

  return (
    <>
      <Button icon={<ReloadOutlined />} onClick={cargar} loading={loading} style={{ marginBottom: 16 }}>
        Actualizar
      </Button>
      <Tabs items={[
        { key: 'cxc', label: `Antigüedad CxC ($${totalesCxc.tot.toFixed(2)})`,
          children: renderColAntiguedad('Cuentas por cobrar', cxc) },
        { key: 'cxp', label: `Antigüedad CxP`,
          children: renderColAntiguedad('Cuentas por pagar', cxp) },
      ]} />
    </>
  );
};

export const ReportesOperativosPage = () => {
  return (
    <div>
      <Title level={2}><FileSearchOutlined /> Reportes operativos</Title>
      <Tabs defaultActiveKey="ventas" items={[
        { key: 'ventas',     label: 'Ventas',     children: <TabVentas /> },
        { key: 'compras',    label: 'Compras',    children: <TabCompras /> },
        { key: 'inventario', label: 'Inventario', children: <TabInventario /> },
        { key: 'financiero', label: 'Financiero', children: <TabFinanciero /> },
      ]} />
    </div>
  );
};
