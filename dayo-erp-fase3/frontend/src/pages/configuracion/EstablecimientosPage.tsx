import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, Select, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, AppstoreAddOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { establecimientosApi, sucursalesApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Establecimiento, PuntoEmision, Sucursal } from '../../types';

const { Title, Text } = Typography;

export const EstablecimientosPage = () => {
  const [data, setData] = useState<Establecimiento[]>([]);
  const [sucursales, setSucursales] = useState<Sucursal[]>([]);
  const [loading, setLoading] = useState(false);

  const [openEst, setOpenEst] = useState(false);
  const [editingEst, setEditingEst] = useState<Establecimiento | null>(null);
  const [formEst] = Form.useForm();

  const [openPunto, setOpenPunto] = useState(false);
  const [editingPunto, setEditingPunto] = useState<PuntoEmision | null>(null);
  const [estActual, setEstActual] = useState<Establecimiento | null>(null);
  const [formPunto] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [es, ss] = await Promise.all([establecimientosApi.listar(), sucursalesApi.listar()]);
      setData(es); setSucursales(ss);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  // Establecimiento
  const abrirCrearEst = () => { setEditingEst(null); setOpenEst(true); formEst.resetFields(); };
  const abrirEditarEst = (e: Establecimiento) => {
    setEditingEst(e); setOpenEst(true); formEst.setFieldsValue(e);
  };
  const guardarEst = async () => {
    const values = await formEst.validateFields();
    try {
      if (editingEst) await establecimientosApi.editar(editingEst.id, values);
      else await establecimientosApi.crear(values);
      message.success(editingEst ? 'Actualizado' : 'Creado');
      setOpenEst(false); formEst.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };
  const eliminarEst = async (id: number) => {
    try { await establecimientosApi.eliminar(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // Puntos de emision
  const abrirCrearPunto = (est: Establecimiento) => {
    setEstActual(est); setEditingPunto(null); setOpenPunto(true); formPunto.resetFields();
  };
  const abrirEditarPunto = (est: Establecimiento, p: PuntoEmision) => {
    setEstActual(est); setEditingPunto(p); setOpenPunto(true); formPunto.setFieldsValue(p);
  };
  const guardarPunto = async () => {
    const values = await formPunto.validateFields();
    try {
      if (editingPunto) await establecimientosApi.editarPunto(editingPunto.id, values);
      else if (estActual) await establecimientosApi.agregarPunto(estActual.id, values);
      message.success(editingPunto ? 'Actualizado' : 'Creado');
      setOpenPunto(false); formPunto.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };
  const eliminarPunto = async (id: number) => {
    try { await establecimientosApi.eliminarPunto(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const sucursalNombre = (id?: number) => id ? sucursales.find(s => s.id === id)?.nombre || '-' : '-';

  const columnsPuntos = (est: Establecimiento): ColumnsType<PuntoEmision> => [
    { title: 'Codigo', dataIndex: 'codigo', width: 100 },
    { title: 'Descripcion', dataIndex: 'descripcion' },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, p) => p.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, p) => (
        <PermissionGate permiso="ESTABLECIMIENTO_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditarPunto(est, p)} /></Tooltip>
            <Popconfirm title="Eliminar punto?" onConfirm={() => eliminarPunto(p.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  const columns: ColumnsType<Establecimiento> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100,
      render: (v: string) => <Text code>{v}</Text> },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Sucursal', key: 's', render: (_, e) => sucursalNombre(e.sucursalId) },
    { title: 'Direccion', dataIndex: 'direccion', ellipsis: true },
    { title: 'Puntos', key: 'p', width: 90,
      render: (_, e) => <Tag>{e.puntosEmision?.length || 0}</Tag> },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, e) => e.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 160,
      render: (_, e) => (
        <PermissionGate permiso="ESTABLECIMIENTO_GESTIONAR">
          <Space>
            <Tooltip title="Agregar punto de emision">
              <Button size="small" icon={<AppstoreAddOutlined />} onClick={() => abrirCrearPunto(e)} />
            </Tooltip>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditarEst(e)} /></Tooltip>
            <Popconfirm title="Eliminar establecimiento?" onConfirm={() => eliminarEst(e.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Establecimientos SRI</Title>
      <Text type="secondary">Establecimientos y puntos de emision registrados ante el SRI.</Text>
      <Card style={{ marginTop: 16 }} extra={
        <PermissionGate permiso="ESTABLECIMIENTO_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrearEst}>Nuevo establecimiento</Button>
        </PermissionGate>
      }>
        <Table
          rowKey="id" columns={columns} dataSource={data} loading={loading}
          pagination={{ pageSize: 10 }}
          expandable={{
            expandedRowRender: (e) => (
              <Table
                size="small" rowKey="id" pagination={false}
                columns={columnsPuntos(e)}
                dataSource={e.puntosEmision || []}
                locale={{ emptyText: 'Sin puntos de emision' }}
              />
            ),
          }}
        />
      </Card>

      {/* Modal establecimiento */}
      <Modal title={editingEst ? `Editar ${editingEst.codigo}` : 'Nuevo establecimiento'}
             open={openEst} onOk={guardarEst} onCancel={() => setOpenEst(false)} destroyOnClose>
        <Form form={formEst} layout="vertical">
          {!editingEst && (
            <Form.Item name="codigo" label="Codigo (3 digitos)"
                       rules={[{ required: true, pattern: /^\d{3}$/, message: 'Debe ser 3 digitos numericos' }]}>
              <Input placeholder="001" maxLength={3} />
            </Form.Item>
          )}
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}><Input /></Form.Item>
          <Form.Item name="direccion" label="Direccion" rules={[{ required: true, max: 300 }]}><Input /></Form.Item>
          <Form.Item name="sucursalId" label="Sucursal asociada">
            <Select allowClear options={sucursales.map(s => ({ value: s.id, label: `${s.codigo} - ${s.nombre}` }))} />
          </Form.Item>
          {editingEst && <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>

      {/* Modal punto de emision */}
      <Modal title={editingPunto ? `Editar punto ${editingPunto.codigo}` : `Nuevo punto en ${estActual?.codigo}`}
             open={openPunto} onOk={guardarPunto} onCancel={() => setOpenPunto(false)} destroyOnClose>
        <Form form={formPunto} layout="vertical">
          {!editingPunto && (
            <Form.Item name="codigo" label="Codigo (3 digitos)"
                       rules={[{ required: true, pattern: /^\d{3}$/, message: 'Debe ser 3 digitos numericos' }]}>
              <Input placeholder="001" maxLength={3} />
            </Form.Item>
          )}
          <Form.Item name="descripcion" label="Descripcion" rules={[{ required: true, max: 150 }]}><Input /></Form.Item>
          {editingPunto && <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
