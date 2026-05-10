import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { marcasProductoApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { MarcaProducto } from '../../types';

const { Title } = Typography;

export const MarcasProductoPage = () => {
  const [data, setData] = useState<MarcaProducto[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<MarcaProducto | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await marcasProductoApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };
  const abrirEditar = (m: MarcaProducto) => { setEditing(m); setOpen(true); form.setFieldsValue(m); };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await marcasProductoApi.editar(editing.id, v);
      else await marcasProductoApi.crear(v);
      message.success(editing ? 'Actualizada' : 'Creada');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await marcasProductoApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<MarcaProducto> = [
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, m) => m.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, m) => (
        <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(m)} /></Tooltip>
            <Popconfirm title="Eliminar marca?" onConfirm={() => eliminar(m.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Marcas de producto</Title>
      <Card extra={
        <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva marca</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 15 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.nombre}` : 'Nueva marca'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose>
        <Form form={form} layout="vertical">
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}><Input /></Form.Item>
          <Form.Item name="descripcion" label="Descripcion"><Input.TextArea rows={2} /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
