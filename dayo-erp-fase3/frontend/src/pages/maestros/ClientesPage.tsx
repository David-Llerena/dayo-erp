import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, Tabs, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { clientesApi, vendedoresApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import { PersonaFields } from '../../components/maestros/PersonaFields';
import type { Cliente, Vendedor, Page } from '../../types';

const { Title } = Typography;

const TIPOS_CLIENTE = [
  { value: 'FINAL',     label: 'Consumidor final' },
  { value: 'MAYORISTA', label: 'Mayorista' },
  { value: 'ESPECIAL',  label: 'Especial' },
];

export const ClientesPage = () => {
  const [data, setData] = useState<Page<Cliente>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [vendedores, setVendedores] = useState<Vendedor[]>([]);

  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Cliente | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [d, v] = await Promise.all([clientesApi.buscar(q || undefined, page, 20), vendedoresApi.listar()]);
      setData(d); setVendedores(v);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [page]);

  const buscar = () => { setPage(0); cargar(); };

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };

  const abrirEditar = (c: Cliente) => {
    setEditing(c); setOpen(true);
    form.setFieldsValue({
      persona: {
        razonSocial: c.razonSocial, nombreComercial: c.nombreComercial,
        email: c.email, telefono: c.telefono, celular: c.celular,
        direccion: c.direccion, ciudad: c.ciudad, provincia: c.provincia,
      },
      tipoCliente: c.tipoCliente,
      limiteCredito: c.limiteCredito,
      diasCredito: c.diasCredito,
      descuentoDefecto: c.descuentoDefecto,
      vendedorId: c.vendedorId,
      observaciones: c.observaciones,
    });
  };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await clientesApi.editar(editing.id, v);
      else await clientesApi.crear(v);
      message.success(editing ? 'Cliente actualizado' : 'Cliente creado');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const eliminar = async (id: number) => {
    try { await clientesApi.eliminar(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const vendedorNombre = (id?: number) => id ? vendedores.find(v => v.id === id)?.razonSocial || '-' : '-';

  const columns: ColumnsType<Cliente> = [
    { title: 'Identificacion', dataIndex: 'identificacion', width: 140 },
    { title: 'Razon social', dataIndex: 'razonSocial' },
    { title: 'Tipo', dataIndex: 'tipoCliente', width: 110,
      render: (t: string) => <Tag color={t === 'MAYORISTA' ? 'blue' : t === 'ESPECIAL' ? 'purple' : 'default'}>{t}</Tag> },
    { title: 'Telefono', dataIndex: 'telefono', width: 120 },
    { title: 'Vendedor', key: 'v', width: 160, render: (_, c) => vendedorNombre(c.vendedorId) },
    { title: 'Credito', key: 'cr', width: 100,
      render: (_, c) => c.limiteCredito > 0 ? `$${Number(c.limiteCredito).toFixed(2)}` : '-' },
    { title: 'Estado', key: 'e', width: 90,
      render: (_, c) => c.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, c) => (
        <PermissionGate permiso="CLIENTE_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(c)} /></Tooltip>
            <Popconfirm title="Eliminar cliente?" onConfirm={() => eliminar(c.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Clientes</Title>
      <Card extra={
        <Space>
          <Input placeholder="Buscar por nombre o identificacion" value={q} onChange={(e) => setQ(e.target.value)}
                 onPressEnter={buscar} prefix={<SearchOutlined />} style={{ width: 280 }} allowClear />
          <Button onClick={buscar}>Buscar</Button>
          <PermissionGate permiso="CLIENTE_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo cliente</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      <Modal title={editing ? `Editar ${editing.razonSocial}` : 'Nuevo cliente'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose width={700}>
        <Form form={form} layout="vertical" initialValues={{ tipoCliente: 'FINAL', limiteCredito: 0, diasCredito: 0, descuentoDefecto: 0 }}>
          <Tabs items={[
            {
              key: 'datos', label: 'Datos generales',
              children: <PersonaFields modoEdicion={!!editing} prefijo="persona" />,
            },
            {
              key: 'comercial', label: 'Comercial',
              children: (
                <>
                  <Form.Item name="tipoCliente" label="Tipo de cliente" rules={[{ required: true }]}>
                    <Select options={TIPOS_CLIENTE} />
                  </Form.Item>
                  <Form.Item name="vendedorId" label="Vendedor asignado">
                    <Select allowClear options={vendedores.map(v => ({ value: v.id, label: `${v.codigo} - ${v.razonSocial}` }))} />
                  </Form.Item>
                  <Form.Item name="limiteCredito" label="Limite de credito ($)" rules={[{ type: 'number', min: 0 }]}>
                    <InputNumber style={{ width: '100%' }} min={0} step={50} />
                  </Form.Item>
                  <Form.Item name="diasCredito" label="Dias de credito" rules={[{ type: 'number', min: 0 }]}>
                    <InputNumber style={{ width: '100%' }} min={0} max={365} />
                  </Form.Item>
                  <Form.Item name="descuentoDefecto" label="Descuento por defecto (%)" rules={[{ type: 'number', min: 0, max: 100 }]}>
                    <InputNumber style={{ width: '100%' }} min={0} max={100} step={0.5} />
                  </Form.Item>
                  <Form.Item name="observaciones" label="Observaciones"><Input.TextArea rows={3} /></Form.Item>
                </>
              ),
            },
          ]} />
        </Form>
      </Modal>
    </div>
  );
};
