import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message,
  Tag, Space, Typography, Drawer, Descriptions, Tooltip, Row, Col, Statistic, Alert, Divider,
  Popconfirm,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, ReloadOutlined, ThunderboltOutlined, CheckCircleOutlined,
  CloseCircleOutlined, LinkOutlined, LockOutlined, UploadOutlined, FileTextOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cuentasBancariasApi, conciliacionesApi, movimientosBancariosApi } from '../../api/bancos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type {
  CuentaBancaria, ConciliacionBancaria, LineaExtracto, MovimientoBancario, Page,
} from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const estadoTag = (e: string) => {
  const map: Record<string, { c: string; l: string }> = {
    BORRADOR:    { c: 'default', l: 'Borrador' },
    EN_PROGRESO: { c: 'blue',    l: 'En progreso' },
    CERRADA:     { c: 'green',   l: 'Cerrada' },
    ANULADA:     { c: 'red',     l: 'Anulada' },
  };
  const m = map[e] || { c: 'default', l: e };
  return <Tag color={m.c}>{m.l}</Tag>;
};

const lineaEstadoTag = (e: string) => {
  const map: Record<string, { c: string; l: string }> = {
    PENDIENTE:     { c: 'default',  l: 'Pendiente' },
    MATCHEADO:     { c: 'green',    l: 'Matcheado' },
    NO_ENCONTRADO: { c: 'orange',   l: 'No encontrado' },
    IGNORADO:      { c: 'default',  l: 'Ignorado' },
  };
  const m = map[e] || { c: 'default', l: e };
  return <Tag color={m.c}>{m.l}</Tag>;
};

