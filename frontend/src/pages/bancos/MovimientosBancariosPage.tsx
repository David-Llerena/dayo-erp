import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message,
  Tag, Space, Typography, Row, Col, Tooltip, Switch,
} from 'antd';
import {
  PlusOutlined, ReloadOutlined, SwapOutlined, ArrowDownOutlined, ArrowUpOutlined, EyeOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cuentasBancariasApi, movimientosBancariosApi } from '../../api/bancos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { CuentaBancaria, MovimientoBancario, Page, TransferenciaBancaria } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const TIPOS_MOVIMIENTO = [
  { value: 'DEPOSITO',          label: 'Deposito',           entrada: true },
  { value: 'RETIRO',            label: 'Retiro',             entrada: false },
  { value: 'COMISION',          label: 'Comision bancaria',  entrada: false },
  { value: 'INTERES',           label: 'Interes ganado',     entrada: true },
  { value: 'CHEQUE_EMITIDO',    label: 'Cheque emitido',     entrada: false },
  { value: 'CHEQUE_DEPOSITADO', label: 'Cheque depositado',  entrada: true },
  { value: 'AJUSTE_POS',        label: 'Ajuste positivo',    entrada: true },
  { value: 'AJUSTE_NEG',        label: 'Ajuste negativo',    entrada: false },
];

const TIPOS_LABEL: Record<string, string> = Object.fromEntries(
  TIPOS_MOVIMIENTO.map(t => [t.value, t.label]).concat([
    ['TRANSF_ENVIADA',  'Transferencia enviada'],
    ['TRANSF_RECIBIDA', 'Transferencia recibida'],
    ['COBRO_CLIENTE',   'Cobro de cliente'],
    ['PAGO_PROVEEDOR',  'Pago a proveedor'],
  ])
);

const tipoTag = (tipo: string) => {
  const entrada = ['DEPOSITO', 'TRANSF_RECIBIDA', 'COBRO_CLIENTE', 'INTERES', 'AJUSTE_POS', 'CHEQUE_DEPOSITADO']
    .includes(tipo);
  return (
    <Tag color={entrada ? 'green' : 'red'}>
      {entrada ? <ArrowDownOutlined /> : <ArrowUpOutlined />} {TIPOS_LABEL[tipo] || tipo}
    </Tag>
  );
};

const esEntrada = (tipo: string) =>
  ['DEPOSITO', 'TRANSF_RECIBIDA', 'COBRO_CLIENTE', 'INTERES', 'AJUSTE_POS', 'CHEQUE_DEPOSITADO'].includes(tipo);

