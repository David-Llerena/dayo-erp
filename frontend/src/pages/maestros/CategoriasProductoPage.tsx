import { useEffect, useState } from 'react';
import {
  Card, Tree, Button, Modal, Form, Input, Switch, Select, message, Typography, Space, Popconfirm, Tag,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons';
import { categoriasProductoApi } from '../../api/maestros';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { CategoriaNodo, CategoriaProducto } from '../../types';

const { Title, Text } = Typography;

interface NodoConPadre extends CategoriaNodo { padreId?: number; }

export const CategoriasProductoPage = () => {
  const [arbol, setArbol] = useState<CategoriaNodo[]>([]);
  const [planos, setPlanos] = useState<CategoriaProducto[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<CategoriaProducto | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [a, p] = await Promise.all([categoriasProductoApi.arbol(), categoriasProductoApi.listar()]);
      setArbol(a); setPlanos(p);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = (padreId?: number) => {
    setEditing(null); setOpen(true); form.resetFields();
    if (padreId) form.setFieldsValue({ padreId });
  };

  const abrirEditar = (id: number) => {
    const cat = planos.find(c => c.id === id);
    if (cat) { setEditing(cat); setOpen(true); form.setFieldsValue(cat); }
  };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await categoriasProductoApi.editar(editing.id, v);
      else await categoriasProductoApi.crear(v);
      message.success(editing ? 'Actualizada' : 'Creada');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await categoriasProductoApi.eliminar(id); message.success('Eliminada'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // Convierte arbol al formato que espera AntD Tree
  const toTreeData = (nodos: CategoriaNodo[]): any[] => nodos.map(n => ({
    key: n.id,
    title: (
      <Space>
        <span>{n.nombre}</span>
        {!n.activo && <Tag>Inactiva</Tag>}
        <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
          <Button size="small" type="text" icon={<PlusOutlined />} title="Agregar subcategoria"
                  onClick={(e) => { e.stopPropagation(); abrirCrear(n.id); }} />
          <Button size="small" type="text" icon={<EditOutlined />}
                  onClick={(e) => { e.stopPropagation(); abrirEditar(n.id); }} />
          <Popconfirm title="Eliminar?" onConfirm={() => eliminar(n.id)} okText="Si" cancelText="No">
            <Button size="small" type="text" icon={<DeleteOutlined />} danger
                    onClick={(e) => e.stopPropagation()} />
          </Popconfirm>
        </PermissionGate>
      </Space>
    ),
    children: n.hijos.length > 0 ? toTreeData(n.hijos) : undefined,
  }));

  // Excluir descendientes para el select de padre (evitar ciclos)
  const opcionesPadre = () => {
    if (!editing) return planos.map(c => ({ value: c.id, label: c.nombre }));
    const descendientes = new Set<number>([editing.id]);
    let added = true;
    while (added) {
      added = false;
      for (const c of planos) {
        if (c.padreId && descendientes.has(c.padreId) && !descendientes.has(c.id)) {
          descendientes.add(c.id); added = true;
        }
      }
    }
    return planos.filter(c => !descendientes.has(c.id))
      .map(c => ({ value: c.id, label: c.nombre }));
  };

  return (
    <div>
      <Title level={2}>Categorias de producto</Title>
      <Text type="secondary">Estructura jerarquica de categorias.</Text>

      <Card style={{ marginTop: 16 }} extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="MAESTRO_PRODUCTO_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => abrirCrear()}>Nueva categoria raiz</Button>
          </PermissionGate>
        </Space>
      } loading={loading}>
        {arbol.length === 0
          ? <Text type="secondary">Aun no hay categorias.</Text>
          : <Tree treeData={toTreeData(arbol)} defaultExpandAll selectable={false} />}
      </Card>

      <Modal title={editing ? `Editar ${editing.nombre}` : 'Nueva categoria'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose>
        <Form form={form} layout="vertical">
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}><Input /></Form.Item>
          <Form.Item name="padreId" label="Categoria padre (opcional)">
            <Select allowClear options={opcionesPadre()} placeholder="Sin padre (raiz)" />
          </Form.Item>
          <Form.Item name="descripcion" label="Descripcion"><Input.TextArea rows={2} /></Form.Item>
          {editing && <Form.Item name="activo" label="Activa" valuePropName="checked"><Switch /></Form.Item>}
        </Form>
      </Modal>
    </div>
  );
};
