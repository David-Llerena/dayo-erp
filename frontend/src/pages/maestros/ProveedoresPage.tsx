import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Tabs, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { proveedoresApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import { PersonaFields } from '../../components/maestros/PersonaFields';
import type { Proveedor, Page } from '../../types';

const { Title } = Typography;

export const ProveedoresPage = () => {
  const [data, setData] = useState<Page<Proveedor>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);

  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Proveedor | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await proveedoresApi.buscar(q || undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [page]);

  const buscar = () => { setPage(0); cargar(); };

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };

  const abrirEditar = (p: Proveedor) => {
    setEditing(p); setOpen(true);
    form.setFieldsValue({
      persona: {
        razonSocial: p.razonSocial, nombreComercial: p.nombreComercial,
        email: p.email, telefono: p.telefono, celular: p.celular,
        direccion: p.direccion, ciudad: p.ciudad, provincia: p.provincia,
      },
      contactoComercial: p.contactoComercial,
      telefonoContacto: p.telefonoContacto,
      emailContacto: p.emailContacto,
      plazoPagoDias: p.plazoPagoDias,
      cuentaContable: p.cuentaContable,
      observaciones: p.observaciones,
    });
  };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await proveedoresApi.editar(editing.id, v);
      else await proveedoresApi.crear(v);
      message.success(editing ? 'Proveedor actualizado' : 'Proveedor creado');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const eliminar = async (id: number) => {
    try { await proveedoresApi.eliminar(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Proveedor> = [
    { title: 'RUC/CI', dataIndex: 'identificacion', width: 140 },
    { title: 'Razon social', dataIndex: 'razonSocial' },
    { title: 'Contacto', dataIndex: 'contactoComercial', width: 180 },
    { title: 'Telefono', dataIndex: 'telefono', width: 120 },
    { title: 'Plazo (dias)', dataIndex: 'plazoPagoDias', width: 110 },
    { title: 'Estado', key: 'e', width: 90,
      render: (_, p) => p.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, p) => (
        <PermissionGate permiso="PROVEEDOR_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(p)} /></Tooltip>
            <Popconfirm title="Eliminar?" onConfirm={() => eliminar(p.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Proveedores</Title>
      <Card extra={
        <Space>
          <Input placeholder="Buscar por nombre o RUC" value={q} onChange={(e) => setQ(e.target.value)}
                 onPressEnter={buscar} prefix={<SearchOutlined />} style={{ width: 280 }} allowClear />
          <Button onClick={buscar}>Buscar</Button>
          <PermissionGate permiso="PROVEEDOR_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo proveedor</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.razonSocial}` : 'Nuevo proveedor'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose width={700}>
        <Form form={form} layout="vertical" initialValues={{ plazoPagoDias: 0 }}>
          <Tabs items={[
            {
              key: 'datos', label: 'Datos generales',
              children: <PersonaFields modoEdicion={!!editing} prefijo="persona" />,
            },
            {
              key: 'comercial', label: 'Comercial',
              children: (
                <>
                  <Form.Item name="contactoComercial" label="Persona de contacto comercial">
                    <Input />
                  </Form.Item>
                  <Form.Item name="telefonoContacto" label="Telefono del contacto">
                    <Input />
                  </Form.Item>
                  <Form.Item name="emailContacto" label="Email del contacto" rules={[{ type: 'email' }]}>
                    <Input />
                  </Form.Item>
                  <Form.Item name="plazoPagoDias" label="Plazo de pago (dias)">
                    <InputNumber style={{ width: '100%' }} min={0} max={365} />
                  </Form.Item>
                  <Form.Item name="cuentaContable" label="Cuenta contable (opcional)">
                    <Input maxLength={20} />
                  </Form.Item>
                  <Form.Item name="observaciones" label="Observaciones">
                    <Input.TextArea rows={3} />
                  </Form.Item>
                </>
              ),
            },
          ]} />
        </Form>
      </Modal>
    </div>
  );
};
