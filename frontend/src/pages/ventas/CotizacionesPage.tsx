import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Popconfirm, Row, Col, Statistic, Divider,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, CloseOutlined, ReloadOutlined, FileTextOutlined, DeleteOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cotizacionesApi } from '../../api/ventas';
import { bodegasApi, catalogosApi } from '../../api/configuracion';
import { vendedoresApi } from '../../api/maestros';
import { SelectorCliente } from '../../components/maestros/SelectorCliente';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Cotizacion, Bodega, Vendedor, CatalogoItem, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

interface LineaForm {
  productoId?: number;
  cantidad?: number;
  precioUnitario?: number;
  descuentoPorcentaje?: number;
  ivaTarifaId?: number;
  ivaPorcentaje?: number;
}

const estadoTag = (e: string) => {
  const map: Record<string, { color: string; label: string }> = {
    VIGENTE:    { color: 'blue',   label: 'Vigente' },
    CONVERTIDA: { color: 'green',  label: 'Convertida' },
    EXPIRADA:   { color: 'orange', label: 'Expirada' },
    ANULADA:    { color: 'red',    label: 'Anulada' },
  };
  const m = map[e] || { color: 'default', label: e };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const CotizacionesPage = () => {
  const [data, setData] = useState<Page<Cotizacion>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>('VIGENTE');
  const [filtroCliente, setFiltroCliente] = useState<number | undefined>();

  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [vendedores, setVendedores] = useState<Vendedor[]>([]);
  const [tarifasIva, setTarifasIva] = useState<CatalogoItem[]>([]);

  const [openModal, setOpenModal] = useState(false);
  const [form] = Form.useForm();
  const [lineas, setLineas] = useState<LineaForm[]>([{}]);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [cotSel, setCotSel] = useState<Cotizacion | null>(null);

  useEffect(() => {
    bodegasApi.listar().then(setBodegas);
    vendedoresApi.listar().then(setVendedores);
    catalogosApi.tarifasImpuesto().then(t => setTarifasIva(t.filter((x: any) => x.tipoImpuesto === '2')));
  }, []);

  const cargar = async () => {
    setLoading(true);
    try { setData(await cotizacionesApi.buscar(filtroCliente, filtroEstado, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroEstado, filtroCliente]);

  const abrirCrear = () => {
    form.resetFields();
    form.setFieldsValue({
      fecha: dayjs(), fechaValidez: dayjs().add(15, 'day'),
      bodegaId: bodegas[0]?.id,
    });
    setLineas([{}]);
    setOpenModal(true);
  };

  const verDetalle = (c: Cotizacion) => { setCotSel(c); setDrawerOpen(true); };

  const anular = async (id: number) => {
    try {
      await cotizacionesApi.anular(id);
      message.success('Cotizacion anulada');
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const agregarLinea = () => setLineas([...lineas, {}]);
  const quitarLinea = (i: number) => setLineas(lineas.filter((_, idx) => idx !== i));
  const actualizarLinea = (i: number, campo: keyof LineaForm, valor: any) => {
    const nuevas = [...lineas];
    nuevas[i] = { ...nuevas[i], [campo]: valor };
    setLineas(nuevas);
  };

  const calcularTotales = () => {
    let subtotal = 0, descuento = 0, baseIva = 0, baseNoIva = 0, iva = 0;
    for (const l of lineas) {
      if (!l.productoId || !l.cantidad || l.precioUnitario == null) continue;
      const sub = l.cantidad * l.precioUnitario;
      const desc = sub * (l.descuentoPorcentaje || 0) / 100;
      const neto = sub - desc;
      const ivaP = l.ivaPorcentaje || 0;
      const ivaV = neto * ivaP / 100;
      subtotal += sub; descuento += desc;
      if (ivaP > 0) baseIva += neto; else baseNoIva += neto;
      iva += ivaV;
    }
    return { subtotal, descuento, iva, total: baseIva + baseNoIva + iva };
  };
  const totales = calcularTotales();

  const guardar = async () => {
    const v = await form.validateFields();
    const detallesValidos = lineas.filter(l => l.productoId && l.cantidad && l.precioUnitario != null);
    if (detallesValidos.length === 0) { message.error('Agrega al menos una linea'); return; }

    const detalles = detallesValidos.map(l => ({
      productoId: l.productoId, cantidad: l.cantidad, precioUnitario: l.precioUnitario,
      descuentoPorcentaje: l.descuentoPorcentaje || 0,
      ivaTarifaId: l.ivaTarifaId, ivaPorcentaje: l.ivaPorcentaje || 0,
    }));

    try {
      await cotizacionesApi.crear({
        clienteId: v.clienteId, vendedorId: v.vendedorId, bodegaId: v.bodegaId,
        fecha: v.fecha.format('YYYY-MM-DD'),
        fechaValidez: v.fechaValidez.format('YYYY-MM-DD'),
        observacion: v.observacion,
        detalles,
      });
      message.success('Cotizacion creada');
      setOpenModal(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Cotizacion> = [
    { title: 'Numero', dataIndex: 'numero', width: 110, render: (v) => <Text code>{v}</Text> },
    { title: 'Cliente', key: 'c', render: (_, c) => `${c.clienteIdentif} - ${c.clienteNombre}`, ellipsis: true },
    { title: 'Fecha', dataIndex: 'fecha', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Validez', dataIndex: 'fechaValidez', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Total', dataIndex: 'total', width: 110, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Estado', dataIndex: 'estado', width: 120, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, c) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(c)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><FileTextOutlined /> Cotizaciones</Title>

      <Card extra={
        <Space>
          <SelectorCliente value={filtroCliente} onChange={setFiltroCliente}
                            placeholder="Filtrar cliente" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'VIGENTE',    label: 'Vigentes' },
                    { value: 'CONVERTIDA', label: 'Convertidas' },
                    { value: 'EXPIRADA',   label: 'Expiradas' },
                    { value: 'ANULADA',    label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="VENTA_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva cotizacion</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      {/* Modal crear */}
      <Modal title="Nueva cotizacion" open={openModal} onOk={guardar} onCancel={() => setOpenModal(false)}
             destroyOnClose width={1100} okText="Crear">
        <Form form={form} layout="vertical">
          <Row gutter={12}>
            <Col span={10}>
              <Form.Item name="clienteId" label="Cliente" rules={[{ required: true }]}>
                <SelectorCliente />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="vendedorId" label="Vendedor">
                <Select allowClear options={vendedores.filter(v => v.activo)
                  .map(v => ({ value: v.id, label: v.razonSocial }))} />
              </Form.Item>
            </Col>
            <Col span={4}>
              <Form.Item name="bodegaId" label="Bodega" rules={[{ required: true }]}>
                <Select options={bodegas.map(b => ({ value: b.id, label: b.codigo }))} />
              </Form.Item>
            </Col>
            <Col span={4}>
              <Form.Item name="fecha" label="Fecha">
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={12}>
            <Col span={6}>
              <Form.Item name="fechaValidez" label="Valida hasta" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={18}>
              <Form.Item name="observacion" label="Observacion">
                <Input />
              </Form.Item>
            </Col>
          </Row>

          <Divider style={{ margin: '12px 0' }} />
          <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between' }}>
            <Text strong>Productos</Text>
            <Button size="small" type="dashed" icon={<PlusOutlined />} onClick={agregarLinea}>Agregar</Button>
          </div>

          <Table dataSource={lineas} pagination={false} size="small" rowKey={(_, i) => String(i)}
                 columns={[
                   { title: 'Producto', width: 280, render: (_, l, i) => (
                     <SelectorProducto value={l.productoId}
                                        onChange={(id, prod) => {
                                          actualizarLinea(i, 'productoId', id);
                                          if (prod) actualizarLinea(i, 'precioUnitario', Number(prod.precioMinorista || 0));
                                        }}
                                        style={{ width: '100%' }} />
                   )},
                   { title: 'Cant.', width: 80, render: (_, l, i) => (
                     <InputNumber min={0.0001} step={1} style={{ width: '100%' }}
                                   value={l.cantidad} onChange={(v) => actualizarLinea(i, 'cantidad', v)} />
                   )},
                   { title: 'Precio', width: 110, render: (_, l, i) => (
                     <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$"
                                   value={l.precioUnitario}
                                   onChange={(v) => actualizarLinea(i, 'precioUnitario', v)} />
                   )},
                   { title: '% Desc', width: 75, render: (_, l, i) => (
                     <InputNumber min={0} max={100} step={1} style={{ width: '100%' }}
                                   value={l.descuentoPorcentaje}
                                   onChange={(v) => actualizarLinea(i, 'descuentoPorcentaje', v)} />
                   )},
                   { title: 'IVA', width: 110, render: (_, l, i) => (
                     <Select style={{ width: '100%' }} value={l.ivaTarifaId} placeholder="IVA"
                             onChange={(id) => {
                               const t = tarifasIva.find((x: any) => x.id === id);
                               actualizarLinea(i, 'ivaTarifaId', id);
                               actualizarLinea(i, 'ivaPorcentaje', t ? Number((t as any).porcentaje) : 0);
                             }}
                             options={tarifasIva.map((t: any) => ({ value: t.id, label: t.descripcion }))}
                             allowClear />
                   )},
                   { title: 'Total', width: 100, align: 'right', render: (_, l) => {
                     const sub = (l.cantidad || 0) * (l.precioUnitario || 0);
                     const neto = sub * (1 - (l.descuentoPorcentaje || 0) / 100);
                     return `$${(neto * (1 + (l.ivaPorcentaje || 0) / 100)).toFixed(2)}`;
                   }},
                   { title: '', width: 40, render: (_, __, i) => (
                     <Button size="small" icon={<DeleteOutlined />} danger
                              disabled={lineas.length === 1}
                              onClick={() => quitarLinea(i)} />
                   )},
                 ]} />

          <Row gutter={16} style={{ marginTop: 16, padding: 16, background: '#fafafa', borderRadius: 4 }}>
            <Col span={6}><Statistic title="Subtotal" value={totales.subtotal} precision={2} prefix="$" /></Col>
            <Col span={6}><Statistic title="Descuento" value={totales.descuento} precision={2} prefix="$" /></Col>
            <Col span={6}><Statistic title="IVA" value={totales.iva} precision={2} prefix="$" /></Col>
            <Col span={6}><Statistic title="Total" value={totales.total} precision={2} prefix="$"
                                       valueStyle={{ color: '#1677ff', fontWeight: 700 }} /></Col>
          </Row>
        </Form>
      </Modal>

      {/* Drawer detalle */}
      <Drawer title={cotSel ? `Cotizacion ${cotSel.numero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={900}
              extra={cotSel && cotSel.estado === 'VIGENTE' && (
                <PermissionGate permiso="VENTA_GESTIONAR">
                  <Popconfirm title="Anular cotizacion?" onConfirm={() => anular(cotSel.id)}
                              okText="Anular" cancelText="No" okButtonProps={{ danger: true }}>
                    <Button danger icon={<CloseOutlined />}>Anular</Button>
                  </Popconfirm>
                </PermissionGate>
              )}>
        {cotSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado">{estadoTag(cotSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Total">${Number(cotSel.total).toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="Cliente" span={2}>{cotSel.clienteIdentif} - {cotSel.clienteNombre}</Descriptions.Item>
              <Descriptions.Item label="Vendedor">{cotSel.vendedorNombre || '-'}</Descriptions.Item>
              <Descriptions.Item label="Bodega">{cotSel.bodegaNombre}</Descriptions.Item>
              <Descriptions.Item label="Fecha">{dayjs(cotSel.fecha).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Validez">{dayjs(cotSel.fechaValidez).format('DD/MM/YYYY')}</Descriptions.Item>
              {cotSel.ventaId && (
                <Descriptions.Item label="Venta convertida" span={2}>
                  <Tag color="green">Venta #{cotSel.ventaId}</Tag>
                </Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Productos</Title>
            <Table dataSource={cotSel.detalles} rowKey="id" pagination={false} size="small"
                   columns={[
                     { title: 'Codigo', dataIndex: 'productoCodigo', width: 100, render: (v) => <Text code>{v}</Text> },
                     { title: 'Producto', dataIndex: 'productoNombre' },
                     { title: 'Cant.', dataIndex: 'cantidad', width: 80, align: 'right',
                       render: (v: number) => Number(v).toFixed(2) },
                     { title: 'Precio', dataIndex: 'precioUnitario', width: 100, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(4)}` },
                     { title: 'Total', dataIndex: 'total', width: 100, align: 'right',
                       render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
                   ]} />
          </>
        )}
      </Drawer>
    </div>
  );
};
