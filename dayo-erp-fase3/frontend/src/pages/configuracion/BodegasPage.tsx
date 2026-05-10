import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, Select, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { bodegasApi, sucursalesApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Bodega, Sucursal } from '../../types';

const { Title } = Typography;

export const BodegasPage = () => {
  const [data, setData] = useState<Bodega[]>([]);
  const [sucursales, setSucursales] = useState<Sucursal[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Bodega | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [bs, ss] = await Promise.all([bodegasApi.listar(), sucursalesApi.listar()]);
      setData(bs); setSucursales(ss);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const sucursalNombre = (id: number) => sucursales.find(s => s.id === id)?.nombre || '-';

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };
  const abrirEditar = (b: Bodega) => { setEditing(b); setOpen(true); form.setFieldsValue(b); };
  const cerrar = () => { setOpen(false); setEditing(null); form.resetFields(); };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (editing) await bodegasApi.editar(editing.id, values);
      else await bodegasApi.crear(values);
      message.success(editing ? 'Actualizada' : 'Creada');
      cerrar(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await bodegasApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Bodega> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100 },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Sucursal', key: 'suc', render: (_, b) => sucursalNombre(b.sucursalId) },
    { title: 'Direccion', dataIndex: 'direccion', ellipsis: true },
    { title: 'Principal', key: 'pri', width: 110,
      render: (_, b) => b.esPrincipal ? <Tag color="blue">Principal</Tag> : null },
    { title: 'Estado', key: 'estado', width: 100,
      render: (_, b) => b.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'acc', width: 110,
      render: (_, b) => (
        <PermissionGate permiso="BODEGA_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(b)} /></Tooltip>
            <Popconfirm title="Eliminar bodega?" onConfirm={() => eliminar(b.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Bodegas</Title>
      <Card extra={
        <PermissionGate permiso="BODEGA_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}
                  disabled={sucursales.length === 0}>Nueva bodega</Button>
        </PermissionGate>
      }>
        {sucursales.length === 0 && (
          <p style={{ color: '#999' }}>Crea primero una sucursal para poder agregar bodegas.</p>
        )}
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nueva bodega'} open={open}
             onOk={guardar} onCancel={cerrar} destroyOnClose>
        <Form form={form} layout="vertical">
          {!editing && (
            <>
              <Form.Item name="sucursalId" label="Sucursal" rules={[{ required: true }]}>
                <Select options={sucursales.map(s => ({ value: s.id, label: `${s.codigo} - ${s.nombre}` }))} />
              </Form.Item>
              <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 20 }]}><Input /></Form.Item>
            </>
          )}
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}><Input /></Form.Item>
          <Form.Item name="direccion" label="Direccion"><Input /></Form.Item>
          <Form.Item name="esPrincipal" label="Bodega principal" valuePropName="checked"><Switch /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
