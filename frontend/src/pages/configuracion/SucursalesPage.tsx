import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { sucursalesApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Sucursal } from '../../types';

const { Title } = Typography;

export const SucursalesPage = () => {
  const [data, setData] = useState<Sucursal[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Sucursal | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await sucursalesApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };
  const abrirEditar = (s: Sucursal) => {
    setEditing(s); setOpen(true);
    form.setFieldsValue(s);
  };
  const cerrar = () => { setOpen(false); setEditing(null); form.resetFields(); };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (editing) await sucursalesApi.editar(editing.id, values);
      else await sucursalesApi.crear(values);
      message.success(editing ? 'Actualizada' : 'Creada');
      cerrar(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await sucursalesApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Sucursal> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100 },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Direccion', dataIndex: 'direccion', ellipsis: true },
    { title: 'Telefono', dataIndex: 'telefono', width: 130 },
    { title: 'Matriz', key: 'matriz', width: 90,
      render: (_, s) => s.esMatriz ? <Tag color="gold">Matriz</Tag> : null },
    { title: 'Estado', key: 'estado', width: 100,
      render: (_, s) => s.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'acc', width: 110,
      render: (_, s) => (
        <PermissionGate permiso="SUCURSAL_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(s)} /></Tooltip>
            <Popconfirm title="Eliminar sucursal?" onConfirm={() => eliminar(s.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Sucursales</Title>
      <Card extra={
        <PermissionGate permiso="SUCURSAL_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva sucursal</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nueva sucursal'} open={open}
             onOk={guardar} onCancel={cerrar} destroyOnClose>
        <Form form={form} layout="vertical">
          {!editing && (
            <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 20 }]}>
              <Input />
            </Form.Item>
          )}
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="direccion" label="Direccion"><Input /></Form.Item>
          <Form.Item name="telefono" label="Telefono"><Input /></Form.Item>
          <Form.Item name="esMatriz" label="Es matriz" valuePropName="checked"><Switch /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