export const ConciliacionBancariaPage = () => {
  const [cuentas, setCuentas] = useState<CuentaBancaria[]>([]);
  const [data, setData] = useState<Page<ConciliacionBancaria>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20,
  });
  const [page, setPage] = useState(0);
  const [filtroCuenta, setFiltroCuenta] = useState<number | undefined>();
  const [loading, setLoading] = useState(false);

  const [openCrear, setOpenCrear] = useState(false);
  const [formCrear] = Form.useForm();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [concSel, setConcSel] = useState<ConciliacionBancaria | null>(null);
  const [lineas, setLineas] = useState<LineaExtracto[]>([]);
  const [movimientos, setMovimientos] = useState<MovimientoBancario[]>([]);

  const [openLineas, setOpenLineas] = useState(false);
  const [formLineas] = Form.useForm();
  const [lineasInput, setLineasInput] = useState<any[]>([{}]);

  const [openMatch, setOpenMatch] = useState(false);
  const [lineaSelMatch, setLineaSelMatch] = useState<LineaExtracto | null>(null);
  const [movimientoMatchId, setMovimientoMatchId] = useState<number | undefined>();

  useEffect(() => {
    cuentasBancariasApi.listar().then(setCuentas);
  }, []);

  const cargar = async () => {
    setLoading(true);
    try { setData(await conciliacionesApi.buscar(filtroCuenta, undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [filtroCuenta, page]);

  const verDetalle = async (c: ConciliacionBancaria) => {
    setConcSel(c); setDrawerOpen(true);
    setLineas(await conciliacionesApi.lineas(c.id));
    // Cargar movimientos no conciliados de la cuenta para hacer matches manuales
    const movs = await movimientosBancariosApi.buscar(
      c.cuentaBancariaId, undefined,
      dayjs(c.fechaInicio).subtract(7, 'day').format('YYYY-MM-DD'),
      dayjs(c.fechaFin).add(7, 'day').format('YYYY-MM-DD'),
      true, 0, 200);
    setMovimientos(movs.content);
  };

  const refrescarDetalle = async () => {
    if (!concSel) return;
    const c = await conciliacionesApi.obtener(concSel.id);
    setConcSel(c);
    setLineas(await conciliacionesApi.lineas(c.id));
    const movs = await movimientosBancariosApi.buscar(
      c.cuentaBancariaId, undefined,
      dayjs(c.fechaInicio).subtract(7, 'day').format('YYYY-MM-DD'),
      dayjs(c.fechaFin).add(7, 'day').format('YYYY-MM-DD'),
      true, 0, 200);
    setMovimientos(movs.content);
    cargar();
  };

  const crear = async () => {
    const v = await formCrear.validateFields();
    try {
      const c = await conciliacionesApi.crear({
        cuentaBancariaId: v.cuentaBancariaId,
        fechaInicio: v.rango[0].format('YYYY-MM-DD'),
        fechaFin: v.rango[1].format('YYYY-MM-DD'),
        saldoInicialExtracto: v.saldoInicialExtracto,
        saldoFinalExtracto: v.saldoFinalExtracto,
        observacion: v.observacion,
      });
      message.success('Conciliacion creada');
      setOpenCrear(false); formCrear.resetFields();
      cargar();
      verDetalle(c);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const agregarLineaInput = () => setLineasInput([...lineasInput, {}]);
  const quitarLineaInput = (i: number) => setLineasInput(lineasInput.filter((_, idx) => idx !== i));
  const actualizarLineaInput = (i: number, campo: string, valor: any) => {
    const ns = [...lineasInput];
    ns[i] = { ...ns[i], [campo]: valor };
    setLineasInput(ns);
  };

  const guardarLineas = async () => {
    if (!concSel) return;
    const validas = lineasInput.filter(l => l.fecha && l.descripcion && l.monto && l.tipo);
    if (validas.length === 0) { message.error('Agrega al menos una linea valida'); return; }
    try {
      await conciliacionesApi.agregarLineas(concSel.id, validas.map(l => ({
        fecha: l.fecha.format('YYYY-MM-DD'),
        descripcion: l.descripcion,
        referencia: l.referencia,
        monto: l.monto,
        tipo: l.tipo,
      })));
      message.success(`${validas.length} lineas agregadas`);
      setOpenLineas(false); setLineasInput([{}]);
      refrescarDetalle();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const autoMatch = async () => {
    if (!concSel) return;
    try {
      await conciliacionesApi.autoMatch(concSel.id);
      message.success('Auto-match ejecutado');
      refrescarDetalle();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const matchearManual = async () => {
    if (!concSel || !lineaSelMatch || !movimientoMatchId) return;
    try {
      await conciliacionesApi.matchearManual(concSel.id, lineaSelMatch.id, movimientoMatchId);
      message.success('Linea matcheada');
      setOpenMatch(false); setLineaSelMatch(null); setMovimientoMatchId(undefined);
      refrescarDetalle();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const marcarNoEncontrado = async (lineaId: number, ignorar = false) => {
    if (!concSel) return;
    try {
      await conciliacionesApi.noEncontrado(concSel.id, lineaId, ignorar);
      message.success(ignorar ? 'Linea ignorada' : 'Marcada como no encontrada');
      refrescarDetalle();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const cerrar = async () => {
    if (!concSel) return;
    try {
      await conciliacionesApi.cerrar(concSel.id);
      message.success('Conciliacion cerrada');
      refrescarDetalle();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<ConciliacionBancaria> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 110, render: (v) => <Text code>{v}</Text> },
    { title: 'Cuenta', dataIndex: 'cuentaAlias', ellipsis: true },
    { title: 'Periodo', key: 'p', width: 200,
      render: (_, c) => `${dayjs(c.fechaInicio).format('DD/MM/YYYY')} - ${dayjs(c.fechaFin).format('DD/MM/YYYY')}` },
    { title: 'Saldo extracto', dataIndex: 'saldoFinalExtracto', width: 130, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Saldo ERP', dataIndex: 'saldoFinalErp', width: 130, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Diferencia', dataIndex: 'diferencia', width: 110, align: 'right',
      render: (v: number) => (
        <Text strong style={{ color: Math.abs(v) < 0.01 ? '#52c41a' : '#ff4d4f' }}>
          ${Number(v).toFixed(2)}
        </Text>
      )},
    { title: 'Lineas', key: 'l', width: 110, align: 'center',
      render: (_, c) => `${c.lineasMatcheadas}/${c.lineasExtracto}` },
    { title: 'Estado', dataIndex: 'estado', width: 120, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, c) => (
        <Tooltip title="Ver">
          <Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(c)} />
        </Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><LinkOutlined /> Conciliacion bancaria</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Como funciona la conciliacion"
             description="Crea una conciliacion seleccionando un periodo y los saldos del extracto bancario. Luego agrega las lineas del estado de cuenta del banco. El sistema intentara auto-matchear cada linea contra los movimientos del ERP. Para las que no matcheen automaticamente, puedes hacer match manual o marcarlas como no encontradas. Al cerrar, el saldo conciliado de la cuenta se actualiza." />

      <Card extra={
        <Space>
          <Select placeholder="Filtrar cuenta" value={filtroCuenta} onChange={setFiltroCuenta}
                  allowClear style={{ width: 280 }}
                  options={cuentas.map(c => ({ value: c.id, label: c.alias }))} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="BANCO_CONCILIAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              formCrear.resetFields();
              setOpenCrear(true);
            }}>Nueva conciliacion</Button>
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
      <Modal title="Nueva conciliacion bancaria" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose width={580}>
        <Form form={formCrear} layout="vertical">
          <Form.Item name="cuentaBancariaId" label="Cuenta bancaria" rules={[{ required: true }]}>
            <Select options={cuentas.filter(c => c.activo).map(c => ({
              value: c.id, label: `${c.alias} - ${c.bancoNombre}`,
            }))} />
          </Form.Item>
          <Form.Item name="rango" label="Periodo del extracto" rules={[{ required: true }]}>
            <DatePicker.RangePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="saldoInicialExtracto" label="Saldo inicial (extracto)"
                          rules={[{ required: true, type: 'number' }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" step={0.01} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="saldoFinalExtracto" label="Saldo final (extracto)"
                          rules={[{ required: true, type: 'number' }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" step={0.01} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={1000} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Drawer detalle */}
      <Drawer title={concSel ? `Conciliacion ${concSel.codigo}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={1100}
              extra={concSel && concSel.estado !== 'CERRADA' && concSel.estado !== 'ANULADA' && (
                <Space>
                  <PermissionGate permiso="BANCO_CONCILIAR">
                    <Button icon={<UploadOutlined />} onClick={() => {
                      setLineasInput([{}]);
                      setOpenLineas(true);
                    }}>Agregar lineas</Button>
                    <Button icon={<ThunderboltOutlined />} onClick={autoMatch}>Auto-match</Button>
                    <Popconfirm title="Cerrar conciliacion?"
                                 description="No se podran hacer mas cambios despues"
                                 onConfirm={cerrar} okText="Cerrar" cancelText="No">
                      <Button type="primary" icon={<LockOutlined />}>Cerrar</Button>
                    </Popconfirm>
                  </PermissionGate>
                </Space>
              )}>
        {concSel && (
          <>
            <Row gutter={16} style={{ marginBottom: 16 }}>
              <Col span={6}>
                <Card size="small">
                  <Text type="secondary" style={{ fontSize: 11 }}>Saldo extracto</Text>
                  <div style={{ fontSize: 18, fontWeight: 700 }}>
                    ${Number(concSel.saldoFinalExtracto).toFixed(2)}
                  </div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small">
                  <Text type="secondary" style={{ fontSize: 11 }}>Saldo ERP</Text>
                  <div style={{ fontSize: 18, fontWeight: 700 }}>
                    ${Number(concSel.saldoFinalErp).toFixed(2)}
                  </div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small" style={{
                  background: Math.abs(concSel.diferencia) < 0.01 ? '#f6ffed' : '#fff2f0',
                }}>
                  <Text type="secondary" style={{ fontSize: 11 }}>Diferencia</Text>
                  <div style={{ fontSize: 18, fontWeight: 700,
                                 color: Math.abs(concSel.diferencia) < 0.01 ? '#52c41a' : '#ff4d4f' }}>
                    ${Number(concSel.diferencia).toFixed(2)}
                  </div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small">
                  <Text type="secondary" style={{ fontSize: 11 }}>Matcheadas</Text>
                  <div style={{ fontSize: 18, fontWeight: 700, color: '#1677ff' }}>
                    {concSel.lineasMatcheadas} / {concSel.lineasExtracto}
                  </div>
                </Card>
              </Col>
            </Row>

            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Estado">{estadoTag(concSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Cuenta">{concSel.cuentaAlias}</Descriptions.Item>
              <Descriptions.Item label="Periodo" span={2}>
                {dayjs(concSel.fechaInicio).format('DD/MM/YYYY')} al {dayjs(concSel.fechaFin).format('DD/MM/YYYY')}
              </Descriptions.Item>
              {concSel.fechaCierre && (
                <Descriptions.Item label="Cerrada el" span={2}>
                  {dayjs(concSel.fechaCierre).format('DD/MM/YYYY HH:mm')} por {concSel.usuario}
                </Descriptions.Item>
              )}
            </Descriptions>

            <Title level={5}>Lineas del extracto bancario</Title>
            <Table dataSource={lineas} rowKey="id" pagination={false} size="small"
                   locale={{ emptyText: 'Sin lineas. Agrega lineas del estado de cuenta.' }}
                   columns={[
                     { title: 'Fecha', dataIndex: 'fecha', width: 110,
                       render: (v) => dayjs(v).format('DD/MM/YYYY') },
                     { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true,
                       render: (v, l) => (
                         <div>
                           <div>{v}</div>
                           {l.referencia && <Text type="secondary" style={{ fontSize: 11 }}>Ref: {l.referencia}</Text>}
                         </div>
                       )},
                     { title: 'Tipo', dataIndex: 'tipo', width: 90,
                       render: (v) => <Tag color={v === 'CREDITO' ? 'green' : 'red'}>{v}</Tag> },
                     { title: 'Monto', dataIndex: 'monto', width: 110, align: 'right',
                       render: (v: number, l) => (
                         <Text strong style={{ color: l.tipo === 'CREDITO' ? '#52c41a' : '#ff4d4f' }}>
                           {l.tipo === 'CREDITO' ? '+' : '-'}${Number(v).toFixed(2)}
                         </Text>
                       )},
                     { title: 'Estado', dataIndex: 'estado', width: 130, render: lineaEstadoTag },
                     { title: 'Match', key: 'm', width: 110,
                       render: (_, l) => l.movimientoMatchedId ?
                         <Text code style={{ fontSize: 10 }}>Mov #{l.movimientoMatchedId}</Text> : '-' },
                     { title: '', key: 'a', width: 180,
                       render: (_, l) => l.estado === 'PENDIENTE' && concSel.estado !== 'CERRADA' && (
                         <PermissionGate permiso="BANCO_CONCILIAR">
                           <Space size="small">
                             <Button size="small" type="primary" icon={<LinkOutlined />}
                                      onClick={() => { setLineaSelMatch(l); setOpenMatch(true); }}>
                               Match
                             </Button>
                             <Tooltip title="No encontrado en ERP">
                               <Button size="small" danger
                                        onClick={() => marcarNoEncontrado(l.id, false)}>?</Button>
                             </Tooltip>
                             <Tooltip title="Ignorar">
                               <Button size="small" onClick={() => marcarNoEncontrado(l.id, true)}>×</Button>
                             </Tooltip>
                           </Space>
                         </PermissionGate>
                       )},
                   ]} />
          </>
        )}
      </Drawer>

      {/* Modal agregar lineas */}
      <Modal title="Agregar lineas del estado de cuenta" open={openLineas} onOk={guardarLineas}
             onCancel={() => setOpenLineas(false)} destroyOnClose width={900}
             okText="Agregar todas">
        <Alert type="info" showIcon style={{ marginBottom: 12 }}
               message="Captura cada linea del extracto bancario"
               description="Tipo CREDITO = entrada (deposito, abono). Tipo DEBITO = salida (retiro, cargo)." />

        <Table dataSource={lineasInput} pagination={false} size="small" rowKey={(_, i) => String(i)}
               columns={[
                 { title: 'Fecha', width: 130, render: (_, l, i) => (
                   <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" value={l.fecha}
                                onChange={(v) => actualizarLineaInput(i, 'fecha', v)} />
                 )},
                 { title: 'Descripcion', render: (_, l, i) => (
                   <Input value={l.descripcion} onChange={(e) => actualizarLineaInput(i, 'descripcion', e.target.value)} />
                 )},
                 { title: 'Ref', width: 110, render: (_, l, i) => (
                   <Input value={l.referencia} onChange={(e) => actualizarLineaInput(i, 'referencia', e.target.value)} />
                 )},
                 { title: 'Tipo', width: 110, render: (_, l, i) => (
                   <Select value={l.tipo} style={{ width: '100%' }}
                           onChange={(v) => actualizarLineaInput(i, 'tipo', v)}
                           options={[
                             { value: 'CREDITO', label: 'Credito (+)' },
                             { value: 'DEBITO',  label: 'Debito (-)' },
                           ]} />
                 )},
                 { title: 'Monto', width: 130, render: (_, l, i) => (
                   <InputNumber min={0.01} step={0.01} prefix="$" style={{ width: '100%' }}
                                 value={l.monto} onChange={(v) => actualizarLineaInput(i, 'monto', v)} />
                 )},
                 { title: '', width: 50, render: (_, __, i) => (
                   <Button size="small" danger onClick={() => quitarLineaInput(i)}
                            disabled={lineasInput.length === 1}>×</Button>
                 )},
               ]} />
        <Button type="dashed" block icon={<PlusOutlined />} onClick={agregarLineaInput}
                style={{ marginTop: 12 }}>
          Agregar otra linea
        </Button>
      </Modal>

      {/* Modal match manual */}
      <Modal title="Matchear linea con movimiento del ERP" open={openMatch} onOk={matchearManual}
             onCancel={() => setOpenMatch(false)} destroyOnClose width={750}>
        {lineaSelMatch && (
          <>
            <Card size="small" style={{ marginBottom: 16, background: '#f0f7ff' }}>
              <Text strong>Linea del extracto:</Text>
              <Row style={{ marginTop: 8 }}>
                <Col span={6}>{dayjs(lineaSelMatch.fecha).format('DD/MM/YYYY')}</Col>
                <Col span={4}><Tag color={lineaSelMatch.tipo === 'CREDITO' ? 'green' : 'red'}>
                  {lineaSelMatch.tipo}
                </Tag></Col>
                <Col span={6}><Text strong>${Number(lineaSelMatch.monto).toFixed(2)}</Text></Col>
                <Col span={8}>{lineaSelMatch.descripcion}</Col>
              </Row>
            </Card>

            <Form layout="vertical">
              <Form.Item label="Movimiento del ERP que corresponde">
                <Select showSearch optionFilterProp="label" style={{ width: '100%' }}
                        value={movimientoMatchId} onChange={setMovimientoMatchId}
                        placeholder="Buscar por descripcion, codigo o monto"
                        options={movimientos
                          .filter(m =>
                            (lineaSelMatch.tipo === 'CREDITO' &&
                             ['DEPOSITO', 'TRANSF_RECIBIDA', 'COBRO_CLIENTE', 'INTERES', 'AJUSTE_POS', 'CHEQUE_DEPOSITADO']
                               .includes(m.tipo)) ||
                            (lineaSelMatch.tipo === 'DEBITO' &&
                             ['RETIRO', 'TRANSF_ENVIADA', 'PAGO_PROVEEDOR', 'COMISION', 'CHEQUE_EMITIDO', 'AJUSTE_NEG']
                               .includes(m.tipo))
                          )
                          .map(m => ({
                            value: m.id,
                            label: `${dayjs(m.fecha).format('DD/MM')} - ${m.codigo} - $${Number(m.monto).toFixed(2)} - ${m.descripcion}`,
                          }))} />
              </Form.Item>
            </Form>
          </>
        )}
      </Modal>
    </div>
  );
};
