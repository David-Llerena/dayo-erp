import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Popconfirm, Row, Col, Alert, Statistic, Divider,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, CloseOutlined, ReloadOutlined, ShoppingOutlined,
  DeleteOutlined, FileSyncOutlined, FileProtectOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { ventasApi, notasCreditoApi } from '../../api/ventas';
import { comprobantesApi } from '../../api/facturacion';
import { cajaApi } from '../../api/caja';
import { bodegasApi, catalogosApi } from '../../api/configuracion';
import { vendedoresApi } from '../../api/maestros';
import { SelectorCliente } from '../../components/maestros/SelectorCliente';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type {
  Venta, Bodega, Vendedor, CatalogoItem, Page, AperturaCaja, NotaCredito,
} from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const FORMAS_PAGO = [
  { value: 'EFECTIVO', label: 'Efectivo' },
  { value: 'TARJETA', label: 'Tarjeta' },
  { value: 'TRANSFERENCIA', label: 'Transferencia' },
  { value: 'CHEQUE', label: 'Cheque' },
];

interface LineaForm {
  productoId?: number;
  productoCodigo?: string;
  productoNombre?: string;
  cantidad?: number;
  precioUnitario?: number;
  descuentoPorcentaje?: number;
  ivaTarifaId?: number;
  ivaPorcentaje?: number;
}

interface PagoForm {
  formaPago?: string;
  monto?: number;
  referencia?: string;
}

