import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography,
  Drawer, Descriptions, Tooltip, Popconfirm, Alert, Progress, Statistic, Row, Col,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, CheckOutlined, CloseOutlined, ReloadOutlined,
  EditOutlined, AuditOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { tomaFisicaApi } from '../../api/inventario';
import { bodegasApi } from '../../api/configuracion';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { TomaFisica, TomaFisicaLinea, Bodega } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const estadoTag = (e: string) => {
  const map: Record<string, { color: string; label: string }> = {
    EN_PROCESO: { color: 'blue', label: 'En proceso' },
    CERRADA:    { color: 'green', label: 'Cerrada' },
    ANULADA:    { color: 'red', label: 'Anulada' },
  };
  const m = map[e] || { color: 'default', label: e };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const TomaFisicaPage = () => {
  const [data, setData] = useState<TomaFisica[]>([]);
  const [loading, setLoading] = useState(false);
  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>('EN_PROCESO');

  // Modal abrir
  const [openAbrir, setOpenAbrir] = useState(false);
  const [formAbrir] = Form.useForm();

  // Drawer registrar conteos
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [tomaSel, setTomaSel] = useState<TomaFisica | null>(null);
  const [lineas, setLineas] = useState<TomaFisicaLinea[]>([]);
  const [loadingDet, setLoadingDet] = useState(false);

  // Modal registrar conteo
  const [openConteo, setOpenConteo] = useState(false);
  const [formConteo] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await tomaFisicaApi.listar(filtroEstado)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [filtroEstado]);
  useEffect(() => { bodegasApi.listar().then(setBodegas); }, []);

  const abrirToma = async () => {
    const v = await formAbrir.validateFields();
    try {
      await tomaFisicaApi.abrir(v);
      message.success('Toma fisica abierta. Se ha hecho snapshot del stock.');
      setOpenAbrir(false); formAbrir.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const verToma = async (t: TomaFisica) => {
    setTomaSel(t); setDrawerOpen(true); setLoadingDet(true);
    try { setLineas(await tomaFisicaApi.lineas(t.id)); }
    catch (e: any) { message.error('Error al cargar detalle'); }
    finally { setLoadingDet(false); }
  };

  const recargarLineas = async () => {
    if (!tomaSel) return;
    setLoadingDet(true);
    try {
      setLineas(await tomaFisicaApi.lineas(tomaSel.id));
      // refrescar tambien el header
      const t = await tomaFisicaApi.obtener(tomaSel.id);
      setTomaSel(t);
    } finally { setLoadingDet(false); }
  };

  const registrarConteo = async () => {
    if (!tomaSel) return;
    const v = await formConteo.validateFields();
    try {
      await tomaFisicaApi.conteo(tomaSel.id, v);
      message.success('Conteo registrado');
      setOpenConteo(false); formConteo.resetFields();
      recargarLineas();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const cerrarToma = async () => {
    if (!tomaSel) return;
    try {
      const t = await tomaFisicaApi.cerrar(tomaSel.id);
      message.success('Toma cerrada. Se generaron los ajustes automaticos por las diferencias.');
      setTomaSel(t); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const anularToma = async (id: number) => {
    try {
      await tomaFisicaApi.anular(id);
      message.success('Toma anulada');
      setDrawerOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const abrirConteoLinea = (l: TomaFisicaLinea) => {
    formConteo.setFieldsValue({
      productoId: l.productoId,
      stockFisico: l.stockFisico ?? l.stockSistema,
      observacion: l.observacion,
    });
    setOpenConteo(true);
  };

  const abrirConteoNuevo = () => {
    formConteo.resetFields();
    setOpenConteo(true);
  };

  const columns: ColumnsType<TomaFisica> = [
    { title: 'Numero', dataIndex: 'numero', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Bodega', dataIndex: 'bodegaNombre', width: 160 },
    { title: 'Inicio', dataIndex: 'fechaInicio', width: 160,
      render: (v) => dayjs(v).format('DD/MM/YYYY HH:mm') },
    { title: 'Cierre', dataIndex: 'fechaCierre', width: 160,
      render: (v) => v ? dayjs(v).format('DD/MM/YYYY HH:mm') : '-' },
    { title: 'Estado', dataIndex: 'estado', width: 110, render: estadoTag },
    { title: 'Progreso', key: 'p', width: 180,
      render: (_, t) => {
        const pct = t.totalLineas > 0 ? Math.round((t.lineasContadas / t.totalLineas) * 100) : 0;
        return <Progress percent={pct} size="small" />;
      }},
    { title: 'Diferencias', dataIndex: 'lineasConDiferencia', width: 110,
      render: (v: number) => v > 0 ? <Tag color="orange">{v}</Tag> : <Tag>0</Tag> },
    { title: 'Usuario', dataIndex: 'usuario', width: 100 },
    { title: '', key: 'a', width: 50,
      render: (_, t) => (
        <Tooltip title={t.estado === 'EN_PROCESO' ? 'Continuar conteo' : 'Ver detalle'}>
          <Button size="small" icon={t.estado === 'EN_PROCESO' ? <EditOutlined /> : <EyeOutlined />}
                   onClick={() => verToma(t)} />
        </Tooltip>
      )},
  ];

  const renderDiferencia = (d?: number) => {
    if (d == null) return <Tag>Sin contar</Tag>;
    if (d === 0) return <Tag color="green">OK</Tag>;
    return <Tag color={d > 0 ? 'blue' : 'red'}>{d > 0 ? '+' : ''}{Number(d).toFixed(2)}</Tag>;
  };

  const lineasColumns: ColumnsType<TomaFisicaLinea> = [
    { title: 'Codigo', dataIndex: 'productoCodigo', width: 100, render: (v) => <Text code>{v}</Text> },
    { title: 'Producto', dataIndex: 'productoNombre' },
    { title: 'Sistema', dataIndex: 'stockSistema', width: 90, align: 'right',
      render: (v: number) => Number(v).toFixed(2) },
    { title: 'Fisico', dataIndex: 'stockFisico', width: 90, align: 'right',
      render: (v?: number) => v == null ? '-' : <Text strong>{Number(v).toFixed(2)}</Text> },
    { title: 'Diferencia', dataIndex: 'diferencia', width: 110, align: 'center',
      render: (v?: number) => renderDiferencia(v) },
    { title: '', key: 'a', width: 50,
      render: (_, l) => tomaSel?.estado === 'EN_PROCESO' ? (
        <PermissionGate permiso="TOMA_FISICA_GESTIONAR">
          <Tooltip title="Editar conteo">
            <Button size="small" icon={<EditOutlined />} onClick={() => abrirConteoLinea(l)} />
          </Tooltip>
        </PermissionGate>
      ) : null,
    },
  ];

  return (
    <div>
      <Title level={2}><AuditOutlined /> Toma fisica</Title>

      <Card extra={
        <Space>
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 160 }}
                  options={[
                    { value: 'EN_PROCESO', label: 'En proceso' },
                    { value: 'CERRADA',    label: 'Cerradas' },
                    { value: 'ANULADA',    label: 'Anuladas' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="TOMA_FISICA_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpenAbrir(true)}>Nueva toma</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 15 }} />
      </Card>

      {/* Modal abrir toma */}
      <Modal title="Abrir toma fisica" open={openAbrir} onOk={abrirToma}
             onCancel={() => setOpenAbrir(false)} destroyOnClose>
        <Alert type="info" showIcon style={{ marginBottom: 16 }}
               message="Al abrir la toma, el sistema hace un snapshot del stock actual. Luego registras el conteo fisico y al cerrar se generan los ajustes automaticos." />
        <Form form={formAbrir} layout="vertical">
          <Form.Item name="bodegaId" label="Bodega" rules={[{ required: true }]}>
            <Select options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion (opcional)">
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Drawer detalle / conteo */}
      <Drawer title={tomaSel ? `Toma ${tomaSel.numero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={900}
              extra={tomaSel?.estado === 'EN_PROCESO' && (
                <PermissionGate permiso="TOMA_FISICA_GESTIONAR">
                  <Space>
                    <Button icon={<PlusOutlined />} onClick={abrirConteoNuevo}>Registrar conteo</Button>
                    <Popconfirm title="Cerrar y aplicar ajustes?"
                                description="Esto generara movimientos de inventario por las diferencias. No se puede revertir."
                                onConfirm={cerrarToma} okText="Cerrar" cancelText="No"
                                okButtonProps={{ danger: true }}>
                      <Button type="primary" icon={<CheckOutlined />}>Cerrar toma</Button>
                    </Popconfirm>
                    <Popconfirm title="Anular toma?" onConfirm={() => tomaSel && anularToma(tomaSel.id)}
                                okText="Anular" cancelText="No" okButtonProps={{ danger: true }}>
                      <Button danger icon={<CloseOutlined />}>Anular</Button>
                    </Popconfirm>
                  </Space>
                </PermissionGate>
              )}>
        {tomaSel && (
          <>
            <Row gutter={16} style={{ marginBottom: 16 }}>
              <Col span={8}>
                <Statistic title="Total productos" value={tomaSel.totalLineas} />
              </Col>
              <Col span={8}>
                <Statistic title="Contados" value={tomaSel.lineasContadas}
                            valueStyle={{ color: '#52c41a' }}
                            suffix={`/ ${tomaSel.totalLineas}`} />
              </Col>
              <Col span={8}>
                <Statistic title="Con diferencia" value={tomaSel.lineasConDiferencia}
                            valueStyle={{ color: tomaSel.lineasConDiferencia > 0 ? '#faad14' : undefined }} />
              </Col>
            </Row>

            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Bodega">{tomaSel.bodegaNombre}</Descriptions.Item>
              <Descriptions.Item label="Estado">{estadoTag(tomaSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Inicio">{dayjs(tomaSel.fechaInicio).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              {tomaSel.fechaCierre && (
                <Descriptions.Item label="Cierre">{dayjs(tomaSel.fechaCierre).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              )}
              {tomaSel.observacion && (
                <Descriptions.Item label="Observacion" span={2}>{tomaSel.observacion}</Descriptions.Item>
              )}
            </Descriptions>

            <Table rowKey="id" columns={lineasColumns} dataSource={lineas} loading={loadingDet}
                   size="small" pagination={{ pageSize: 20 }} />
          </>
        )}
      </Drawer>

      {/* Modal registrar conteo */}
      <Modal title="Registrar conteo fisico" open={openConteo} onOk={registrarConteo}
             onCancel={() => setOpenConteo(false)} destroyOnClose>
        <Form form={formConteo} layout="vertical">
          <Form.Item name="productoId" label="Producto" rules={[{ required: true }]}>
            <SelectorProducto placeholder="Buscar producto..." />
          </Form.Item>
          <Form.Item name="stockFisico" label="Stock contado fisicamente"
                     rules={[{ required: true, type: 'number', min: 0 }]}>
            <InputNumber min={0} step={1} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion (opcional)">
            <Input.TextArea rows={2} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
