import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Popconfirm, Row, Col, Alert, Statistic,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, CheckOutlined, CloseOutlined, DeleteOutlined, ReloadOutlined,
  ShoppingCartOutlined, EditOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { comprasApi } from '../../api/compras';
import { bodegasApi, catalogosApi } from '../../api/configuracion';
import { SelectorProveedor } from '../../components/maestros/SelectorProveedor';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Compra, Bodega, CatalogoItem, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

interface LineaForm {
  productoId?: number;
  cantidad?: number;
  costoUnitario?: number;
  descuentoPorcentaje?: number;
  ivaTarifaId?: number;
  ivaPorcentaje?: number;
}

const estadoTag = (e: string) => {
  const map: Record<string, { color: string; label: string }> = {
    BORRADOR: { color: 'default', label: 'Borrador' },
    APLICADA: { color: 'green', label: 'Aplicada' },
    ANULADA:  { color: 'red', label: 'Anulada' },
  };
  const m = map[e] || { color: 'default', label: e };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const ComprasPage = () => {
  const [data, setData] = useState<Page<Compra>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroProveedor, setFiltroProveedor] = useState<number | undefined>();

  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [tarifasIva, setTarifasIva] = useState<CatalogoItem[]>([]);

  const [openModal, setOpenModal] = useState(false);
  const [form] = Form.useForm();
  const [lineas, setLineas] = useState<LineaForm[]>([{}]);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [compraSel, setCompraSel] = useState<Compra | null>(null);

  const [openAnular, setOpenAnular] = useState(false);
  const [formAnular] = Form.useForm();

  useEffect(() => {
    bodegasApi.listar().then(setBodegas);
    catalogosApi.tarifasImpuesto().then(t => setTarifasIva(t.filter((x: any) => x.tipoImpuesto === '2')));
  }, []);

  const cargar = async () => {
    setLoading(true);
    try { setData(await comprasApi.buscar(filtroProveedor, filtroEstado, undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [page, filtroEstado, filtroProveedor]);

  const abrirCrear = () => {
    form.resetFields();
    form.setFieldsValue({
      fechaEmision: dayjs(), fechaRecepcion: dayjs(),
      tipoDocumento: 'FACTURA', formaPago: 'CONTADO', plazoDias: 0,
    });
    setLineas([{}]);
    setOpenModal(true);
  };

  const verDetalle = (c: Compra) => { setCompraSel(c); setDrawerOpen(true); };

  const aplicar = async (id: number) => {
    try {
      await comprasApi.aplicar(id);
      message.success('Compra aplicada. Inventario actualizado.');
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al aplicar'); }
  };

  const eliminarBorrador = async (id: number) => {
    try {
      await comprasApi.eliminar(id);
      message.success('Borrador eliminado');
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const anular = async () => {
    if (!compraSel) return;
    const v = await formAnular.validateFields();
    try {
      await comprasApi.anular(compraSel.id, v.motivo);
      message.success('Compra anulada');
      setOpenAnular(false); formAnular.resetFields();
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // ==== Lineas dinamicas ====
  const agregarLinea = () => setLineas([...lineas, {}]);
  const quitarLinea = (i: number) => setLineas(lineas.filter((_, idx) => idx !== i));
  const actualizarLinea = (i: number, campo: keyof LineaForm, valor: any) => {
    const nuevas = [...lineas];
    nuevas[i] = { ...nuevas[i], [campo]: valor };
    setLineas(nuevas);
  };

  // ==== Totales (preview en modal) ====
  const calcularTotales = () => {
    let subtotal = 0, descuento = 0, baseIva = 0, baseNoIva = 0, iva = 0;
    for (const l of lineas) {
      if (!l.productoId || !l.cantidad || !l.costoUnitario) continue;
      const sub = l.cantidad * l.costoUnitario;
      const desc = sub * (l.descuentoPorcentaje || 0) / 100;
      const neto = sub - desc;
      const ivaP = l.ivaPorcentaje || 0;
      const ivaV = neto * ivaP / 100;
      subtotal += sub;
      descuento += desc;
      if (ivaP > 0) baseIva += neto; else baseNoIva += neto;
      iva += ivaV;
    }
    return { subtotal, descuento, baseIva, baseNoIva, iva, total: baseIva + baseNoIva + iva };
  };
  const totales = calcularTotales();

  const guardar = async () => {
    const v = await form.validateFields();
    const detallesValidos = lineas.filter(l => l.productoId && l.cantidad && l.costoUnitario != null);
    if (detallesValidos.length === 0) {
      message.error('Agrega al menos una linea valida con producto, cantidad y costo'); return;
    }

    const detalles = detallesValidos.map(l => ({
      productoId: l.productoId, cantidad: l.cantidad, costoUnitario: l.costoUnitario,
      descuentoPorcentaje: l.descuentoPorcentaje || 0,
      ivaTarifaId: l.ivaTarifaId, ivaPorcentaje: l.ivaPorcentaje || 0,
    }));

    try {
      await comprasApi.crear({
        proveedorId: v.proveedorId, bodegaId: v.bodegaId,
        tipoDocumento: v.tipoDocumento, serieDocumento: v.serieDocumento,
        numeroDocumento: v.numeroDocumento,
        fechaEmision: v.fechaEmision.format('YYYY-MM-DD'),
        fechaRecepcion: v.fechaRecepcion.format('YYYY-MM-DD'),
        autorizacionSri: v.autorizacionSri,
        formaPago: v.formaPago, plazoDias: v.plazoDias || 0,
        observacion: v.observacion,
        detalles,
      });
      message.success('Compra creada en BORRADOR. Aplicarla cuando este lista.');
      setOpenModal(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const columns: ColumnsType<Compra> = [
    { title: 'Numero', dataIndex: 'numero', width: 110, render: (v) => <Text code>{v}</Text> },
    { title: 'Proveedor', key: 'p', render: (_, c) => `${c.proveedorRuc} - ${c.proveedorNombre}`, ellipsis: true },
    { title: 'Documento', key: 'doc', width: 140,
      render: (_, c) => c.serieDocumento && c.numeroDocumento
        ? `${c.serieDocumento}-${c.numeroDocumento}` : '-' },
    { title: 'Fecha emision', dataIndex: 'fechaEmision', width: 110,
      render: (v: string) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Bodega', dataIndex: 'bodegaNombre', width: 120 },
    { title: 'Pago', dataIndex: 'formaPago', width: 90,
      render: (v: string) => <Tag>{v}</Tag> },
    { title: 'Total', dataIndex: 'total', width: 110, align: 'right',
      render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
    { title: 'Estado', dataIndex: 'estado', width: 110, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, c) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(c)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><ShoppingCartOutlined /> Compras</Title>

      <Card extra={
        <Space>
          <SelectorProveedor value={filtroProveedor} onChange={setFiltroProveedor}
                              placeholder="Filtrar por proveedor" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'BORRADOR', label: 'Borrador' },
                    { value: 'APLICADA', label: 'Aplicadas' },
                    { value: 'ANULADA',  label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="COMPRA_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva compra</Button>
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
      <Modal title="Nueva compra" open={openModal} onOk={guardar}
             onCancel={() => setOpenModal(false)} destroyOnClose width={1100} okText="Guardar borrador">
        <Alert type="info" showIcon style={{ marginBottom: 16 }}
               message="La compra se guarda en BORRADOR. Despues debes aplicarla para que afecte el inventario y se genere la cuenta por pagar (si es a credito)." />

        <Form form={form} layout="vertical">
          <Row gutter={12}>
            <Col span={10}>
              <Form.Item name="proveedorId" label="Proveedor" rules={[{ required: true }]}>
                <SelectorProveedor placeholder="Buscar proveedor..." style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="bodegaId" label="Bodega destino" rules={[{ required: true }]}>
                <Select options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
              </Form.Item>
            </Col>
            <Col span={4}>
              <Form.Item name="tipoDocumento" label="Tipo doc." rules={[{ required: true }]}>
                <Select options={[
                  { value: 'FACTURA', label: 'Factura' },
                  { value: 'NOTA_VENTA', label: 'Nota venta' },
                  { value: 'LIQUIDACION', label: 'Liquidacion' },
                  { value: 'OTRO', label: 'Otro' },
                ]} />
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
          </Row>

          <Row gutter={12}>
            <Col span={6}>
              <Form.Item name="serieDocumento" label="Serie">
                <Input placeholder="001-001" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="numeroDocumento" label="Numero documento">
                <Input placeholder="000001234" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="fechaEmision" label="Fecha emision" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="fechaRecepcion" label="Fecha recepcion" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={12}>
            <Col span={6}>
              <Form.Item dependencies={['formaPago']} noStyle>
                {({ getFieldValue }) => getFieldValue('formaPago') === 'CREDITO' && (
                  <Form.Item name="plazoDias" label="Plazo (dias)" rules={[{ required: true }]}>
                    <InputNumber min={1} max={365} style={{ width: '100%' }} />
                  </Form.Item>
                )}
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="autorizacionSri" label="Autorizacion SRI">
                <Input maxLength={50} />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={1} />
          </Form.Item>

          <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between' }}>
            <Text strong>Productos</Text>
            <Button size="small" type="dashed" icon={<PlusOutlined />} onClick={agregarLinea}>Agregar linea</Button>
          </div>

          <Table dataSource={lineas} pagination={false} size="small" rowKey={(_, i) => String(i)}
                 columns={[
                   { title: 'Producto', width: 280, render: (_, l, i) => (
                     <SelectorProducto value={l.productoId}
                                        onChange={(id) => actualizarLinea(i, 'productoId', id)}
                                        style={{ width: '100%' }} />
                   )},
                   { title: 'Cant.', width: 90, render: (_, l, i) => (
                     <InputNumber min={0.0001} step={1} style={{ width: '100%' }} value={l.cantidad}
                                   onChange={(v) => actualizarLinea(i, 'cantidad', v)} />
                   )},
                   { title: 'Costo', width: 110, render: (_, l, i) => (
                     <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$" value={l.costoUnitario}
                                   onChange={(v) => actualizarLinea(i, 'costoUnitario', v)} />
                   )},
                   { title: '% Desc.', width: 80, render: (_, l, i) => (
                     <InputNumber min={0} max={100} step={1} style={{ width: '100%' }} value={l.descuentoPorcentaje}
                                   onChange={(v) => actualizarLinea(i, 'descuentoPorcentaje', v)} />
                   )},
                   { title: 'IVA %', width: 110, render: (_, l, i) => (
                     <Select style={{ width: '100%' }} value={l.ivaTarifaId} placeholder="IVA"
                             onChange={(id) => {
                               const tarifa = tarifasIva.find((t: any) => t.id === id);
                               actualizarLinea(i, 'ivaTarifaId', id);
                               actualizarLinea(i, 'ivaPorcentaje', tarifa ? Number((tarifa as any).porcentaje) : 0);
                             }}
                             options={tarifasIva.map((t: any) => ({ value: t.id, label: t.descripcion }))}
                             allowClear />
                   )},
                   { title: 'Subtotal', width: 100, align: 'right', render: (_, l) => {
                     const sub = (l.cantidad || 0) * (l.costoUnitario || 0) * (1 - (l.descuentoPorcentaje || 0) / 100);
                     return `$${sub.toFixed(2)}`;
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
      <Drawer title={compraSel ? `Compra ${compraSel.numero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={900}
              extra={compraSel && (
                <Space>
                  {compraSel.estado === 'BORRADOR' && (
                    <PermissionGate permiso="COMPRA_GESTIONAR">
                      <Popconfirm title="Aplicar compra?"
                                   description="Esto generara los ingresos al inventario y la cuenta por pagar. No se puede deshacer."
                                   onConfirm={() => aplicar(compraSel.id)} okText="Aplicar" cancelText="No">
                        <Button type="primary" icon={<CheckOutlined />}>Aplicar</Button>
                      </Popconfirm>
                      <Popconfirm title="Eliminar borrador?" onConfirm={() => eliminarBorrador(compraSel.id)}
                                   okText="Eliminar" cancelText="No" okButtonProps={{ danger: true }}>
                        <Button danger icon={<DeleteOutlined />}>Eliminar</Button>
                      </Popconfirm>
                    </PermissionGate>
                  )}
                  {compraSel.estado === 'APLICADA' && (
                    <PermissionGate permiso="COMPRA_GESTIONAR">
                      <Button danger icon={<CloseOutlined />} onClick={() => setOpenAnular(true)}>Anular</Button>
                    </PermissionGate>
                  )}
                </Space>
              )}>
        {compraSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado">{estadoTag(compraSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Forma pago">{compraSel.formaPago}</Descriptions.Item>
              <Descriptions.Item label="Proveedor" span={2}>
                {compraSel.proveedorRuc} - {compraSel.proveedorNombre}
              </Descriptions.Item>
              <Descriptions.Item label="Bodega">{compraSel.bodegaNombre}</Descriptions.Item>
              <Descriptions.Item label="Documento">
                {compraSel.serieDocumento && compraSel.numeroDocumento
                  ? `${compraSel.serieDocumento}-${compraSel.numeroDocumento}` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="Fecha emision">{dayjs(compraSel.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Fecha recepcion">{dayjs(compraSel.fechaRecepcion).format('DD/MM/YYYY')}</Descriptions.Item>
              {compraSel.fechaVencimiento && (
                <Descriptions.Item label="Vencimiento" span={2}>{dayjs(compraSel.fechaVencimiento).format('DD/MM/YYYY')}</Descriptions.Item>
              )}
              {compraSel.observacion && (
                <Descriptions.Item label="Observacion" span={2}>{compraSel.observacion}</Descriptions.Item>
              )}
              {compraSel.motivoAnulacion && (
                <Descriptions.Item label="Motivo anulacion" span={2}>{compraSel.motivoAnulacion}</Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Detalle</Title>
            <Table dataSource={compraSel.detalles} rowKey="id" pagination={false} size="small"
                   columns={[
                     { title: 'Codigo', dataIndex: 'productoCodigo', width: 100, render: (v) => <Text code>{v}</Text> },
                     { title: 'Producto', dataIndex: 'productoNombre' },
                     { title: 'Cant.', dataIndex: 'cantidad', width: 80, align: 'right',
                       render: (v: number) => Number(v).toFixed(2) },
                     { title: 'Costo', dataIndex: 'costoUnitario', width: 100, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(4)}` },
                     { title: 'Subtotal', dataIndex: 'subtotal', width: 100, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(2)}` },
                     { title: 'IVA', dataIndex: 'iva', width: 80, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(2)}` },
                     { title: 'Total', dataIndex: 'total', width: 100, align: 'right',
                       render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
                   ]}
                   summary={() => (
                     <Table.Summary.Row>
                       <Table.Summary.Cell index={0} colSpan={4}><Text strong>Totales</Text></Table.Summary.Cell>
                       <Table.Summary.Cell index={4} align="right">${Number(compraSel.subtotal).toFixed(2)}</Table.Summary.Cell>
                       <Table.Summary.Cell index={5} align="right">${Number(compraSel.iva).toFixed(2)}</Table.Summary.Cell>
                       <Table.Summary.Cell index={6} align="right">
                         <Text strong style={{ color: '#1677ff' }}>${Number(compraSel.total).toFixed(2)}</Text>
                       </Table.Summary.Cell>
                     </Table.Summary.Row>
                   )} />
          </>
        )}
      </Drawer>

      {/* Modal anular */}
      <Modal title="Anular compra" open={openAnular} onOk={anular}
             onCancel={() => setOpenAnular(false)} destroyOnClose
             okText="Anular" okButtonProps={{ danger: true }}>
        <Alert type="warning" showIcon style={{ marginBottom: 16 }}
               message="La anulacion reversa los ingresos al inventario y la cuenta por pagar. No se puede deshacer." />
        <Form form={formAnular} layout="vertical">
          <Form.Item name="motivo" label="Motivo de anulacion" rules={[{ required: true, min: 5, max: 300 }]}>
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
