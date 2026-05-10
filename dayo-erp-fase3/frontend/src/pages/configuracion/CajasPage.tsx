import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, Select, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { cajasApi, sucursalesApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Caja, Sucursal } from '../../types';

const { Title } = Typography;

export const CajasPage = () => {
  const [data, setData] = useState<Caja[]>([]);
  const [sucursales, setSucursales] = useState<Sucursal[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Caja | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [cs, ss] = await Promise.all([cajasApi.listar(), sucursalesApi.listar()]);
      setData(cs); setSucursales(ss);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const sucursalNombre = (id: number) => sucursales.find(s => s.id === id)?.nombre || '-';

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };
  const abrirEditar = (c: Caja) => { setEditing(c); setOpen(true); form.setFieldsValue(c); };
  const cerrar = () => { setOpen(false); setEditing(null); form.resetFields(); };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (editing) await cajasApi.editar(editing.id, values);
      else await cajasApi.crear(values);
      message.success(editing ? 'Actualizada' : 'Creada');
      cerrar(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await cajasApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Caja> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100 },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Sucursal', key: 'suc', render: (_, c) => sucursalNombre(c.sucursalId) },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Estado', key: 'estado', width: 100,
      render: (_, c) => c.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'acc', width: 110,
      render: (_, c) => (
        <PermissionGate permiso="CAJA_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(c)} /></Tooltip>
            <Popconfirm title="Eliminar caja?" onConfirm={() => eliminar(c.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Cajas</Title>
      <Card extra={
        <PermissionGate permiso="CAJA_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}
                  disabled={sucursales.length === 0}>Nueva caja</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nueva caja'} open={open}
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
          <Form.Item name="descripcion" label="Descripcion"><Input.TextArea rows={2} /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
