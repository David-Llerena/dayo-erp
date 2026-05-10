import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Row, Col, Statistic, Alert,
} from 'antd';
import {
  EyeOutlined, DollarOutlined, ReloadOutlined, BankOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cxpApi } from '../../api/compras';
import { SelectorProveedor } from '../../components/maestros/SelectorProveedor';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Cxp, PagoCxp } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const FORMAS_PAGO = [
  { value: 'EFECTIVO',      label: 'Efectivo' },
  { value: 'TRANSFERENCIA', label: 'Transferencia' },
  { value: 'CHEQUE',        label: 'Cheque' },
  { value: 'TARJETA',       label: 'Tarjeta' },
  { value: 'OTRO',          label: 'Otro' },
];

const estadoTag = (e: string, dias: number = 0) => {
  if (e === 'PAGADA')  return <Tag color="green">Pagada</Tag>;
  if (e === 'ANULADA') return <Tag color="red">Anulada</Tag>;
  if (e === 'PARCIAL') return <Tag color="blue">Parcial{dias > 0 ? ` (${dias}d)` : ''}</Tag>;
  if (dias > 0) return <Tag color="red">Vencida ({dias}d)</Tag>;
  return <Tag>Pendiente</Tag>;
};

export const CxpPage = () => {
  const [data, setData] = useState<Cxp[]>([]);
  const [loading, setLoading] = useState(false);
  const [filtroProveedor, setFiltroProveedor] = useState<number | undefined>();
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [cxpSel, setCxpSel] = useState<Cxp | null>(null);
  const [pagos, setPagos] = useState<PagoCxp[]>([]);
  const [loadingPagos, setLoadingPagos] = useState(false);

  const [openPago, setOpenPago] = useState(false);
  const [formPago] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await cxpApi.buscar(filtroProveedor, filtroEstado)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [filtroProveedor, filtroEstado]);

  const verDetalle = async (c: Cxp) => {
    setCxpSel(c); setDrawerOpen(true); setLoadingPagos(true);
    try { setPagos(await cxpApi.pagos(c.id)); }
    finally { setLoadingPagos(false); }
  };

  const abrirPago = () => {
    formPago.resetFields();
    formPago.setFieldsValue({ fecha: dayjs(), monto: cxpSel?.saldo, formaPago: 'EFECTIVO' });
    setOpenPago(true);
  };

  const registrarPago = async () => {
    if (!cxpSel) return;
    const v = await formPago.validateFields();
    try {
      await cxpApi.registrarPago(cxpSel.id, {
        fecha: v.fecha.format('YYYY-MM-DD'),
        monto: v.monto, formaPago: v.formaPago,
        referencia: v.referencia, observacion: v.observacion,
      });
      message.success('Pago registrado');
      setOpenPago(false);
      // Recargar detalle
      const cxpAct = await cxpApi.obtener(cxpSel.id);
      setCxpSel(cxpAct);
      setPagos(await cxpApi.pagos(cxpSel.id));
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al pagar'); }
  };

  // Estadisticas
  const totalPendiente = data.filter(c => c.estado !== 'PAGADA' && c.estado !== 'ANULADA')
    .reduce((acc, c) => acc + Number(c.saldo), 0);
  const cantPendiente = data.filter(c => c.estado !== 'PAGADA' && c.estado !== 'ANULADA').length;
  const cantVencidas = data.filter(c => c.diasVencido > 0 && c.saldo > 0).length;
  const totalVencido = data.filter(c => c.diasVencido > 0)
    .reduce((acc, c) => acc + Number(c.saldo), 0);

  const columns: ColumnsType<Cxp> = [
    { title: 'Documento', dataIndex: 'documentoNumero', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Proveedor', key: 'p', render: (_, c) => `${c.proveedorRuc} - ${c.proveedorNombre}`, ellipsis: true },
    { title: 'Emision', dataIndex: 'fechaEmision', width: 110,
      render: (v: string) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Vencimiento', dataIndex: 'fechaVencimiento', width: 130,
      render: (v: string, c) => (
        <Space>
          {dayjs(v).format('DD/MM/YYYY')}
          {c.diasVencido > 0 && c.saldo > 0 && <Tag color="red">{c.diasVencido}d</Tag>}
        </Space>
      )},
    { title: 'Total', dataIndex: 'montoTotal', width: 110, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Pagado', dataIndex: 'montoPagado', width: 110, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Saldo', dataIndex: 'saldo', width: 110, align: 'right',
      render: (v: number) => <Text strong style={{ color: v > 0 ? '#ff4d4f' : '#52c41a' }}>
        ${Number(v).toFixed(2)}</Text> },
    { title: 'Estado', key: 'e', width: 130,
      render: (_, c) => estadoTag(c.estado, c.diasVencido) },
    { title: '', key: 'a', width: 50,
      render: (_, c) => (
        <Tooltip title="Ver detalle"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(c)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><BankOutlined /> Cuentas por pagar</Title>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={6}>
          <Card><Statistic title="CxP pendientes" value={cantPendiente} /></Card>
        </Col>
        <Col span={6}>
          <Card><Statistic title="Total adeudado" value={totalPendiente} precision={2} prefix="$" /></Card>
        </Col>
        <Col span={6}>
          <Card><Statistic title="Vencidas" value={cantVencidas}
                           valueStyle={{ color: cantVencidas > 0 ? '#ff4d4f' : undefined }} /></Card>
        </Col>
        <Col span={6}>
          <Card><Statistic title="Monto vencido" value={totalVencido} precision={2} prefix="$"
                           valueStyle={{ color: totalVencido > 0 ? '#ff4d4f' : undefined }} /></Card>
        </Col>
      </Row>

      <Card extra={
        <Space>
          <SelectorProveedor value={filtroProveedor} onChange={setFiltroProveedor}
                              placeholder="Filtrar por proveedor" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'PENDIENTE', label: 'Pendientes' },
                    { value: 'PARCIAL',   label: 'Parciales' },
                    { value: 'PAGADA',    label: 'Pagadas' },
                    { value: 'ANULADA',   label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
               pagination={{ pageSize: 20 }} />
      </Card>

      {/* Drawer detalle */}
      <Drawer title={cxpSel ? `CxP ${cxpSel.documentoNumero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={700}
              extra={cxpSel && cxpSel.saldo > 0 && cxpSel.estado !== 'ANULADA' && (
                <PermissionGate permiso="CXP_PAGAR">
                  <Button type="primary" icon={<DollarOutlined />} onClick={abrirPago}>Registrar pago</Button>
                </PermissionGate>
              )}>
        {cxpSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado" span={2}>{estadoTag(cxpSel.estado, cxpSel.diasVencido)}</Descriptions.Item>
              <Descriptions.Item label="Proveedor" span={2}>
                {cxpSel.proveedorRuc} - {cxpSel.proveedorNombre}
              </Descriptions.Item>
              <Descriptions.Item label="Tipo">{cxpSel.documentoTipo}</Descriptions.Item>
              <Descriptions.Item label="Documento">{cxpSel.documentoNumero}</Descriptions.Item>
              <Descriptions.Item label="Emision">{dayjs(cxpSel.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Vencimiento">{dayjs(cxpSel.fechaVencimiento).format('DD/MM/YYYY')}</Descriptions.Item>
            </Descriptions>

            <Row gutter={16} style={{ marginBottom: 16 }}>
              <Col span={8}>
                <Card size="small"><Statistic title="Total" value={cxpSel.montoTotal} precision={2} prefix="$" /></Card>
              </Col>
              <Col span={8}>
                <Card size="small"><Statistic title="Pagado" value={cxpSel.montoPagado} precision={2} prefix="$"
                                              valueStyle={{ color: '#52c41a' }} /></Card>
              </Col>
              <Col span={8}>
                <Card size="small"><Statistic title="Saldo" value={cxpSel.saldo} precision={2} prefix="$"
                                              valueStyle={{ color: cxpSel.saldo > 0 ? '#ff4d4f' : '#52c41a' }} /></Card>
              </Col>
            </Row>

            <Title level={5}>Pagos registrados</Title>
            <Table dataSource={pagos} rowKey="id" loading={loadingPagos} size="small" pagination={false}
                   locale={{ emptyText: 'Sin pagos registrados' }}
                   columns={[
                     { title: 'Fecha', dataIndex: 'fecha', width: 110,
                       render: (v) => dayjs(v).format('DD/MM/YYYY') },
                     { title: 'Monto', dataIndex: 'monto', width: 110, align: 'right',
                       render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
                     { title: 'Forma', dataIndex: 'formaPago', width: 130,
                       render: (v) => <Tag>{v}</Tag> },
                     { title: 'Referencia', dataIndex: 'referencia' },
                     { title: 'Usuario', dataIndex: 'usuario', width: 100 },
                   ]} />
          </>
        )}
      </Drawer>

      {/* Modal pago */}
      <Modal title="Registrar pago" open={openPago} onOk={registrarPago}
             onCancel={() => setOpenPago(false)} destroyOnClose okText="Registrar">
        {cxpSel && (
          <Alert type="info" showIcon style={{ marginBottom: 16 }}
                 message={`Saldo pendiente: $${Number(cxpSel.saldo).toFixed(2)}`} />
        )}
        <Form form={formPago} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="fecha" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="monto" label="Monto"
                          rules={[{ required: true, type: 'number', min: 0.01 }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" min={0.01} step={0.01}
                              max={cxpSel?.saldo} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="formaPago" label="Forma de pago" rules={[{ required: true }]}>
            <Select options={FORMAS_PAGO} />
          </Form.Item>
          <Form.Item name="referencia" label="Referencia (cheque, transferencia, etc.)">
            <Input maxLength={100} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={300} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