export const MovimientosBancariosPage = () => {
  const [cuentas, setCuentas] = useState<CuentaBancaria[]>([]);
  const [cuentaId, setCuentaId] = useState<number | undefined>();
  const [data, setData] = useState<Page<MovimientoBancario>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 30,
  });
  const [page, setPage] = useState(0);
  const [filtroTipo, setFiltroTipo] = useState<string | undefined>();
  const [soloNoConciliados, setSoloNoConciliados] = useState(false);
  const [loading, setLoading] = useState(false);

  const [openMov, setOpenMov] = useState(false);
  const [openTransf, setOpenTransf] = useState(false);
  const [formMov] = Form.useForm();
  const [formTransf] = Form.useForm();

  const cargarCuentas = async () => {
    const cs = await cuentasBancariasApi.listar();
    const activas = cs.filter(c => c.activo);
    setCuentas(activas);
    if (activas.length > 0 && !cuentaId) setCuentaId(activas[0].id);
  };

  const cargarMov = async () => {
    if (!cuentaId) return;
    setLoading(true);
    try {
      setData(await movimientosBancariosApi.buscar(
        cuentaId, filtroTipo, undefined, undefined, soloNoConciliados, page, 30));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargarCuentas(); }, []);
  useEffect(() => { cargarMov(); }, [cuentaId, filtroTipo, soloNoConciliados, page]);

  const crearMov = async () => {
    const v = await formMov.validateFields();
    try {
      await movimientosBancariosApi.crear({
        ...v, fecha: v.fecha.format('YYYY-MM-DD'), cuentaBancariaId: cuentaId,
      });
      message.success('Movimiento registrado');
      setOpenMov(false); formMov.resetFields();
      cargarMov(); cargarCuentas();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const crearTransf = async () => {
    const v = await formTransf.validateFields();
    try {
      await movimientosBancariosApi.crearTransferencia({
        ...v, fecha: v.fecha.format('YYYY-MM-DD'),
      });
      message.success('Transferencia registrada');
      setOpenTransf(false); formTransf.resetFields();
      cargarMov(); cargarCuentas();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const cuentaSeleccionada = cuentas.find(c => c.id === cuentaId);

  const columns: ColumnsType<MovimientoBancario> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Fecha', dataIndex: 'fecha', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Tipo', dataIndex: 'tipo', width: 200, render: tipoTag },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true,
      render: (v, m) => (
        <div>
          <div>{v}</div>
          {m.referencia && <Text type="secondary" style={{ fontSize: 11 }}>Ref: {m.referencia}</Text>}
        </div>
      )},
    { title: 'Doc.', key: 'd', width: 110,
      render: (_, m) => m.documentoNumero ? (
        <Text code style={{ fontSize: 10 }}>{m.documentoTipo} {m.documentoNumero}</Text>
      ) : '-' },
    { title: 'Monto', dataIndex: 'monto', width: 120, align: 'right',
      render: (v: number, m) => (
        <Text strong style={{ color: esEntrada(m.tipo) ? '#52c41a' : '#ff4d4f' }}>
          {esEntrada(m.tipo) ? '+' : '-'}${Number(v).toFixed(2)}
        </Text>
      )},
    { title: 'Saldo', dataIndex: 'saldoDespues', width: 120, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Concil.', dataIndex: 'conciliado', width: 80,
      render: (v) => v ? <Tag color="green">✓</Tag> : <Tag>—</Tag> },
  ];

  return (
    <div>
      <Title level={2}>🏦 Movimientos bancarios</Title>

      <Card extra={
        <Space wrap>
          <Select value={cuentaId} onChange={setCuentaId} style={{ width: 280 }}
                  placeholder="Seleccionar cuenta"
                  options={cuentas.map(c => ({
                    value: c.id, label: `${c.alias} - ${c.bancoNombre}`,
                  }))} />
          <Select placeholder="Tipo" value={filtroTipo} onChange={setFiltroTipo}
                  allowClear style={{ width: 180 }}
                  options={Object.entries(TIPOS_LABEL).map(([v, l]) => ({ value: v, label: l }))} />
          <Space>
            <Switch checked={soloNoConciliados} onChange={setSoloNoConciliados} />
            <Text>Solo no conciliados</Text>
          </Space>
          <Button icon={<ReloadOutlined />} onClick={cargarMov}>Recargar</Button>
          <PermissionGate permiso="BANCO_MOVIMIENTO">
            <Button icon={<SwapOutlined />} onClick={() => {
              formTransf.resetFields();
              formTransf.setFieldsValue({ fecha: dayjs(), cuentaOrigenId: cuentaId });
              setOpenTransf(true);
            }}>Transferir</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              if (!cuentaId) { message.error('Selecciona una cuenta'); return; }
              formMov.resetFields();
              formMov.setFieldsValue({ fecha: dayjs(), tipo: 'DEPOSITO' });
              setOpenMov(true);
            }}>Nuevo movimiento</Button>
          </PermissionGate>
        </Space>
      }>
        {cuentaSeleccionada && (
          <Row gutter={16} style={{ marginBottom: 16 }}>
            <Col span={8}>
              <Card size="small" style={{ background: '#f0f7ff' }}>
                <Text type="secondary">Saldo actual ERP</Text>
                <div style={{ fontSize: 20, fontWeight: 700, color: '#1677ff' }}>
                  ${Number(cuentaSeleccionada.saldoActual).toFixed(2)}
                </div>
              </Card>
            </Col>
            <Col span={8}>
              <Card size="small" style={{ background: '#f6ffed' }}>
                <Text type="secondary">Saldo conciliado</Text>
                <div style={{ fontSize: 20, fontWeight: 700, color: '#52c41a' }}>
                  ${Number(cuentaSeleccionada.saldoConciliado).toFixed(2)}
                </div>
              </Card>
            </Col>
            <Col span={8}>
              <Card size="small" style={{ background: '#fff7e6' }}>
                <Text type="secondary">Diferencia (no conciliado)</Text>
                <div style={{ fontSize: 20, fontWeight: 700, color: '#fa8c16' }}>
                  ${(Number(cuentaSeleccionada.saldoActual) - Number(cuentaSeleccionada.saldoConciliado)).toFixed(2)}
                </div>
              </Card>
            </Col>
          </Row>
        )}

        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }}
               size="small" />
      </Card>

      <Modal title="Nuevo movimiento bancario" open={openMov} onOk={crearMov}
             onCancel={() => setOpenMov(false)} destroyOnClose width={520}>
        <Form form={formMov} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="fecha" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="tipo" label="Tipo" rules={[{ required: true }]}>
                <Select options={TIPOS_MOVIMIENTO.map(t => ({ value: t.value, label: t.label }))} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="monto" label="Monto" rules={[{ required: true, type: 'number', min: 0.01 }]}>
            <InputNumber style={{ width: '100%' }} prefix="$" min={0.01} step={0.01} />
          </Form.Item>
          <Form.Item name="descripcion" label="Descripcion" rules={[{ required: true, max: 300 }]}>
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item name="referencia" label="Referencia">
            <Input maxLength={100} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal title="Transferencia entre cuentas" open={openTransf} onOk={crearTransf}
             onCancel={() => setOpenTransf(false)} destroyOnClose width={580}>
        <Form form={formTransf} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="cuentaOrigenId" label="Cuenta origen" rules={[{ required: true }]}>
                <Select options={cuentas.map(c => ({
                  value: c.id, label: `${c.alias} ($${Number(c.saldoActual).toFixed(2)})`,
                }))} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="cuentaDestinoId" label="Cuenta destino" rules={[{ required: true }]}>
                <Select options={cuentas.map(c => ({
                  value: c.id, label: `${c.alias} ($${Number(c.saldoActual).toFixed(2)})`,
                }))} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="fecha" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="monto" label="Monto" rules={[{ required: true, type: 'number', min: 0.01 }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" min={0.01} step={0.01} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="descripcion" label="Descripcion" rules={[{ required: true, max: 300 }]}>
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item name="referencia" label="Referencia">
            <Input maxLength={100} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
