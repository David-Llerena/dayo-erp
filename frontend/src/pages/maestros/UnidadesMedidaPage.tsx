import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { unidadesMedidaApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { UnidadMedida } from '../../types';

const { Title, Text } = Typography;

export const UnidadesMedidaPage = () => {
  const [data, setData] = useState<UnidadMedida[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<UnidadMedida | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await unidadesMedidaApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };
  const abrirEditar = (u: UnidadMedida) => { setEditing(u); setOpen(true); form.setFieldsValue(u); };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await unidadesMedidaApi.editar(editing.id, v);
      else await unidadesMedidaApi.crear(v);
      message.success(editing ? 'Actualizada' : 'Creada');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await unidadesMedidaApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<UnidadMedida> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100, render: (v) => <Text code>{v}</Text> },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Permite decimales', key: 'pd', width: 150,
      render: (_, u) => u.permiteDecimales ? <Tag color="blue">Si</Tag> : <Tag>No</Tag> },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, u) => u.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, u) => (
        <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(u)} /></Tooltip>
            <Popconfirm title="Eliminar?" onConfirm={() => eliminar(u.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Unidades de medida</Title>
      <Card extra={
        <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nueva unidad</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 15 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nueva unidad'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose>
        <Form form={form} layout="vertical">
          {!editing && (
            <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 10 }]}>
              <Input placeholder="UND, CAJ, KG..." style={{ textTransform: 'uppercase' }} />
            </Form.Item>
          )}
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 100 }]}><Input /></Form.Item>
          <Form.Item name="permiteDecimales" label="Permite decimales" valuePropName="checked"><Switch /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
