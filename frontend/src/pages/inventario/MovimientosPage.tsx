import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography, Drawer,
  Descriptions, Row, Col, Tooltip, Tabs,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, SwapOutlined, EditOutlined, DeleteOutlined, ReloadOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { movimientosApi } from '../../api/inventario';
import { bodegasApi } from '../../api/configuracion';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { MovimientoDetalle, Bodega, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

interface LineaForm {
  productoId?: number;
  productoCodigo?: string;
  productoNombre?: string;
  cantidad?: number;
  costoUnitario?: number;
}

const tipoTag = (tipo: string) => {
  const map: Record<string, { color: string; label: string }> = {
    AJUSTE: { color: 'orange', label: 'Ajuste' },
    TRANSFERENCIA: { color: 'blue', label: 'Transferencia' },
    INGRESO: { color: 'green', label: 'Ingreso' },
    EGRESO: { color: 'red', label: 'Egreso' },
  };
  const m = map[tipo] || { color: 'default', label: tipo };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const MovimientosPage = () => {
  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [data, setData] = useState<Page<MovimientoDetalle>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [filtroTipo, setFiltroTipo] = useState<string | undefined>();
  const [filtroBodega, setFiltroBodega] = useState<number | undefined>();
  const [page, setPage] = useState(0);

  // Drawer detalle
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [movSel, setMovSel] = useState<MovimientoDetalle | null>(null);

  // Modal ajuste / transferencia (compartido)
  const [openModal, setOpenModal] = useState(false);
  const [tipoModal, setTipoModal] = useState<'AJUSTE' | 'TRANSFERENCIA'>('AJUSTE');
  const [form] = Form.useForm();
  const [lineas, setLineas] = useState<LineaForm[]>([{}]);

  useEffect(() => { bodegasApi.listar().then(setBodegas); }, []);

  const cargar = async () => {
    setLoading(true);
    try { setData(await movimientosApi.buscar(filtroTipo, undefined, filtroBodega, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [page, filtroTipo, filtroBodega]);

  const verDetalle = (m: MovimientoDetalle) => { setMovSel(m); setDrawerOpen(true); };

  const abrirModal = (tipo: 'AJUSTE' | 'TRANSFERENCIA') => {
    setTipoModal(tipo);
    form.resetFields();
    setLineas([{}]);
    setOpenModal(true);
  };

  const agregarLinea = () => setLineas([...lineas, {}]);
  const quitarLinea = (i: number) => setLineas(lineas.filter((_, idx) => idx !== i));
  const actualizarLinea = (i: number, campo: keyof LineaForm, valor: any) => {
    const nuevas = [...lineas];
    nuevas[i] = { ...nuevas[i], [campo]: valor };
    setLineas(nuevas);
  };

  const guardar = async () => {
    const values = await form.validateFields();
    const detallesValidos = lineas.filter(l => l.productoId && l.cantidad && l.cantidad > 0);
    if (detallesValidos.length === 0) {
      message.error('Agrega al menos una linea con producto y cantidad'); return;
    }
    const detalles = detallesValidos.map(l => ({
      productoId: l.productoId, cantidad: l.cantidad,
      costoUnitario: l.costoUnitario || 0,
    }));

    try {
      if (tipoModal === 'AJUSTE') {
        await movimientosApi.ajuste({
          bodegaId: values.bodegaId, tipo: values.tipoAjuste,
          motivo: values.motivo, observacion: values.observacion, detalles,
        });
      } else {
        if (values.bodegaOrigenId === values.bodegaDestinoId) {
          message.error('Las bodegas deben ser diferentes'); return;
        }
        await movimientosApi.transferencia({
          bodegaOrigenId: values.bodegaOrigenId, bodegaDestinoId: values.bodegaDestinoId,
          motivo: values.motivo, observacion: values.observacion, detalles,
        });
      }
      message.success(tipoModal === 'AJUSTE' ? 'Ajuste aplicado' : 'Transferencia aplicada');
      setOpenModal(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const columns: ColumnsType<MovimientoDetalle> = [
    { title: 'Numero', dataIndex: 'numero', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Tipo', dataIndex: 'tipo', width: 130, render: tipoTag },
    { title: 'Fecha', dataIndex: 'fecha', width: 160,
      render: (v: string) => dayjs(v).format('DD/MM/YYYY HH:mm') },
    { title: 'Origen', dataIndex: 'bodegaOrigenNombre', width: 140, render: (v) => v || '-' },
    { title: 'Destino', dataIndex: 'bodegaDestinoNombre', width: 140, render: (v) => v || '-' },
    { title: 'Motivo', dataIndex: 'motivo', width: 150 },
    { title: 'Estado', dataIndex: 'estado', width: 100,
      render: (v: string) => <Tag color={v === 'APLICADO' ? 'green' : v === 'ANULADO' ? 'red' : 'default'}>{v}</Tag> },
    { title: 'Usuario', dataIndex: 'usuario', width: 100 },
    { title: '', key: 'a', width: 50,
      render: (_, m) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(m)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><SwapOutlined /> Movimientos de inventario</Title>

      <Card extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="INVENTARIO_AJUSTAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => abrirModal('AJUSTE')}>Nuevo ajuste</Button>
          </PermissionGate>
          <PermissionGate permiso="INVENTARIO_TRANSFERIR">
            <Button type="primary" icon={<SwapOutlined />} onClick={() => abrirModal('TRANSFERENCIA')}>Nueva transferencia</Button>
          </PermissionGate>
        </Space>
      }>
        <Row gutter={12} style={{ marginBottom: 16 }}>
          <Col span={6}>
            <Select placeholder="Tipo" value={filtroTipo} onChange={setFiltroTipo} allowClear style={{ width: '100%' }}
                    options={[
                      { value: 'AJUSTE', label: 'Ajustes' },
                      { value: 'TRANSFERENCIA', label: 'Transferencias' },
                    ]} />
          </Col>
          <Col span={6}>
            <Select placeholder="Bodega" value={filtroBodega} onChange={setFiltroBodega} allowClear style={{ width: '100%' }}
                    options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
          </Col>
        </Row>

        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      {/* Modal ajuste / transferencia */}
      <Modal title={tipoModal === 'AJUSTE' ? 'Nuevo ajuste de inventario' : 'Nueva transferencia entre bodegas'}
             open={openModal} onOk={guardar} onCancel={() => setOpenModal(false)}
             destroyOnClose width={900} okText="Aplicar"
             okButtonProps={{ danger: tipoModal === 'AJUSTE' }}>
        <Form form={form} layout="vertical" initialValues={{ tipoAjuste: 'AJUSTE_POS' }}>
          {tipoModal === 'AJUSTE' ? (
            <Row gutter={12}>
              <Col span={12}>
                <Form.Item name="bodegaId" label="Bodega" rules={[{ required: true }]}>
                  <Select options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="tipoAjuste" label="Tipo de ajuste" rules={[{ required: true }]}>
                  <Select options={[
                    { value: 'AJUSTE_POS', label: 'Positivo (suma stock)' },
                    { value: 'AJUSTE_NEG', label: 'Negativo (resta stock)' },
                  ]} />
                </Form.Item>
              </Col>
            </Row>
          ) : (
            <Row gutter={12}>
              <Col span={12}>
                <Form.Item name="bodegaOrigenId" label="Bodega origen" rules={[{ required: true }]}>
                  <Select options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="bodegaDestinoId" label="Bodega destino" rules={[{ required: true }]}>
                  <Select options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
                </Form.Item>
              </Col>
            </Row>
          )}

          <Form.Item name="motivo" label="Motivo" rules={[{ required: true, max: 50 }]}>
            <Input placeholder={tipoModal === 'AJUSTE' ? 'p.ej. Producto danado, sobrante...' : 'p.ej. Reposicion sucursal'} />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} />
          </Form.Item>

          <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <Text strong>Productos</Text>
            <Button size="small" type="dashed" icon={<PlusOutlined />} onClick={agregarLinea}>Agregar linea</Button>
          </div>

          <Table dataSource={lineas} pagination={false} size="small" rowKey={(_, i) => String(i)}
                 columns={[
                   { title: 'Producto', width: 350, render: (_, l, i) => (
                     <SelectorProducto value={l.productoId}
                                        onChange={(id) => actualizarLinea(i, 'productoId', id)}
                                        style={{ width: '100%' }} />
                   )},
                   { title: 'Cantidad', width: 130, render: (_, l, i) => (
                     <InputNumber min={0.0001} step={1} style={{ width: '100%' }}
                                   value={l.cantidad}
                                   onChange={(v) => actualizarLinea(i, 'cantidad', v)} />
                   )},
                   ...(tipoModal === 'AJUSTE' ? [{
                     title: 'Costo (opcional)', width: 150, render: (_: any, l: LineaForm, i: number) => (
                       <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$"
                                     value={l.costoUnitario}
                                     onChange={(v) => actualizarLinea(i, 'costoUnitario', v)} />
                     )
                   }] : []),
                   { title: '', width: 50, render: (_, __, i) => (
                     <Button size="small" icon={<DeleteOutlined />} danger
                              disabled={lineas.length === 1}
                              onClick={() => quitarLinea(i)} />
                   )},
                 ]} />
        </Form>
      </Modal>

      {/* Drawer detalle */}
      <Drawer title={movSel ? `Movimiento ${movSel.numero}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={700}>
        {movSel && (
          <>
            <Descriptions column={1} bordered size="small" style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Tipo">{tipoTag(movSel.tipo)}</Descriptions.Item>
              <Descriptions.Item label="Estado">
                <Tag color={movSel.estado === 'APLICADO' ? 'green' : movSel.estado === 'ANULADO' ? 'red' : 'default'}>
                  {movSel.estado}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="Fecha">{dayjs(movSel.fecha).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              {movSel.bodegaOrigenNombre && (
                <Descriptions.Item label="Origen">{movSel.bodegaOrigenNombre}</Descriptions.Item>
              )}
              {movSel.bodegaDestinoNombre && (
                <Descriptions.Item label="Destino">{movSel.bodegaDestinoNombre}</Descriptions.Item>
              )}
              <Descriptions.Item label="Motivo">{movSel.motivo}</Descriptions.Item>
              {movSel.observacion && (
                <Descriptions.Item label="Observacion">{movSel.observacion}</Descriptions.Item>
              )}
              <Descriptions.Item label="Usuario">{movSel.usuario}</Descriptions.Item>
            </Descriptions>

            <Title level={5}>Detalle</Title>
            <Table dataSource={movSel.detalles} rowKey="id" pagination={false} size="small"
                   columns={[
                     { title: 'Codigo', dataIndex: 'productoCodigo', width: 100, render: (v) => <Text code>{v}</Text> },
                     { title: 'Producto', dataIndex: 'productoNombre' },
                     { title: 'Cantidad', dataIndex: 'cantidad', width: 100, align: 'right',
                       render: (v: number) => Number(v).toFixed(2) },
                     { title: 'Costo', dataIndex: 'costoUnitario', width: 110, align: 'right',
                       render: (v: number) => `$${Number(v).toFixed(4)}` },
                   ]} />
          </>
        )}
      </Drawer>
    </div>
  );
};
