import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Row, Col, Statistic, Alert, Popconfirm,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, LinkOutlined, CopyOutlined, ReloadOutlined,
  CloseOutlined, CreditCardOutlined, ThunderboltOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { ordenesPagoApi } from '../../api/pagos';
import { SelectorCliente } from '../../components/maestros/SelectorCliente';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { OrdenPago, TransaccionPago, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const estadoOrdenTag = (e: string) => {
  const map: Record<string, { c: string; l: string }> = {
    PENDIENTE: { c: 'blue',   l: 'Pendiente' },
    APROBADA:  { c: 'green',  l: 'Aprobada' },
    RECHAZADA: { c: 'red',    l: 'Rechazada' },
    EXPIRADA:  { c: 'orange', l: 'Expirada' },
    ANULADA:   { c: 'default', l: 'Anulada' },
  };
  const m = map[e] || { c: 'default', l: e };
  return <Tag color={m.c}>{m.l}</Tag>;
};

const estadoTxTag = (e: string) => {
  const map: Record<string, { c: string; l: string }> = {
    INICIADA:  { c: 'default', l: 'Iniciada' },
    EN_PROCESO:{ c: 'blue',    l: 'En proceso' },
    APROBADA:  { c: 'green',   l: 'Aprobada' },
    RECHAZADA: { c: 'red',     l: 'Rechazada' },
    REVERSADA: { c: 'orange',  l: 'Reversada' },
    ERROR:     { c: 'red',     l: 'Error' },
  };
  const m = map[e] || { c: 'default', l: e };
  return <Tag color={m.c}>{m.l}</Tag>;
};

export const OrdenesPagoPage = () => {
  const [data, setData] = useState<Page<OrdenPago>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20
  });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroCliente, setFiltroCliente] = useState<number | undefined>();

  const [openCrear, setOpenCrear] = useState(false);
  const [form] = Form.useForm();
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [ordenSel, setOrdenSel] = useState<OrdenPago | null>(null);
  const [transacciones, setTransacciones] = useState<TransaccionPago[]>([]);

  const cargar = async () => {
    setLoading(true);
    try { setData(await ordenesPagoApi.buscar(filtroEstado, filtroCliente, undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroEstado, filtroCliente]);

  const verDetalle = async (o: OrdenPago) => {
    setOrdenSel(o); setDrawerOpen(true);
    try { setTransacciones(await ordenesPagoApi.transacciones(o.id)); } catch { setTransacciones([]); }
  };

  const crear = async () => {
    const v = await form.validateFields();
    try {
      await ordenesPagoApi.crear(v);
      message.success('Orden creada');
      setOpenCrear(false); form.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const anular = async (id: number) => {
    try {
      await ordenesPagoApi.anular(id);
      message.success('Orden anulada');
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const simular = async (txId: number, aprobar: boolean) => {
    try {
      await ordenesPagoApi.simularConfirmacion(txId, aprobar);
      message.success(aprobar ? 'Pago aprobado (simulacion)' : 'Pago rechazado (simulacion)');
      if (ordenSel) {
        const refresh = await ordenesPagoApi.obtener(ordenSel.id);
        setOrdenSel(refresh);
        setTransacciones(await ordenesPagoApi.transacciones(ordenSel.id));
      }
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const copiarLink = (url: string) => {
    navigator.clipboard.writeText(url);
    message.success('Link copiado');
  };

  const totales = {
    pendientes: data.content.filter(o => o.estado === 'PENDIENTE').length,
    aprobadas:  data.content.filter(o => o.estado === 'APROBADA').length,
    montoPendiente: data.content.filter(o => o.estado === 'PENDIENTE')
      .reduce((acc, o) => acc + Number(o.monto), 0),
  };

  const columns: ColumnsType<OrdenPago> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100, render: (v) => <Text code>{v}</Text> },
    { title: 'Cliente', key: 'c', ellipsis: true,
      render: (_, o) => o.clienteNombre || '-' },
    { title: 'Documento', dataIndex: 'documentoNumero', width: 120,
      render: (v, o) => v ? <Tag>{o.documentoTipo} {v}</Tag> : '-' },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Monto', dataIndex: 'monto', width: 100, align: 'right',
      render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
    { title: 'Intentos', dataIndex: 'intentos', width: 80, align: 'center' },
    { title: 'Expira', dataIndex: 'fechaExpiracion', width: 130,
      render: (v) => v ? dayjs(v).format('DD/MM HH:mm') : '-' },
    { title: 'Estado', dataIndex: 'estado', width: 110, render: estadoOrdenTag },
    { title: '', key: 'a', width: 80,
      render: (_, o) => (
        <Space>
          <Tooltip title="Copiar link"><Button size="small" icon={<CopyOutlined />}
                                                  onClick={() => copiarLink(o.urlPago)} /></Tooltip>
          <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(o)} /></Tooltip>
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}><CreditCardOutlined /> Ordenes de pago</Title>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Card><Statistic title="Pendientes" value={totales.pendientes} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="Aprobadas" value={totales.aprobadas}
                           valueStyle={{ color: '#52c41a' }} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="Por cobrar" value={totales.montoPendiente} precision={2} prefix="$" /></Card>
        </Col>
      </Row>

      <Card extra={
        <Space>
          <SelectorCliente value={filtroCliente} onChange={setFiltroCliente}
                            placeholder="Filtrar cliente" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'PENDIENTE', label: 'Pendientes' },
                    { value: 'APROBADA',  label: 'Aprobadas' },
                    { value: 'RECHAZADA', label: 'Rechazadas' },
                    { value: 'EXPIRADA',  label: 'Expiradas' },
                    { value: 'ANULADA',   label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="PAGOS_GENERAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              form.resetFields();
              form.setFieldsValue({ horasExpiracion: 72 });
              setOpenCrear(true);
            }}>Nueva orden</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      <Modal title="Nueva orden de pago" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose width={650}>
        <Alert type="info" showIcon style={{ marginBottom: 16 }}
               message="Genera una orden libre. Para pagar una CxC, usa el boton 'Generar link de pago' desde la pantalla de CxC." />
        <Form form={form} layout="vertical">
          <Form.Item name="clienteId" label="Cliente">
            <SelectorCliente />
          </Form.Item>
          <Row gutter={12}>
            <Col span={14}>
              <Form.Item name="clienteEmail" label="Email cliente"
                          rules={[{ type: 'email' }]}>
                <Input placeholder="Si no se especifica, se toma del cliente" />
              </Form.Item>
            </Col>
            <Col span={10}>
              <Form.Item name="clienteIdentif" label="Identificacion">
                <Input />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="clienteNombre" label="Nombre del cliente">
            <Input />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="monto" label="Monto"
                          rules={[{ required: true, type: 'number', min: 0.01 }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" min={0.01} step={0.01} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="horasExpiracion" label="Horas de validez"
                          rules={[{ type: 'number', min: 1, max: 720 }]}>
                <InputNumber style={{ width: '100%' }} min={1} max={720} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="descripcion" label="Descripcion"
                      rules={[{ required: true, max: 300 }]}>
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item name="referenciaExterna" label="Referencia externa">
            <Input maxLength={100} />
          </Form.Item>
        </Form>
      </Modal>

      <Drawer title={ordenSel ? `Orden ${ordenSel.codigo}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={900}
              extra={ordenSel && ordenSel.estado === 'PENDIENTE' && (
                <PermissionGate permiso="PAGOS_ANULAR">
                  <Popconfirm title="Anular orden?" onConfirm={() => anular(ordenSel.id)}
                              okText="Anular" cancelText="No" okButtonProps={{ danger: true }}>
                    <Button danger icon={<CloseOutlined />}>Anular</Button>
                  </Popconfirm>
                </PermissionGate>
              )}>
        {ordenSel && (
          <>
            <Card size="small" style={{ marginBottom: 16, background: '#f0f7ff' }}>
              <Space direction="vertical" style={{ width: '100%' }}>
                <Text type="secondary"><LinkOutlined /> Link de pago para el cliente:</Text>
                <Space>
                  <Text code copyable={{ text: ordenSel.urlPago }} style={{ fontSize: 12 }}>
                    {ordenSel.urlPago}
                  </Text>
                  <Button size="small" icon={<CopyOutlined />}
                           onClick={() => copiarLink(ordenSel.urlPago)}>Copiar</Button>
                </Space>
              </Space>
            </Card>

            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado">{estadoOrdenTag(ordenSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Monto">${Number(ordenSel.monto).toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="Cliente" span={2}>
                {ordenSel.clienteNombre || '-'} {ordenSel.clienteIdentif && `(${ordenSel.clienteIdentif})`}
              </Descriptions.Item>
              {ordenSel.clienteEmail && (
                <Descriptions.Item label="Email" span={2}>{ordenSel.clienteEmail}</Descriptions.Item>
              )}
              <Descriptions.Item label="Documento">
                {ordenSel.documentoTipo ? `${ordenSel.documentoTipo} ${ordenSel.documentoNumero || ''}` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="Expira">
                {ordenSel.fechaExpiracion ? dayjs(ordenSel.fechaExpiracion).format('DD/MM/YYYY HH:mm') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="Descripcion" span={2}>{ordenSel.descripcion}</Descriptions.Item>
            </Descriptions>

            <Title level={5}>Transacciones</Title>
            {transacciones.length === 0 ? (
              <Paragraph type="secondary">El cliente aun no ha intentado pagar</Paragraph>
            ) : (
              <Table dataSource={transacciones} rowKey="id" pagination={false} size="small"
                     columns={[
                       { title: 'Codigo', dataIndex: 'codigo', width: 110, render: (v) => <Text code>{v}</Text> },
                       { title: 'Pasarela', dataIndex: 'pasarelaNombre', width: 150 },
                       { title: 'Metodo', dataIndex: 'metodoPago', width: 130,
                         render: (v, t) => v ? (t.ultimos4Tarjeta ? `${t.marcaTarjeta || ''} ****${t.ultimos4Tarjeta}` : v) : '-' },
                       { title: 'Auth', dataIndex: 'authorizationCode', width: 130,
                         render: (v) => v ? <Text code style={{ fontSize: 11 }}>{v}</Text> : '-' },
                       { title: 'Estado', dataIndex: 'estado', width: 110, render: estadoTxTag },
                       { title: 'Concil.', dataIndex: 'conciliada', width: 80,
                         render: (v) => v ? <Tag color="green">Si</Tag> : <Tag>No</Tag> },
                       { title: 'Fecha', dataIndex: 'fechaCreacion', width: 130,
                         render: (v) => dayjs(v).format('DD/MM HH:mm') },
                       { title: '', key: 'a', width: 160,
                         render: (_, t) => t.estado === 'INICIADA' || t.estado === 'EN_PROCESO' ? (
                           <PermissionGate permiso="PAGOS_CONCILIAR">
                             <Space>
                               <Tooltip title="Simular aprobacion">
                                 <Button size="small" type="primary" icon={<ThunderboltOutlined />}
                                          onClick={() => simular(t.id, true)}>OK</Button>
                               </Tooltip>
                               <Tooltip title="Simular rechazo">
                                 <Button size="small" danger icon={<CloseOutlined />}
                                          onClick={() => simular(t.id, false)}>NO</Button>
                               </Tooltip>
                             </Space>
                           </PermissionGate>
                         ) : null },
                     ]} />
            )}
          </>
        )}
      </Drawer>
    </div>
  );
};
