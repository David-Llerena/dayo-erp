import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Switch, Select, Tabs, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { vendedoresApi } from '../../api/maestros';
import { sucursalesApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import { PersonaFields } from '../../components/maestros/PersonaFields';
import type { Vendedor, Sucursal } from '../../types';

const { Title } = Typography;

export const VendedoresPage = () => {
  const [data, setData] = useState<Vendedor[]>([]);
  const [sucursales, setSucursales] = useState<Sucursal[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Vendedor | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [v, s] = await Promise.all([vendedoresApi.listar(), sucursalesApi.listar()]);
      setData(v); setSucursales(s);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const sucursalNombre = (id?: number) => id ? sucursales.find(s => s.id === id)?.nombre || '-' : '-';

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };

  const abrirEditar = (v: Vendedor) => {
    setEditing(v); setOpen(true);
    form.setFieldsValue({
      persona: {
        razonSocial: v.razonSocial, email: v.email,
        telefono: v.telefono, celular: v.celular,
      },
      codigo: v.codigo,
      sucursalId: v.sucursalId,
      porcentajeComision: v.porcentajeComision,
      metaMensual: v.metaMensual,
      activo: v.activo,
    });
  };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (editing) await vendedoresApi.editar(editing.id, values);
      else await vendedoresApi.crear(values);
      message.success(editing ? 'Actualizado' : 'Creado');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await vendedoresApi.eliminar(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Vendedor> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 100 },
    { title: 'Identificacion', dataIndex: 'identificacion', width: 130 },
    { title: 'Nombre', dataIndex: 'razonSocial' },
    { title: 'Sucursal', key: 's', width: 160, render: (_, v) => sucursalNombre(v.sucursalId) },
    { title: 'Comision', dataIndex: 'porcentajeComision', width: 100,
      render: (v: number) => `${Number(v).toFixed(2)}%` },
    { title: 'Meta mensual', dataIndex: 'metaMensual', width: 130,
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Estado', key: 'e', width: 90,
      render: (_, v) => v.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, v) => (
        <PermissionGate permiso="VENDEDOR_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(v)} /></Tooltip>
            <Popconfirm title="Eliminar vendedor?" onConfirm={() => eliminar(v.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Vendedores</Title>
      <Card extra={
        <PermissionGate permiso="VENDEDOR_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo vendedor</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 15 }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nuevo vendedor'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose width={700}>
        <Form form={form} layout="vertical" initialValues={{ porcentajeComision: 0, metaMensual: 0 }}>
          <Tabs items={[
            {
              key: 'datos', label: 'Datos personales',
              children: <PersonaFields modoEdicion={!!editing} prefijo="persona" />,
            },
            {
              key: 'comercial', label: 'Configuracion comercial',
              children: (
                <>
                  {!editing && (
                    <Form.Item name="codigo" label="Codigo del vendedor"
                               rules={[{ required: true, max: 20 }]}>
                      <Input placeholder="V001" />
                    </Form.Item>
                  )}
                  <Form.Item name="sucursalId" label="Sucursal">
                    <Select allowClear options={sucursales.map(s => ({ value: s.id, label: `${s.codigo} - ${s.nombre}` }))} />
                  </Form.Item>
                  <Form.Item name="porcentajeComision" label="Comision (%)"
                             rules={[{ type: 'number', min: 0, max: 100 }]}>
                    <InputNumber style={{ width: '100%' }} min={0} max={100} step={0.5} />
                  </Form.Item>
                  <Form.Item name="metaMensual" label="Meta mensual ($)">
                    <InputNumber style={{ width: '100%' }} min={0} step={100} />
                  </Form.Item>
                  {editing && <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>}
                </>
              ),
            },
          ]} />
        </Form>
      </Modal>
    </div>
  );
};