const estadoTag = (e: string) => {
  const map: Record<string, { color: string; label: string }> = {
    EMITIDA:  { color: 'green',  label: 'Emitida' },
    ANULADA:  { color: 'red',    label: 'Anulada' },
    DEVUELTA: { color: 'orange', label: 'Devuelta' },
  };
  const m = map[e] || { color: 'default', label: e };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const VentasPage = () => {
  const [data, setData] = useState<Page<Venta>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroCliente, setFiltroCliente] = useState<number | undefined>();

  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [vendedores, setVendedores] = useState<Vendedor[]>([]);
  const [tarifasIva, setTarifasIva] = useState<CatalogoItem[]>([]);
  const [miCaja, setMiCaja] = useState<AperturaCaja | null>(null);

  const [openModal, setOpenModal] = useState(false);
  const [form] = Form.useForm();
  const [lineas, setLineas] = useState<LineaForm[]>([{}]);
  const [pagos, setPagos] = useState<PagoForm[]>([]);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [ventaSel, setVentaSel] = useState<Venta | null>(null);
  const [notas, setNotas] = useState<NotaCredito[]>([]);

  const [openAnular, setOpenAnular] = useState(false);
  const [formAnular] = Form.useForm();

  const [openNC, setOpenNC] = useState(false);
  const [formNC] = Form.useForm();
  const [lineasNC, setLineasNC] = useState<{ ventaDetId: number; cantidad: number; max: number; nombre: string }[]>([]);

  useEffect(() => {
    bodegasApi.listar().then(setBodegas);
    vendedoresApi.listar().then(setVendedores);
    catalogosApi.tarifasImpuesto().then(t => setTarifasIva(t.filter((x: any) => x.tipoImpuesto === '2')));
    cajaApi.miApertura().then(setMiCaja).catch(() => setMiCaja(null));
  }, []);

  const cargar = async () => {
    setLoading(true);
    try { setData(await ventasApi.buscar(filtroCliente, filtroEstado, undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroEstado, filtroCliente]);

  const abrirCrear = () => {
    form.resetFields();
    form.setFieldsValue({
      fechaEmision: dayjs(), tipoComprobante: 'FACTURA', formaPago: 'CONTADO', plazoDias: 0,
      bodegaId: bodegas[0]?.id,
    });
    setLineas([{}]); setPagos([]);
    setOpenModal(true);
  };

  const verDetalle = async (v: Venta) => {
    setVentaSel(v); setDrawerOpen(true);
    try { setNotas(await notasCreditoApi.porVenta(v.id)); } catch { setNotas([]); }
  };

  const anular = async () => {
    if (!ventaSel) return;
    const v = await formAnular.validateFields();
    try {
      await ventasApi.anular(ventaSel.id, v.motivo);
      message.success('Venta anulada');
      setOpenAnular(false); formAnular.resetFields();
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // ==== Lineas ====
  const agregarLinea = () => setLineas([...lineas, {}]);
  const quitarLinea = (i: number) => setLineas(lineas.filter((_, idx) => idx !== i));
  const actualizarLinea = (i: number, campo: keyof LineaForm, valor: any) => {
    const nuevas = [...lineas];
    nuevas[i] = { ...nuevas[i], [campo]: valor };
    setLineas(nuevas);
  };

  // ==== Pagos ====
  const agregarPago = () => setPagos([...pagos, { formaPago: 'EFECTIVO' }]);
  const quitarPago = (i: number) => setPagos(pagos.filter((_, idx) => idx !== i));
  const actualizarPago = (i: number, campo: keyof PagoForm, valor: any) => {
    const nuevos = [...pagos];
    nuevos[i] = { ...nuevos[i], [campo]: valor };
    setPagos(nuevos);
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
    const total = baseIva + baseNoIva + iva;
    const totalPagado = pagos.reduce((acc, p) => acc + (p.monto || 0), 0);
    return { subtotal, descuento, baseIva, baseNoIva, iva, total, totalPagado, saldo: total - totalPagado };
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

    // Validar pagos si hay
    let pagosValidos: any[] = [];
    if (v.formaPago === 'CONTADO') {
      // Si no hay pagos definidos, asumir efectivo total (lo hace el backend)
      // Si hay, sumar deben cubrir el total
      pagosValidos = pagos.filter(p => p.formaPago && p.monto && p.monto > 0)
        .map(p => ({ formaPago: p.formaPago, monto: p.monto, referencia: p.referencia }));
      if (pagosValidos.length > 0 && Math.abs(totales.totalPagado - totales.total) > 0.01) {
        message.warning(`Los pagos suman $${totales.totalPagado.toFixed(2)} pero el total es $${totales.total.toFixed(2)}`);
        return;
      }
    } else {
      // CREDITO
      pagosValidos = [];
    }

    try {
      await ventasApi.emitir({
        clienteId: v.clienteId, vendedorId: v.vendedorId, bodegaId: v.bodegaId,
        tipoComprobante: v.tipoComprobante, serieDocumento: v.serieDocumento, numeroDocumento: v.numeroDocumento,
        fechaEmision: v.fechaEmision.format('YYYY-MM-DD'),
        formaPago: v.formaPago, plazoDias: v.plazoDias || 0,
        observacion: v.observacion,
        detalles, pagos: pagosValidos,
      });
      message.success('Venta emitida');
      setOpenModal(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al emitir'); }
  };

  // ==== Nota de credito ====
  const abrirNC = async () => {
    if (!ventaSel) return;
    const venta = await ventasApi.obtener(ventaSel.id);
    setVentaSel(venta);
    setLineasNC(venta.detalles.map(d => ({
      ventaDetId: d.id!, cantidad: 0,
      max: d.cantidad - d.cantidadDevuelta,
      nombre: d.productoNombre,
    })));
    formNC.resetFields();
    formNC.setFieldsValue({ devuelveAInventario: true });
    setOpenNC(true);
  };

  const guardarNC = async () => {
    if (!ventaSel) return;
    const v = await formNC.validateFields();
    const detalles = lineasNC.filter(l => l.cantidad > 0)
      .map(l => ({ ventaDetId: l.ventaDetId, cantidad: l.cantidad }));
    if (detalles.length === 0) { message.error('Selecciona al menos un producto a devolver'); return; }

    try {
      await notasCreditoApi.crear({
        ventaId: ventaSel.id, motivo: v.motivo,
        devuelveAInventario: v.devuelveAInventario,
        detalles,
      });
      message.success('Nota de credito emitida');
      setOpenNC(false); formNC.resetFields();
      setNotas(await notasCreditoApi.porVenta(ventaSel.id));
      // Refrescar venta
      const refresh = await ventasApi.obtener(ventaSel.id);
      setVentaSel(refresh);
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al emitir NC'); }
  };

  const emitirComprobante = async () => {
    if (!ventaSel) return;
    try {
      const r = await comprobantesApi.emitir({
        tipoComprobante: 'FACTURA',
        documentoTipo: 'VENTA',
        documentoId: ventaSel.id,
      });
      if (r.estado === 'AUTORIZADO') {
        message.success(`Comprobante AUTORIZADO: ${r.numeroCompleto}`);
      } else {
        message.warning(`Comprobante en estado: ${r.estado}. ${r.motivoRechazo || ''}`);
      }
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error emitiendo comprobante'); }
  };

  const columns: ColumnsType<Venta> = [
    { title: 'Numero', dataIndex: 'numero', width: 110, render: (v) => <Text code>{v}</Text> },
    { title: 'Tipo', dataIndex: 'tipoComprobante', width: 100,
      render: (v) => <Tag>{v}</Tag> },
    { title: 'Cliente', key: 'c', render: (_, v) => `${v.clienteIdentif} - ${v.clienteNombre}`, ellipsis: true },
    { title: 'Fecha', dataIndex: 'fechaEmision', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Pago', dataIndex: 'formaPago', width: 90,
      render: (v) => <Tag>{v}</Tag> },
    { title: 'Total', dataIndex: 'total', width: 110, align: 'right',
      render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
    { title: 'Pagado', dataIndex: 'totalPagado', width: 110, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Estado', dataIndex: 'estado', width: 100, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, v) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(v)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><ShoppingOutlined /> Ventas</Title>

      {!miCaja && (
        <Alert type="warning" showIcon style={{ marginBottom: 16 }}
               message="No tienes una caja abierta"
               description="Las ventas al contado se registraran sin caja. Si manejas efectivo, abre una caja primero." />
      )}

      <Card extra={
        <Space>
          <SelectorCliente value={filtroCliente} onChange={setFiltroCliente}
                            placeholder="Filtrar cliente" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'EMITIDA',  label: 'Emitidas' },
                    { value: 'ANULADA',  label: 'Anuladas' },
                    { value: 'DEVUELTA', label: 'Devueltas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="VENTA_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva venta</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      {/* Modal nueva venta */}
      <Modal title="Nueva venta" open={openModal} onOk={guardar} onCancel={() => setOpenModal(false)}
             destroyOnClose width={1200} okText="Emitir venta">
        <Alert type="info" showIcon style={{ marginBottom: 16 }}
               message="La venta se emite definitivamente. Solo podra anularse o emitirse nota de credito por devolucion." />

        <Form form={form} layout="vertical">
          <Row gutter={12}>
            <Col span={10}>
              <Form.Item name="clienteId" label="Cliente" rules={[{ required: true }]}>
                <SelectorCliente placeholder="Buscar cliente..." style={{ width: '100%' }} />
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
              <Form.Item name="tipoComprobante" label="Tipo" rules={[{ required: true }]}>
                <Select options={[
                  { value: 'FACTURA', label: 'Factura' },
                  { value: 'NOTA_VENTA', label: 'Nota venta' },
                ]} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={12}>
            <Col span={5}>
              <Form.Item name="serieDocumento" label="Serie">
                <Input placeholder="001-001" />
              </Form.Item>
            </Col>
            <Col span={5}>
              <Form.Item name="numeroDocumento" label="Numero">
                <Input placeholder="000001" />
              </Form.Item>
            </Col>
            <Col span={4}>
              <Form.Item name="fechaEmision" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={4}>
              <Form.Item name="formaPago" label="Forma pago" rules={[{ required: true }]}>
                <Select options={[
                  { value: 'CONTADO', label: 'Contado' },
                  { value: 'CREDITO', label: 'Credito' },
                ]} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item dependencies={['formaPago']} noStyle>
                {({ getFieldValue }) => getFieldValue('formaPago') === 'CREDITO' && (
                  <Form.Item name="plazoDias" label="Plazo dias" rules={[{ required: true }]}>
                    <InputNumber min={1} max={365} style={{ width: '100%' }} />
                  </Form.Item>
                )}
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={1} />
          </Form.Item>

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
                                          if (prod) {
                                            actualizarLinea(i, 'precioUnitario', Number(prod.precioMinorista || 0));
                                          }
                                        }}
                                        style={{ width: '100%' }} />
                   )},
                   { title: 'Cant.', width: 80, render: (_, l, i) => (
                     <InputNumber min={0.0001} step={1} style={{ width: '100%' }}
                                   value={l.cantidad}
                                   onChange={(v) => actualizarLinea(i, 'cantidad', v)} />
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
                     const tot = neto * (1 + (l.ivaPorcentaje || 0) / 100);
                     return `$${tot.toFixed(2)}`;
                   }},
                   { title: '', width: 40, render: (_, __, i) => (
                     <Button size="small" icon={<DeleteOutlined />} danger
                              disabled={lineas.length === 1}
                              onClick={() => quitarLinea(i)} />
                   )},
                 ]} />

          {/* Pagos solo si es contado */}
          <Form.Item dependencies={['formaPago']} noStyle>
            {({ getFieldValue }) => getFieldValue('formaPago') === 'CONTADO' && (
              <>
                <Divider style={{ margin: '12px 0' }} />
                <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between' }}>
                  <Text strong>Pagos (opcional - si vacio se asume efectivo total)</Text>
                  <Button size="small" type="dashed" icon={<PlusOutlined />} onClick={agregarPago}>Agregar pago</Button>
                </div>

                {pagos.length > 0 && (
                  <Table dataSource={pagos} pagination={false} size="small" rowKey={(_, i) => String(i)}
                         columns={[
                           { title: 'Forma', width: 200, render: (_, p, i) => (
                             <Select style={{ width: '100%' }} value={p.formaPago}
                                     onChange={(v) => actualizarPago(i, 'formaPago', v)}
                                     options={FORMAS_PAGO} />
                           )},
                           { title: 'Monto', width: 130, render: (_, p, i) => (
                             <InputNumber min={0.01} step={0.01} style={{ width: '100%' }} prefix="$"
                                           value={p.monto}
                                           onChange={(v) => actualizarPago(i, 'monto', v)} />
                           )},
                           { title: 'Referencia', render: (_, p, i) => (
                             <Input value={p.referencia} placeholder="Numero, ultimos 4, etc."
                                     onChange={(e) => actualizarPago(i, 'referencia', e.target.value)} />
                           )},
                           { title: '', width: 40, render: (_, __, i) => (
                             <Button size="small" icon={<DeleteOutlined />} danger
                                      onClick={() => quitarPago(i)} />
                           )},
                         ]} />
                )}
              </>
            )}
          </Form.Item>

          <Row gutter={16} style={{ marginTop: 16, padding: 16, background: '#fafafa', borderRadius: 4 }}>
            <Col span={5}><Statistic title="Subtotal" value={totales.subtotal} precision={2} prefix="$" /></Col>
            <Col span={5}><Statistic title="Descuento" value={totales.descuento} precision={2} prefix="$" /></Col>
            <Col span={4}><Statistic title="IVA" value={totales.iva} precision={2} prefix="$" /></Col>
            <Col span={5}><Statistic title="Total" value={totales.total} precision={2} prefix="$"
                                       valueStyle={{ color: '#1677ff', fontWeight: 700 }} /></Col>
            <Col span={5}>
              {pagos.length > 0 && (
                <Statistic title="Saldo" value={totales.saldo} precision={2} prefix="$"
                            valueStyle={{ color: totales.saldo > 0.01 ? '#ff4d4f' : '#52c41a' }} />
              )}
            </Col>
          </Row>
        </Form>
      </Modal>

      {/* Drawer detalle */}
      <Drawer title={ventaSel ? `Venta ${ventaSel.numero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={1000}
              extra={ventaSel && ventaSel.estado === 'EMITIDA' && (
                <Space>
                  <PermissionGate permiso="FACTURACION_EMITIR">
                    <Button icon={<FileProtectOutlined />} onClick={emitirComprobante}>
                      Emitir comprobante electronico
                    </Button>
                  </PermissionGate>
                  <PermissionGate permiso="NOTA_CREDITO_GESTIONAR">
                    <Button icon={<FileSyncOutlined />} onClick={abrirNC}>Nota de credito</Button>
                  </PermissionGate>
                  <PermissionGate permiso="VENTA_ANULAR">
                    <Button danger icon={<CloseOutlined />} onClick={() => setOpenAnular(true)}>Anular</Button>
                  </PermissionGate>
                </Space>
              )}>
        {ventaSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado">{estadoTag(ventaSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Tipo">{ventaSel.tipoComprobante}</Descriptions.Item>
              <Descriptions.Item label="Cliente" span={2}>
                {ventaSel.clienteIdentif} - {ventaSel.clienteNombre}
              </Descriptions.Item>
              <Descriptions.Item label="Vendedor">{ventaSel.vendedorNombre || '-'}</Descriptions.Item>
              <Descriptions.Item label="Bodega">{ventaSel.bodegaNombre}</Descriptions.Item>
              <Descriptions.Item label="Forma pago">{ventaSel.formaPago}</Descriptions.Item>
              <Descriptions.Item label="Fecha">{dayjs(ventaSel.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              {ventaSel.fechaVencimiento && (
                <Descriptions.Item label="Vencimiento" span={2}>{dayjs(ventaSel.fechaVencimiento).format('DD/MM/YYYY')}</Descriptions.Item>
              )}
              {ventaSel.motivoAnulacion && (
                <Descriptions.Item label="Motivo anulacion" span={2}>{ventaSel.motivoAnulacion}</Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Productos</Title>
            <Table dataSource={ventaSel.detalles} rowKey="id" pagination={false} size="small"
                   columns={[
                     { title: 'Codigo', dataIndex: 'productoCodigo', width: 90, render: (v) => <Text code>{v}</Text> },
                     { title: 'Producto', dataIndex: 'productoNombre' },
                     { title: 'Cant.', dataIndex: 'cantidad', width: 80, align: 'right',
                       render: (v: number) => Number(v).toFixed(2) },
                     { title: 'Devuelta', dataIndex: 'cantidadDevuelta', width: 90, align: 'right',
                       render: (v: number) => v > 0 ? <Tag color="orange">{Number(v).toFixed(2)}</Tag> : '-' },
                     { title: 'Precio', dataIndex: 'precioUnitario', width: 100, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(4)}` },
                     { title: 'Total', dataIndex: 'total', width: 100, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(2)}` },
                   ]}
                   summary={() => (
                     <Table.Summary.Row>
                       <Table.Summary.Cell index={0} colSpan={5}><Text strong>Total</Text></Table.Summary.Cell>
                       <Table.Summary.Cell index={5} align="right">
                         <Text strong style={{ color: '#1677ff' }}>${Number(ventaSel.total).toFixed(2)}</Text>
                       </Table.Summary.Cell>
                     </Table.Summary.Row>
                   )} />

            {ventaSel.pagos.length > 0 && (
              <>
                <Title level={5} style={{ marginTop: 16 }}>Pagos</Title>
                <Table dataSource={ventaSel.pagos} rowKey="id" pagination={false} size="small"
                       columns={[
                         { title: 'Forma', dataIndex: 'formaPago', render: (v) => <Tag>{v}</Tag> },
                         { title: 'Monto', dataIndex: 'monto', align: 'right',
                           render: (v: number) => `$${Number(v).toFixed(2)}` },
                         { title: 'Referencia', dataIndex: 'referencia' },
                       ]} />
              </>
            )}

            {notas.length > 0 && (
              <>
                <Title level={5} style={{ marginTop: 16 }}>Notas de credito</Title>
                <Table dataSource={notas} rowKey="id" pagination={false} size="small"
                       columns={[
                         { title: 'Numero', dataIndex: 'numero', render: (v) => <Text code>{v}</Text> },
                         { title: 'Fecha', dataIndex: 'fecha', render: (v) => dayjs(v).format('DD/MM/YYYY') },
                         { title: 'Motivo', dataIndex: 'motivo' },
                         { title: 'Total', dataIndex: 'total', align: 'right',
                           render: (v: number) => `$${Number(v).toFixed(2)}` },
                       ]} />
              </>
            )}
          </>
        )}
      </Drawer>

      {/* Modal anular */}
      <Modal title="Anular venta" open={openAnular} onOk={anular}
             onCancel={() => setOpenAnular(false)} destroyOnClose
             okText="Anular" okButtonProps={{ danger: true }}>
        <Alert type="warning" showIcon style={{ marginBottom: 16 }}
               message="La anulacion reversa el inventario, la CxC y los pagos en caja. No se puede deshacer." />
        <Form form={formAnular} layout="vertical">
          <Form.Item name="motivo" label="Motivo de anulacion" rules={[{ required: true, min: 5, max: 300 }]}>
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal Nota de credito */}
      <Modal title="Emitir nota de credito" open={openNC} onOk={guardarNC}
             onCancel={() => setOpenNC(false)} destroyOnClose width={800} okText="Emitir NC">
        <Form form={formNC} layout="vertical">
          <Form.Item name="motivo" label="Motivo de la devolucion" rules={[{ required: true, max: 300 }]}>
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item name="devuelveAInventario" label="Devuelve a inventario" valuePropName="checked">
            <Select options={[
              { value: true, label: 'Si - el producto regresa a la bodega' },
              { value: false, label: 'No - el producto no regresa (averiado, perdido)' },
            ]} />
          </Form.Item>

          <Text strong>Cantidades a devolver:</Text>
          <Table dataSource={lineasNC} pagination={false} size="small" rowKey="ventaDetId" style={{ marginTop: 8 }}
                 columns={[
                   { title: 'Producto', dataIndex: 'nombre' },
                   { title: 'Maximo devolvible', dataIndex: 'max', width: 130, align: 'right',
                     render: (v: number) => Number(v).toFixed(2) },
                   { title: 'Cantidad a devolver', width: 160, render: (_, l, i) => (
                     <InputNumber min={0} max={l.max} step={1} style={{ width: '100%' }}
                                   value={l.cantidad}
                                   onChange={(v) => {
                                     const nuevas = [...lineasNC];
                                     nuevas[i].cantidad = v || 0;
                                     setLineasNC(nuevas);
                                   }} />
                   )},
                 ]} />
        </Form>
      </Modal>
    </div>
  );
};
