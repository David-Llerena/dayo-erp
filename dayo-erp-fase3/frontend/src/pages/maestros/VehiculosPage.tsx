import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, Switch, message, Tag, Space, Popconfirm, Typography, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, CarOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { vehiculosApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { MarcaVehiculo, ModeloVehiculo } from '../../types';

const { Title, Text } = Typography;

export const VehiculosPage = () => {
  const [data, setData] = useState<MarcaVehiculo[]>([]);
  const [loading, setLoading] = useState(false);

  // Modal marca
  const [openMarca, setOpenMarca] = useState(false);
  const [editingMarca, setEditingMarca] = useState<MarcaVehiculo | null>(null);
  const [formMarca] = Form.useForm();

  // Modal modelo
  const [openModelo, setOpenModelo] = useState(false);
  const [editingModelo, setEditingModelo] = useState<ModeloVehiculo | null>(null);
  const [marcaActual, setMarcaActual] = useState<MarcaVehiculo | null>(null);
  const [formModelo] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await vehiculosApi.listarMarcas()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  // === Marca handlers ===
  const abrirCrearMarca = () => { setEditingMarca(null); setOpenMarca(true); formMarca.resetFields(); };
  const abrirEditarMarca = (m: MarcaVehiculo) => { setEditingMarca(m); setOpenMarca(true); formMarca.setFieldsValue(m); };

  const guardarMarca = async () => {
    const v = await formMarca.validateFields();
    try {
      if (editingMarca) await vehiculosApi.editarMarca(editingMarca.id, v);
      else await vehiculosApi.crearMarca(v);
      message.success(editingMarca ? 'Actualizada' : 'Creada');
      setOpenMarca(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminarMarca = async (id: number) => {
    try { await vehiculosApi.eliminarMarca(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // === Modelo handlers ===
  const abrirCrearModelo = (marca: MarcaVehiculo) => {
    setMarcaActual(marca); setEditingModelo(null); setOpenModelo(true); formModelo.resetFields();
  };
  const abrirEditarModelo = (marca: MarcaVehiculo, m: ModeloVehiculo) => {
    setMarcaActual(marca); setEditingModelo(m); setOpenModelo(true); formModelo.setFieldsValue(m);
  };

  const guardarModelo = async () => {
    const v = await formModelo.validateFields();
    try {
      if (editingModelo) await vehiculosApi.editarModelo(editingModelo.id, v);
      else if (marcaActual) await vehiculosApi.crearModelo({ ...v, marcaId: marcaActual.id });
      message.success(editingModelo ? 'Actualizado' : 'Creado');
      setOpenModelo(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminarModelo = async (id: number) => {
    try { await vehiculosApi.eliminarModelo(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columnasModelos = (marca: MarcaVehiculo): ColumnsType<ModeloVehiculo> => [
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, m) => m.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 110,
      render: (_, m) => (
        <PermissionGate permiso="VEHICULO_GESTIONAR">
          <Space>
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditarModelo(marca, m)} /></Tooltip>
            <Popconfirm title="Eliminar modelo?" onConfirm={() => eliminarModelo(m.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  const columns: ColumnsType<MarcaVehiculo> = [
    { title: 'Marca', dataIndex: 'nombre' },
    { title: 'Pais', dataIndex: 'paisOrigen' },
    { title: 'Modelos', key: 'm', width: 100,
      render: (_, m) => <Tag>{m.modelos?.length || 0}</Tag> },
    { title: 'Estado', key: 'e', width: 100,
      render: (_, m) => m.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: 'Acciones', key: 'a', width: 180,
      render: (_, m) => (
        <PermissionGate permiso="VEHICULO_GESTIONAR">
          <Space>
            <Tooltip title="Agregar modelo">
              <Button size="small" icon={<PlusOutlined />} onClick={() => abrirCrearModelo(m)} />
            </Tooltip>
            <Tooltip title="Editar marca"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditarMarca(m)} /></Tooltip>
            <Popconfirm title="Eliminar marca?" description="Debe estar sin modelos."
                        onConfirm={() => eliminarMarca(m.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}><CarOutlined /> Catalogo vehicular</Title>
      <Text type="secondary">Marcas y modelos de vehiculos para definir compatibilidad de repuestos.</Text>

      <Card style={{ marginTop: 16 }} extra={
        <PermissionGate permiso="VEHICULO_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrearMarca}>Nueva marca</Button>
        </PermissionGate>
      }>
        <Table
          rowKey="id" columns={columns} dataSource={data} loading={loading}
          pagination={{ pageSize: 15 }}
          expandable={{
            expandedRowRender: (m) => (
              <Table size="small" rowKey="id" pagination={false}
                     columns={columnasModelos(m)} dataSource={m.modelos || []}
                     locale={{ emptyText: 'Sin modelos' }} />
            ),
          }}
        />
      </Card>

      {/* Modal marca */}
      <Modal title={editingMarca ? `Editar ${editingMarca.nombre}` : 'Nueva marca de vehiculo'}
             open={openMarca} onOk={guardarMarca} onCancel={() => setOpenMarca(false)} destroyOnClose>
        <Form form={formMarca} layout="vertical">
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 100 }]}><Input /></Form.Item>
          <Form.Item name="paisOrigen" label="Pais de origen"><Input /></Form.Item>
          {editingMarca && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>

      {/* Modal modelo */}
      <Modal title={editingModelo ? `Editar modelo ${editingModelo.nombre}` : `Nuevo modelo en ${marcaActual?.nombre}`}
             open={openModelo} onOk={guardarModelo} onCancel={() => setOpenModelo(false)} destroyOnClose>
        <Form form={formModelo} layout="vertical">
          <Form.Item name="nombre" label="Nombre del modelo" rules={[{ required: true, max: 100 }]}>
            <Input placeholder="Hilux, Aveo, Tucson..." />
          </Form.Item>
          {editingModelo && <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
