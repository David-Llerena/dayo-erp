import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message,
  Tag, Space, Typography, Drawer, Descriptions, Tooltip, Row, Col, Alert, Divider, Statistic,
  Popconfirm,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, ReloadOutlined, FileTextOutlined, CloseOutlined, DeleteOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { asientosApi, planCuentasApi } from '../../api/contabilidad';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Asiento, CuentaContable, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const tipoAsientoTag = (t: string) => {
  const map: Record<string, { c: string; l: string }> = {
    MANUAL:           { c: 'default', l: 'Manual' },
    VENTA:            { c: 'green',   l: 'Venta' },
    COMPRA:           { c: 'blue',    l: 'Compra' },
    COBRO:            { c: 'cyan',    l: 'Cobro' },
    PAGO:             { c: 'orange',  l: 'Pago' },
    TRANSFERENCIA:    { c: 'purple',  l: 'Transferencia' },
    NOTA_CREDITO:     { c: 'magenta', l: 'Nota credito' },
    AJUSTE_INVENTARIO:{ c: 'gold',    l: 'Ajuste inv.' },
    APERTURA:         { c: 'blue',    l: 'Apertura' },
    CIERRE:           { c: 'red',     l: 'Cierre' },
    REVERSA:          { c: 'red',     l: 'Reversa' },
  };
  const m = map[t] || { c: 'default', l: t };
  return <Tag color={m.c}>{m.l}</Tag>;
};

const estadoTag = (e: string) =>
  e === 'CONTABILIZADO' ? <Tag color="green">Contabilizado</Tag>
                        : <Tag color="red">Anulado</Tag>;

interface LineaForm {
  cuentaId?: number;
  debe?: number;
  haber?: number;
  descripcion?: string;
}

