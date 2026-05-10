import { useEffect, useMemo, useState } from 'react';
import {
  Button, Card, Form, Input, Modal, Popconfirm, Space, Switch, Table, Tag,
  Typography, message, Tooltip, Tree,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { DataNode } from 'antd/es/tree';
import { rolesApi, permisosApi } from '../../api/roles';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Rol, Permiso } from '../../types';

const { Title } = Typography;

export const RolesPage = () => {
  const [roles, setRoles] = useState<Rol[]>([]);
  const [permisos, setPermisos] = useState<Permiso[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Rol | null>(null);
  const [permisoIds, setPermisoIds] = useState<number[]>([]);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [rs, ps] = await Promise.all([rolesApi.listar(), permisosApi.listar()]);
      setRoles(rs); setPermisos(ps);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al cargar'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const treeData: DataNode[] = useMemo(() => {
    const grupos = new Map<string, Permiso[]>();
    permisos.forEach((p) => {
      if (!grupos.has(p.modulo)) grupos.set(p.modulo, []);
      grupos.get(p.modulo)!.push(p);
    });
    return Array.from(grupos.entries())
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([modulo, lista]) => ({
        title: modulo, key: `mod-${modulo}`, selectable: false,
        children: lista.map((p) => ({ title: `${p.codigo} - ${p.nombre}`, key: p.id })),
      }));
  }, [permisos]);

  const abrirCrear = () => { setEditing(null); setPermisoIds([]); setOpen(true); form.resetFields(); };

  const abrirEditar = (r: Rol) => {
    setEditing(r); setPermisoIds(r.permisos.map((p) => p.id)); setOpen(true);
    form.setFieldsValue({ codigo: r.codigo, nombre: r.nombre, descripcion: r.descripcion, activo: r.activo });
  };

  const cerrar = () => { setOpen(false); setEditing(null); setPermisoIds([]); form.resetFields(); };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (editing) {
        await rolesApi.editar(editing.id, {
          nombre: values.nombre, descripcion: values.descripcion,
          activo: values.activo, permisoIds,
        });
        message.success('Rol actualizado');
      } else {
        await rolesApi.crear({
          codigo: values.codigo, nombre: values.nombre,
          descripcion: values.descripcion, permisoIds,
        });
        message.success('Rol creado');
      }
      cerrar(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const eliminar = async (r: Rol) => {
    try { await rolesApi.eliminar(r.id); message.success('Rol eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'No se pudo eliminar'); }
  };

  const columns: ColumnsType<Rol> = [
    { title: 'Codigo', dataIndex: 'codigo', key: 'codigo', width: 180 },
    { title: 'Nombre', dataIndex: 'nombre', key: 'nombre' },
    { title: 'Descripcion', dataIndex: 'descripcion', key: 'descripcion', ellipsis: true },
    { title: 'Permisos', key: 'permisos', width: 110,
      render: (_, r) => <Tag color="purple">{r.permisos.length}</Tag> },
    { title: 'Tipo', key: 'tipo', width: 110,
      render: (_, r) => r.esSistema ? <Tag color="gold">Sistema</Tag> : <Tag>Personalizado</Tag> },
    { title: 'Activo', key: 'activo', width: 90,
      render: (_, r) => r.activo ? <Tag color="green">Si</Tag> : <Tag>No</Tag> },
    { title: 'Acciones', key: 'acc', width: 130,
      render: (_, r) => (
        <Space>
          <PermissionGate permiso="ROL_GESTIONAR">
            <Tooltip title="Editar">
              <Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(r)} />
            </Tooltip>
            {!r.esSistema && (
              <Popconfirm title="Eliminar rol" description={`Eliminar el rol ${r.codigo}?`}
                          onConfirm={() => eliminar(r)} okText="Eliminar" cancelText="Cancelar"
                          okButtonProps={{ danger: true }}>
                <Button size="small" icon={<DeleteOutlined />} danger />
              </Popconfirm>
            )}
          </PermissionGate>
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}>Roles y permisos</Title>
      <Card extra={
        <PermissionGate permiso="ROL_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo rol</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={roles} loading={loading} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal title={editing ? `Editar rol ${editing.codigo}` : 'Nuevo rol'}
             open={open} onOk={guardar} onCancel={cerrar} width={680} destroyOnClose>
        <Form form={form} layout="vertical">
          {!editing && (
            <Form.Item name="codigo" label="Codigo"
                       rules={[{ required: true, max: 50 }]}
                       extra="Codigo unico, en mayusculas (ej: VENDEDOR_SENIOR)">
              <Input style={{ textTransform: 'uppercase' }} />
            </Form.Item>
          )}

          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 100 }]}>
            <Input />
          </Form.Item>

          <Form.Item name="descripcion" label="Descripcion">
            <Input.TextArea rows={2} />
          </Form.Item>

          {editing && (
            <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>
          )}

          <Form.Item label="Permisos asignados">
            <div style={{ border: '1px solid #d9d9d9', borderRadius: 6, padding: 8, maxHeight: 320, overflow: 'auto' }}>
              <Tree checkable treeData={treeData} checkedKeys={permisoIds}
                    onCheck={(checked) => {
                      const keys = Array.isArray(checked) ? checked : checked.checked;
                      setPermisoIds((keys as (string | number)[]).filter((k) => typeof k === 'number') as number[]);
                    }}
                    defaultExpandAll />
            </div>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
