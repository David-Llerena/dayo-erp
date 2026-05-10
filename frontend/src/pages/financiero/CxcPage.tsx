import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Row, Col, Statistic, Alert,
} from 'antd';
import {
  EyeOutlined, DollarOutlined, ReloadOutlined, BankOutlined, LinkOutlined, CopyOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cxcApi } from '../../api/ventas';
import { ordenesPagoApi } from '../../api/pagos';
import { SelectorCliente } from '../../components/maestros/SelectorCliente';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Cxc, Cobro } from '../../types';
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
  if (e === 'COBRADA') return <Tag color="green">Cobrada</Tag>;
  if (e === 'ANULADA') return <Tag color="red">Anulada</Tag>;
  if (e === 'PARCIAL') return <Tag color="blue">Parcial{dias > 0 ? ` (${dias}d)` : ''}</Tag>;
  if (dias > 0) return <Tag color="red">Vencida ({dias}d)</Tag>;
  return <Tag>Pendiente</Tag>;
};

export const CxcPage = () => {
  const [data, setData] = useState<Cxc[]>([]);
  const [loading, setLoading] = useState(false);
  const [filtroCliente, setFiltroCliente] = useState<number | undefined>();
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [cxcSel, setCxcSel] = useState<Cxc | null>(null);
  const [cobros, setCobros] = useState<Cobro[]>([]);
  const [loadingCobros, setLoadingCobros] = useState(false);

  const [openCobro, setOpenCobro] = useState(false);
  const [formCobro] = Form.useForm();

  const [openLink, setOpenLink] = useState(false);
  const [linkGenerado, setLinkGenerado] = useState<string>('');
  const [generandoLink, setGenerandoLink] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try { setData(await cxcApi.buscar(filtroCliente, filtroEstado)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [filtroCliente, filtroEstado]);

  const verDetalle = async (c: Cxc) => {
    setCxcSel(c); setDrawerOpen(true); setLoadingCobros(true);
    try { setCobros(await cxcApi.cobros(c.id)); }
    finally { setLoadingCobros(false); }
  };

  const abrirCobro = () => {
    formCobro.resetFields();
    formCobro.setFieldsValue({ fecha: dayjs(), monto: cxcSel?.saldo, formaPago: 'EFECTIVO' });
    setOpenCobro(true);
  };

  const generarLinkPago = async () => {
    if (!cxcSel) return;
    setGenerandoLink(true);
    try {
      const orden = await ordenesPagoApi.crearDesdeCxc(cxcSel.id, 72);
      setLinkGenerado(orden.urlPago);
      setOpenLink(true);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error generando link'); }
    finally { setGenerandoLink(false); }
  };

  const registrarCobro = async () => {
    if (!cxcSel) return;
    const v = await formCobro.validateFields();
    try {
      await cxcApi.registrarCobro(cxcSel.id, {
        fecha: v.fecha.format('YYYY-MM-DD'),
        monto: v.monto, formaPago: v.formaPago,
        referencia: v.referencia, observacion: v.observacion,
      });
      message.success('Cobro registrado');
      setOpenCobro(false);
      const cxcAct = await cxcApi.obtener(cxcSel.id);
      setCxcSel(cxcAct);
      setCobros(await cxcApi.cobros(cxcSel.id));
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const totalPendiente = data.filter(c => c.estado !== 'COBRADA' && c.estado !== 'ANULADA')
    .reduce((acc, c) => acc + Number(c.saldo), 0);
  const cantPendiente = data.filter(c => c.estado !== 'COBRADA' && c.estado !== 'ANULADA').length;
  const cantVencidas = data.filter(c => c.diasVencido > 0 && c.saldo > 0).length;
  const totalVencido = data.filter(c => c.diasVencido > 0)
    .reduce((acc, c) => acc + Number(c.saldo), 0);

  const columns: ColumnsType<Cxc> = [
    { title: 'Documento', dataIndex: 'documentoNumero', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Cliente', key: 'c', render: (_, c) => `${c.clienteIdentif} - ${c.clienteNombre}`, ellipsis: true },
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
    { title: 'Cobrado', dataIndex: 'montoCobrado', width: 110, align: 'right',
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
      <Title level={2}><BankOutlined /> Cuentas por cobrar</Title>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={6}>
          <Card><Statistic title="CxC pendientes" value={cantPendiente} /></Card>
        </Col>
        <Col span={6}>
          <Card><Statistic title="Por cobrar" value={totalPendiente} precision={2} prefix="$" /></Card>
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
          <SelectorCliente value={filtroCliente} onChange={setFiltroCliente}
                            placeholder="Filtrar cliente" style={{ width: 280 }} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 140 }}
                  options={[
                    { value: 'PENDIENTE', label: 'Pendientes' },
                    { value: 'PARCIAL',   label: 'Parciales' },
                    { value: 'COBRADA',   label: 'Cobradas' },
                    { value: 'ANULADA',   label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
               pagination={{ pageSize: 20 }} />
      </Card>

      <Drawer title={cxcSel ? `CxC ${cxcSel.documentoNumero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={700}
              extra={cxcSel && cxcSel.saldo > 0 && cxcSel.estado !== 'ANULADA' && (
                <Space>
                  <PermissionGate permiso="PAGOS_GENERAR">
                    <Button icon={<LinkOutlined />} onClick={generarLinkPago} loading={generandoLink}>
                      Generar link de pago
                    </Button>
                  </PermissionGate>
                  <PermissionGate permiso="CXC_COBRAR">
                    <Button type="primary" icon={<DollarOutlined />} onClick={abrirCobro}>Registrar cobro</Button>
                  </PermissionGate>
                </Space>
              )}>
        {cxcSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado" span={2}>{estadoTag(cxcSel.estado, cxcSel.diasVencido)}</Descriptions.Item>
              <Descriptions.Item label="Cliente" span={2}>
                {cxcSel.clienteIdentif} - {cxcSel.clienteNombre}
              </Descriptions.Item>
              <Descriptions.Item label="Tipo">{cxcSel.documentoTipo}</Descriptions.Item>
              <Descriptions.Item label="Documento">{cxcSel.documentoNumero}</Descriptions.Item>
              <Descriptions.Item label="Emision">{dayjs(cxcSel.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Vencimiento">{dayjs(cxcSel.fechaVencimiento).format('DD/MM/YYYY')}</Descriptions.Item>
            </Descriptions>

            <Row gutter={16} style={{ marginBottom: 16 }}>
              <Col span={8}>
                <Card size="small"><Statistic title="Total" value={cxcSel.montoTotal} precision={2} prefix="$" /></Card>
              </Col>
              <Col span={8}>
                <Card size="small"><Statistic title="Cobrado" value={cxcSel.montoCobrado} precision={2} prefix="$"
                                              valueStyle={{ color: '#52c41a' }} /></Card>
              </Col>
              <Col span={8}>
                <Card size="small"><Statistic title="Saldo" value={cxcSel.saldo} precision={2} prefix="$"
                                              valueStyle={{ color: cxcSel.saldo > 0 ? '#ff4d4f' : '#52c41a' }} /></Card>
              </Col>
            </Row>

            <Title level={5}>Cobros registrados</Title>
            <Table dataSource={cobros} rowKey="id" loading={loadingCobros} size="small" pagination={false}
                   locale={{ emptyText: 'Sin cobros registrados' }}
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

      <Modal title="Registrar cobro" open={openCobro} onOk={registrarCobro}
             onCancel={() => setOpenCobro(false)} destroyOnClose okText="Registrar">
        {cxcSel && (
          <Alert type="info" showIcon style={{ marginBottom: 16 }}
                 message={`Saldo pendiente: $${Number(cxcSel.saldo).toFixed(2)}`} />
        )}
        <Form form={formCobro} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="fecha" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="monto" label="Monto" rules={[{ required: true, type: 'number', min: 0.01 }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" min={0.01} step={0.01}
                              max={cxcSel?.saldo} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="formaPago" label="Forma de pago" rules={[{ required: true }]}>
            <Select options={FORMAS_PAGO} />
          </Form.Item>
          <Form.Item name="referencia" label="Referencia">
            <Input maxLength={100} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={300} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal title="Link de pago generado" open={openLink} onCancel={() => setOpenLink(false)}
             footer={<Button type="primary" onClick={() => setOpenLink(false)}>Cerrar</Button>}>
        <Alert type="success" showIcon style={{ marginBottom: 16 }}
               message="Comparte este link con tu cliente"
               description="El link es valido por 72 horas. Cuando el cliente lo abra podra elegir el metodo de pago disponible." />
        <Space.Compact style={{ width: '100%' }}>
          <Input value={linkGenerado} readOnly />
          <Button icon={<CopyOutlined />} onClick={() => {
            navigator.clipboard.writeText(linkGenerado);
            message.success('Link copiado');
          }}>Copiar</Button>
        </Space.Compact>
      </Modal>
    </div>
  );
};
