import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography,
  Row, Col, Statistic, Empty, Alert, Drawer, Descriptions, Tooltip, Popconfirm, Tabs,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, UnlockOutlined, LockOutlined, ReloadOutlined,
  WalletOutlined, ArrowDownOutlined, ArrowUpOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cajaApi } from '../../api/caja';
import { cajasApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { AperturaCaja, MovimientoCaja, Caja, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const FORMAS_PAGO = [
  { value: 'EFECTIVO', label: 'Efectivo' },
  { value: 'TARJETA', label: 'Tarjeta' },
  { value: 'TRANSFERENCIA', label: 'Transferencia' },
  { value: 'CHEQUE', label: 'Cheque' },
  { value: 'OTRO', label: 'Otro' },
];

const tipoMovTag = (t: string) => {
  const map: Record<string, { color: string; label: string }> = {
    INGRESO:  { color: 'green', label: 'Ingreso' },
    EGRESO:   { color: 'red',   label: 'Egreso' },
    VENTA:    { color: 'blue',  label: 'Venta' },
    COBRO:    { color: 'cyan',  label: 'Cobro' },
  };
  const m = map[t] || { color: 'default', label: t };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const CajaPage = () => {
  const [miApertura, setMiApertura] = useState<AperturaCaja | null>(null);
  const [historial, setHistorial] = useState<Page<AperturaCaja>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20,
  });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(false);
  const [cajas, setCajas] = useState<Caja[]>([]);

  const [openAbrir, setOpenAbrir] = useState(false);
  const [openCerrar, setOpenCerrar] = useState(false);
  const [openMov, setOpenMov] = useState(false);
  const [formAbrir] = Form.useForm();
  const [formCerrar] = Form.useForm();
  const [formMov] = Form.useForm();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [aperturaSel, setAperturaSel] = useState<AperturaCaja | null>(null);
  const [movimientos, setMovimientos] = useState<MovimientoCaja[]>([]);
  const [loadingMov, setLoadingMov] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try {
      const [mia, hist] = await Promise.all([
        cajaApi.miApertura().catch(() => null),
        cajaApi.aperturas(undefined, undefined, page, 10),
      ]);
      setMiApertura(mia);
      setHistorial(hist);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); cajasApi.listar().then(setCajas); }, [page]);

  const abrir = async () => {
    const v = await formAbrir.validateFields();
    try {
      await cajaApi.abrir(v);
      message.success('Caja abierta');
      setOpenAbrir(false); formAbrir.resetFields();
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const cerrar = async () => {
    if (!miApertura) return;
    const v = await formCerrar.validateFields();
    try {
      await cajaApi.cerrar(miApertura.id, v);
      message.success('Caja cerrada');
      setOpenCerrar(false); formCerrar.resetFields();
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const movimiento = async () => {
    if (!miApertura) return;
    const v = await formMov.validateFields();
    try {
      await cajaApi.movimiento(miApertura.id, v);
      message.success('Movimiento registrado');
      setOpenMov(false); formMov.resetFields();
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const verDetalle = async (a: AperturaCaja) => {
    setAperturaSel(a); setDrawerOpen(true); setLoadingMov(true);
    try { setMovimientos(await cajaApi.movimientos(a.id)); }
    finally { setLoadingMov(false); }
  };

  const histColumns: ColumnsType<AperturaCaja> = [
    { title: 'Caja', dataIndex: 'cajaNombre', width: 140 },
    { title: 'Cajero', dataIndex: 'usuario', width: 120 },
    { title: 'Apertura', dataIndex: 'fechaApertura', width: 150,
      render: (v) => dayjs(v).format('DD/MM/YYYY HH:mm') },
    { title: 'Cierre', dataIndex: 'fechaCierre', width: 150,
      render: (v) => v ? dayjs(v).format('DD/MM/YYYY HH:mm') : '-' },
    { title: 'Inicial', dataIndex: 'montoInicial', width: 100, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Esperado', dataIndex: 'montoEsperado', width: 110, align: 'right',
      render: (v?: number) => v != null ? `$${Number(v).toFixed(2)}` : '-' },
    { title: 'Fisico', dataIndex: 'montoFisico', width: 110, align: 'right',
      render: (v?: number) => v != null ? `$${Number(v).toFixed(2)}` : '-' },
    { title: 'Diferencia', dataIndex: 'diferencia', width: 110, align: 'right',
      render: (v?: number) => v == null ? '-' :
        <Text strong style={{ color: v > 0 ? '#52c41a' : v < 0 ? '#ff4d4f' : undefined }}>
          ${Number(v).toFixed(2)}
        </Text> },
    { title: 'Estado', dataIndex: 'estado', width: 100,
      render: (v) => <Tag color={v === 'ABIERTA' ? 'green' : 'default'}>{v}</Tag> },
    { title: '', key: 'a', width: 50,
      render: (_, a) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(a)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><WalletOutlined /> Caja</Title>

      {/* Mi caja activa */}
      {miApertura ? (
        <Card style={{ marginBottom: 16 }} title={
          <Space>
            <Tag color="green">ABIERTA</Tag>
            <span>{miApertura.cajaNombre} - {miApertura.usuario}</span>
            <Text type="secondary" style={{ fontSize: 12, fontWeight: 'normal' }}>
              desde {dayjs(miApertura.fechaApertura).format('DD/MM/YYYY HH:mm')}
            </Text>
          </Space>
        } extra={
          <Space>
            <PermissionGate permiso="CAJA_OPERAR">
              <Button icon={<ArrowDownOutlined />} onClick={() => {
                formMov.resetFields(); formMov.setFieldsValue({ tipo: 'INGRESO', formaPago: 'EFECTIVO' });
                setOpenMov(true);
              }}>Movimiento manual</Button>
              <Button danger icon={<LockOutlined />} onClick={() => {
                formCerrar.resetFields();
                formCerrar.setFieldsValue({ montoFisico: miApertura.totalEfectivoEnCaja });
                setOpenCerrar(true);
              }}>Cerrar caja</Button>
            </PermissionGate>
          </Space>
        }>
          <Row gutter={16}>
            <Col span={4}>
              <Statistic title="Inicial" value={miApertura.montoInicial} precision={2} prefix="$" />
            </Col>
            <Col span={4}>
              <Statistic title="Ventas" value={miApertura.totalVentas} precision={2} prefix="$"
                          valueStyle={{ color: '#1677ff' }} />
            </Col>
            <Col span={4}>
              <Statistic title="Cobros" value={miApertura.totalCobros} precision={2} prefix="$"
                          valueStyle={{ color: '#13c2c2' }} />
            </Col>
            <Col span={4}>
              <Statistic title="Otros ingresos" value={miApertura.totalIngresosOtros} precision={2} prefix="$"
                          valueStyle={{ color: '#52c41a' }} />
            </Col>
            <Col span={4}>
              <Statistic title="Egresos" value={miApertura.totalEgresos} precision={2} prefix="$"
                          valueStyle={{ color: '#ff4d4f' }} />
            </Col>
            <Col span={4}>
              <Statistic title="Efectivo en caja" value={miApertura.totalEfectivoEnCaja} precision={2} prefix="$"
                          valueStyle={{ color: '#722ed1', fontWeight: 700 }} />
            </Col>
          </Row>
        </Card>
      ) : (
        <Card style={{ marginBottom: 16 }}>
          <Empty description="No tienes una caja abierta">
            <PermissionGate permiso="CAJA_OPERAR">
              <Button type="primary" icon={<UnlockOutlined />} onClick={() => setOpenAbrir(true)}>
                Abrir caja
              </Button>
            </PermissionGate>
          </Empty>
        </Card>
      )}

      {/* Historial */}
      <Card title="Historial de aperturas"
            extra={<Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>}>
        <Table rowKey="id" columns={histColumns} dataSource={historial.content} loading={loading}
               pagination={{
                 current: historial.number + 1, pageSize: historial.size, total: historial.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }}
               size="small" />
      </Card>

      {/* Modal abrir */}
      <Modal title="Abrir caja" open={openAbrir} onOk={abrir}
             onCancel={() => setOpenAbrir(false)} destroyOnClose>
        <Form form={formAbrir} layout="vertical" initialValues={{ montoInicial: 0 }}>
          <Form.Item name="cajaId" label="Caja" rules={[{ required: true }]}>
            <Select options={cajas.map(c => ({ value: c.id, label: `${c.codigo} - ${c.nombre}` }))} />
          </Form.Item>
          <Form.Item name="montoInicial" label="Monto inicial en efectivo"
                     rules={[{ required: true, type: 'number', min: 0 }]}>
            <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$" />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal cerrar */}
      <Modal title="Cerrar caja" open={openCerrar} onOk={cerrar}
             onCancel={() => setOpenCerrar(false)} destroyOnClose
             okText="Cerrar" okButtonProps={{ danger: true }}>
        {miApertura && (
          <Alert type="warning" showIcon style={{ marginBottom: 16 }}
                 message={`Sistema esperado: $${Number(miApertura.totalEfectivoEnCaja).toFixed(2)}`}
                 description="Cuenta el efectivo fisico y registra el monto exacto. La diferencia quedara registrada." />
        )}
        <Form form={formCerrar} layout="vertical">
          <Form.Item name="montoFisico" label="Monto fisico contado"
                     rules={[{ required: true, type: 'number', min: 0 }]}>
            <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$" />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion del cierre">
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal movimiento */}
      <Modal title="Movimiento manual de caja" open={openMov} onOk={movimiento}
             onCancel={() => setOpenMov(false)} destroyOnClose>
        <Form form={formMov} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="tipo" label="Tipo" rules={[{ required: true }]}>
                <Select options={[
                  { value: 'INGRESO', label: 'Ingreso (suma)' },
                  { value: 'EGRESO',  label: 'Egreso (resta)' },
                ]} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="formaPago" label="Forma de pago">
                <Select options={FORMAS_PAGO} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="monto" label="Monto" rules={[{ required: true, type: 'number', min: 0.01 }]}>
            <InputNumber min={0.01} step={0.01} style={{ width: '100%' }} prefix="$" />
          </Form.Item>
          <Form.Item name="descripcion" label="Descripcion" rules={[{ required: true, max: 300 }]}>
            <Input.TextArea rows={2} placeholder="p.ej. Pago de gasolina, devolucion al cliente, etc." />
          </Form.Item>
        </Form>
      </Modal>

      {/* Drawer detalle apertura */}
      <Drawer title={aperturaSel ? `Apertura #${aperturaSel.id}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={800}>
        {aperturaSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Caja">{aperturaSel.cajaNombre}</Descriptions.Item>
              <Descriptions.Item label="Estado"><Tag color={aperturaSel.estado === 'ABIERTA' ? 'green' : 'default'}>{aperturaSel.estado}</Tag></Descriptions.Item>
              <Descriptions.Item label="Cajero">{aperturaSel.usuario}</Descriptions.Item>
              <Descriptions.Item label="Apertura">{dayjs(aperturaSel.fechaApertura).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              {aperturaSel.fechaCierre && (
                <Descriptions.Item label="Cierre" span={2}>{dayjs(aperturaSel.fechaCierre).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              )}
              <Descriptions.Item label="Inicial">${Number(aperturaSel.montoInicial).toFixed(2)}</Descriptions.Item>
              {aperturaSel.montoEsperado != null && (
                <Descriptions.Item label="Esperado">${Number(aperturaSel.montoEsperado).toFixed(2)}</Descriptions.Item>
              )}
              {aperturaSel.montoFisico != null && (
                <Descriptions.Item label="Fisico">${Number(aperturaSel.montoFisico).toFixed(2)}</Descriptions.Item>
              )}
              {aperturaSel.diferencia != null && (
                <Descriptions.Item label="Diferencia">
                  <Text strong style={{ color: aperturaSel.diferencia! >= 0 ? '#52c41a' : '#ff4d4f' }}>
                    ${Number(aperturaSel.diferencia).toFixed(2)}
                  </Text>
                </Descriptions.Item>
              )}
              {aperturaSel.observacionApertura && (
                <Descriptions.Item label="Obs. apertura" span={2}>{aperturaSel.observacionApertura}</Descriptions.Item>
              )}
              {aperturaSel.observacionCierre && (
                <Descriptions.Item label="Obs. cierre" span={2}>{aperturaSel.observacionCierre}</Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Movimientos</Title>
            <Table dataSource={movimientos} rowKey="id" loading={loadingMov} size="small" pagination={false}
                   columns={[
                     { title: 'Fecha', dataIndex: 'fecha', width: 140,
                       render: (v) => dayjs(v).format('DD/MM HH:mm') },
                     { title: 'Tipo', dataIndex: 'tipo', width: 90, render: tipoMovTag },
                     { title: 'Forma', dataIndex: 'formaPago', width: 110,
                       render: (v) => <Tag>{v}</Tag> },
                     { title: 'Monto', dataIndex: 'monto', width: 100, align: 'right',
                       render: (v: number, m) => (
                         <Text strong style={{ color: m.tipo === 'EGRESO' ? '#ff4d4f' : '#52c41a' }}>
                           {m.tipo === 'EGRESO' ? '-' : '+'}${Number(v).toFixed(2)}
                         </Text>
                       )},
                     { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
                     { title: 'Doc', dataIndex: 'documentoNumero', width: 110,
                       render: (v) => v ? <Text code>{v}</Text> : '-' },
                   ]} />
          </>
        )}
      </Drawer>
    </div>
  );
};