export const AsientosPage = () => {
  const [data, setData] = useState<Page<Asiento>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20
  });
  const [page, setPage] = useState(0);
  const [filtroTipo, setFiltroTipo] = useState<string | undefined>();
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroRango, setFiltroRango] = useState<any>();
  const [loading, setLoading] = useState(false);
  const [cuentasMov, setCuentasMov] = useState<CuentaContable[]>([]);

  const [openCrear, setOpenCrear] = useState(false);
  const [formCrear] = Form.useForm();
  const [lineas, setLineas] = useState<LineaForm[]>([{}, {}]);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [asientoSel, setAsientoSel] = useState<Asiento | null>(null);

  const [openAnular, setOpenAnular] = useState(false);
  const [formAnular] = Form.useForm();

  useEffect(() => {
    planCuentasApi.cuentasMovimiento().then(setCuentasMov);
  }, []);

  const cargar = async () => {
    setLoading(true);
    try {
      const desde = filtroRango?.[0]?.format('YYYY-MM-DD');
      const hasta = filtroRango?.[1]?.format('YYYY-MM-DD');
      setData(await asientosApi.buscar(filtroTipo, filtroEstado, desde, hasta, undefined, page, 20));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroTipo, filtroEstado, filtroRango]);

  const verDetalle = async (a: Asiento) => {
    setDrawerOpen(true);
    try { setAsientoSel(await asientosApi.obtener(a.id)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const agregarLinea = () => setLineas([...lineas, {}]);
  const quitarLinea = (i: number) => setLineas(lineas.filter((_, idx) => idx !== i));
  const actualizarLinea = (i: number, campo: keyof LineaForm, valor: any) => {
    const ns = [...lineas];
    ns[i] = { ...ns[i], [campo]: valor };
    setLineas(ns);
  };

  const totales = lineas.reduce(
    (acc, l) => ({
      debe: acc.debe + (Number(l.debe) || 0),
      haber: acc.haber + (Number(l.haber) || 0),
    }),
    { debe: 0, haber: 0 }
  );

  const balanceado = Math.abs(totales.debe - totales.haber) < 0.01 && totales.debe > 0;

  const crear = async () => {
    const v = await formCrear.validateFields();
    if (!balanceado) { message.error('El asiento no esta balanceado'); return; }
    const lineasValidas = lineas.filter(l => l.cuentaId && (l.debe || l.haber));
    if (lineasValidas.length < 2) { message.error('Minimo 2 lineas'); return; }
    try {
      await asientosApi.crearManual({
        fecha: v.fecha.format('YYYY-MM-DD'),
        descripcion: v.descripcion,
        referencia: v.referencia,
        lineas: lineasValidas.map(l => ({
          cuentaId: l.cuentaId,
          debe: l.debe || 0, haber: l.haber || 0,
          descripcion: l.descripcion,
        })),
      });
      message.success('Asiento contabilizado');
      setOpenCrear(false); formCrear.resetFields();
      setLineas([{}, {}]); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const anular = async () => {
    if (!asientoSel) return;
    const v = await formAnular.validateFields();
    try {
      await asientosApi.anular(asientoSel.id, v.motivo);
      message.success('Asiento anulado, reversa generada');
      setOpenAnular(false); formAnular.resetFields();
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Asiento> = [
    { title: 'Numero', dataIndex: 'numero', width: 130, render: (v) => <Text code>{v}</Text> },
    { title: 'Fecha', dataIndex: 'fecha', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Tipo', dataIndex: 'tipo', width: 130, render: tipoAsientoTag },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Doc.', key: 'd', width: 130,
      render: (_, a) => a.documentoNumero ? (
        <Text code style={{ fontSize: 10 }}>{a.documentoTipo} {a.documentoNumero}</Text>
      ) : '-' },
    { title: 'Total', dataIndex: 'totalDebe', width: 110, align: 'right',
      render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
    { title: 'Estado', dataIndex: 'estado', width: 130, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, a) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(a)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><FileTextOutlined /> Asientos contables</Title>

      <Card extra={
        <Space wrap>
          <DatePicker.RangePicker value={filtroRango} onChange={setFiltroRango} format="DD/MM/YYYY" />
          <Select placeholder="Tipo" value={filtroTipo} onChange={setFiltroTipo}
                  allowClear style={{ width: 160 }}
                  options={[
                    { value: 'MANUAL',           label: 'Manual' },
                    { value: 'VENTA',            label: 'Venta' },
                    { value: 'COMPRA',           label: 'Compra' },
                    { value: 'COBRO',            label: 'Cobro' },
                    { value: 'PAGO',             label: 'Pago' },
                    { value: 'TRANSFERENCIA',    label: 'Transferencia' },
                    { value: 'NOTA_CREDITO',     label: 'Nota credito' },
                    { value: 'REVERSA',          label: 'Reversa' },
                  ]} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado}
                  allowClear style={{ width: 160 }}
                  options={[
                    { value: 'CONTABILIZADO', label: 'Contabilizado' },
                    { value: 'ANULADO',       label: 'Anulado' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="ASIENTO_MANUAL">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              formCrear.resetFields();
              formCrear.setFieldsValue({ fecha: dayjs() });
              setLineas([{}, {}]);
              setOpenCrear(true);
            }}>Nuevo asiento</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      {/* Modal crear asiento manual */}
      <Modal title="Nuevo asiento manual" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose width={1100}
             okText="Contabilizar" okButtonProps={{ disabled: !balanceado }}>
        <Form form={formCrear} layout="vertical">
          <Row gutter={12}>
            <Col span={6}>
              <Form.Item name="fecha" label="Fecha" rules={[{ required: true }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="descripcion" label="Descripcion" rules={[{ required: true, max: 500 }]}>
                <Input />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="referencia" label="Referencia">
                <Input maxLength={100} />
              </Form.Item>
            </Col>
          </Row>

          <Divider style={{ margin: '12px 0' }} />
          <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between' }}>
            <Text strong>Lineas del asiento</Text>
            <Button size="small" type="dashed" icon={<PlusOutlined />} onClick={agregarLinea}>
              Agregar linea
            </Button>
          </div>

          <Table dataSource={lineas} pagination={false} size="small" rowKey={(_, i) => String(i)}
                 columns={[
                   { title: 'Cuenta', width: 380, render: (_, l, i) => (
                     <Select showSearch optionFilterProp="label" style={{ width: '100%' }}
                             value={l.cuentaId}
                             onChange={(v) => actualizarLinea(i, 'cuentaId', v)}
                             options={cuentasMov.map(c => ({
                               value: c.id, label: `${c.codigo} - ${c.nombre}`,
                             }))} />
                   )},
                   { title: 'Descripcion', render: (_, l, i) => (
                     <Input value={l.descripcion}
                             onChange={(e) => actualizarLinea(i, 'descripcion', e.target.value)} />
                   )},
                   { title: 'Debe', width: 130, render: (_, l, i) => (
                     <InputNumber min={0} step={0.01} prefix="$" style={{ width: '100%' }}
                                   value={l.debe}
                                   onChange={(v) => {
                                     actualizarLinea(i, 'debe', v);
                                     if (v && l.haber) actualizarLinea(i, 'haber', null);
                                   }} />
                   )},
                   { title: 'Haber', width: 130, render: (_, l, i) => (
                     <InputNumber min={0} step={0.01} prefix="$" style={{ width: '100%' }}
                                   value={l.haber}
                                   onChange={(v) => {
                                     actualizarLinea(i, 'haber', v);
                                     if (v && l.debe) actualizarLinea(i, 'debe', null);
                                   }} />
                   )},
                   { title: '', width: 50, render: (_, __, i) => (
                     <Button size="small" icon={<DeleteOutlined />} danger
                              disabled={lineas.length <= 2}
                              onClick={() => quitarLinea(i)} />
                   )},
                 ]} />

          <Row gutter={16} style={{ marginTop: 16, padding: 16, background: '#fafafa', borderRadius: 4 }}>
            <Col span={8}>
              <Statistic title="Total Debe" value={totales.debe} precision={2} prefix="$"
                          valueStyle={{ color: '#1677ff' }} />
            </Col>
            <Col span={8}>
              <Statistic title="Total Haber" value={totales.haber} precision={2} prefix="$"
                          valueStyle={{ color: '#52c41a' }} />
            </Col>
            <Col span={8}>
              <Statistic title="Diferencia"
                          value={Math.abs(totales.debe - totales.haber)} precision={2} prefix="$"
                          valueStyle={{ color: balanceado ? '#52c41a' : '#ff4d4f', fontWeight: 700 }}
                          suffix={balanceado ? '✓' : '✗'} />
            </Col>
          </Row>
        </Form>
      </Modal>

      <Drawer title={asientoSel ? `Asiento ${asientoSel.numero}` : ''}
              open={drawerOpen} onClose={() => setDrawerOpen(false)} width={900}
              extra={asientoSel && asientoSel.estado === 'CONTABILIZADO' && (
                <PermissionGate permiso="ASIENTO_MANUAL">
                  <Button danger icon={<CloseOutlined />} onClick={() => {
                    formAnular.resetFields();
                    setOpenAnular(true);
                  }}>Anular</Button>
                </PermissionGate>
              )}>
        {asientoSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Numero">{asientoSel.numero}</Descriptions.Item>
              <Descriptions.Item label="Estado">{estadoTag(asientoSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Fecha">{dayjs(asientoSel.fecha).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Periodo">{asientoSel.periodoNombre}</Descriptions.Item>
              <Descriptions.Item label="Tipo">{tipoAsientoTag(asientoSel.tipo)}</Descriptions.Item>
              <Descriptions.Item label="Usuario">{asientoSel.usuario}</Descriptions.Item>
              <Descriptions.Item label="Descripcion" span={2}>{asientoSel.descripcion}</Descriptions.Item>
              {asientoSel.documentoNumero && (
                <Descriptions.Item label="Documento" span={2}>
                  <Text code>{asientoSel.documentoTipo} {asientoSel.documentoNumero}</Text>
                </Descriptions.Item>
              )}
              {asientoSel.fechaAnulacion && (
                <>
                  <Descriptions.Item label="Anulado el" span={2}>
                    {dayjs(asientoSel.fechaAnulacion).format('DD/MM/YYYY HH:mm')}
                  </Descriptions.Item>
                  <Descriptions.Item label="Motivo anulacion" span={2}>
                    {asientoSel.motivoAnulacion}
                  </Descriptions.Item>
                </>
              )}
              {asientoSel.asientoReversaId && (
                <Descriptions.Item label="Reversa" span={2}>
                  <Tag color="red">Asiento #{asientoSel.asientoReversaId}</Tag>
                </Descriptions.Item>
              )}
              {asientoSel.asientoOriginalId && (
                <Descriptions.Item label="Reversa de" span={2}>
                  <Tag>Asiento #{asientoSel.asientoOriginalId}</Tag>
                </Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Movimientos</Title>
            <Table dataSource={asientoSel.lineas} rowKey="id" pagination={false} size="small"
                   columns={[
                     { title: 'Cuenta', key: 'c', render: (_, l) => (
                       <Space>
                         <Text code style={{ fontSize: 11 }}>{l.cuentaCodigo}</Text>
                         <Text>{l.cuentaNombre}</Text>
                       </Space>
                     )},
                     { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
                     { title: 'Debe', dataIndex: 'debe', width: 130, align: 'right',
                       render: (v: number) => v > 0
                         ? <Text strong style={{ color: '#1677ff' }}>${Number(v).toFixed(2)}</Text>
                         : '' },
                     { title: 'Haber', dataIndex: 'haber', width: 130, align: 'right',
                       render: (v: number) => v > 0
                         ? <Text strong style={{ color: '#52c41a' }}>${Number(v).toFixed(2)}</Text>
                         : '' },
                   ]}
                   summary={() => (
                     <Table.Summary.Row>
                       <Table.Summary.Cell index={0} colSpan={2}>
                         <Text strong>TOTALES</Text>
                       </Table.Summary.Cell>
                       <Table.Summary.Cell index={2} align="right">
                         <Text strong>${Number(asientoSel.totalDebe).toFixed(2)}</Text>
                       </Table.Summary.Cell>
                       <Table.Summary.Cell index={3} align="right">
                         <Text strong>${Number(asientoSel.totalHaber).toFixed(2)}</Text>
                       </Table.Summary.Cell>
                     </Table.Summary.Row>
                   )} />
          </>
        )}
      </Drawer>

      <Modal title="Anular asiento" open={openAnular} onOk={anular}
             onCancel={() => setOpenAnular(false)} destroyOnClose
             okText="Anular" okButtonProps={{ danger: true }}>
        <Alert type="warning" showIcon style={{ marginBottom: 16 }}
               message="La anulacion no elimina el asiento, sino que crea un asiento de REVERSA con debe/haber invertidos. Ambos quedan enlazados para auditoria." />
        <Form form={formAnular} layout="vertical">
          <Form.Item name="motivo" label="Motivo de anulacion"
                      rules={[{ required: true, min: 5, max: 500 }]}>
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
