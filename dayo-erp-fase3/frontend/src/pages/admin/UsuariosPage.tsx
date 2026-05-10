import { useEffect, useState } from 'react';
import {
  Button, Card, Form, Input, Modal, Popconfirm, Select, Space, Switch,
  Table, Tag, Typography, message, Tooltip,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, UnlockOutlined, KeyOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { usuariosApi } from '../../api/usuarios';
import { rolesApi } from '../../api/roles';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Usuario, Rol } from '../../types';

const { Title } = Typography;
type ModalMode = 'crear' | 'editar' | 'reset' | null;

export const UsuariosPage = () => {
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [roles, setRoles] = useState<Rol[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalMode, setModalMode] = useState<ModalMode>(null);
  const [editing, setEditing] = useState<Usuario | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [us, rs] = await Promise.all([usuariosApi.listar(), rolesApi.listar()]);
      setUsuarios(us); setRoles(rs);
    } catch (e: any) {
      message.error(e?.response?.data?.message || 'Error al cargar usuarios');
    } finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => { setEditing(null); setModalMode('crear'); form.resetFields(); };

  const abrirEditar = (u: Usuario) => {
    setEditing(u); setModalMode('editar');
    form.setFieldsValue({
      email: u.email, nombres: u.nombres, apellidos: u.apellidos,
      telefono: u.telefono, activo: u.activo,
      rolIds: roles.filter((r) => u.roles.includes(r.codigo)).map((r) => r.id),
    });
  };

  const abrirReset = (u: Usuario) => { setEditing(u); setModalMode('reset'); form.resetFields(); };
  const cerrar = () => { setModalMode(null); setEditing(null); form.resetFields(); };

  const guardar = async () => {
    const values = await form.validateFields();
    try {
      if (modalMode === 'crear') {
        await usuariosApi.crear(values); message.success('Usuario creado');
      } else if (modalMode === 'editar' && editing) {
        await usuariosApi.editar(editing.id, values); message.success('Usuario actualizado');
      } else if (modalMode === 'reset' && editing) {
        await usuariosApi.resetPassword(editing.id, values.nuevoPassword);
        message.success('Password reseteado. El usuario debera cambiarlo al ingresar.');
      }
      cerrar(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al guardar'); }
  };

  const eliminar = async (u: Usuario) => {
    try { await usuariosApi.eliminar(u.id); message.success('Usuario eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'No se pudo eliminar'); }
  };

  const desbloquear = async (u: Usuario) => {
    try { await usuariosApi.desbloquear(u.id); message.success('Usuario desbloqueado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'No se pudo desbloquear'); }
  };

  const columns: ColumnsType<Usuario> = [
    { title: 'Username', dataIndex: 'username', key: 'username', sorter: (a, b) => a.username.localeCompare(b.username) },
    { title: 'Nombre', key: 'nombre', render: (_, u) => `${u.nombres} ${u.apellidos}` },
    { title: 'Email', dataIndex: 'email', key: 'email' },
    { title: 'Roles', key: 'roles',
      render: (_, u) => <Space wrap>{u.roles.map((r) => <Tag key={r} color="blue">{r}</Tag>)}</Space> },
    { title: 'Estado', key: 'estado', render: (_, u) => {
        if (u.bloqueado) return <Tag color="red">Bloqueado</Tag>;
        if (!u.activo) return <Tag color="default">Inactivo</Tag>;
        return <Tag color="green">Activo</Tag>;
      }},
    { title: 'Ultimo login', dataIndex: 'ultimoLogin', key: 'ultimoLogin',
      render: (v) => v ? new Date(v).toLocaleString('es-EC') : '—' },
    { title: 'Acciones', key: 'acc', width: 220,
      render: (_, u) => (
        <Space>
          <PermissionGate permiso="USUARIO_EDITAR">
            <Tooltip title="Editar">
              <Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(u)} />
            </Tooltip>
            <Tooltip title="Resetear contrasena">
              <Button size="small" icon={<KeyOutlined />} onClick={() => abrirReset(u)} />
            </Tooltip>
          </PermissionGate>
          {u.bloqueado && (
            <PermissionGate permiso="USUARIO_BLOQUEAR">
              <Tooltip title="Desbloquear">
                <Button size="small" icon={<UnlockOutlined />} onClick={() => desbloquear(u)} />
              </Tooltip>
            </PermissionGate>
          )}
          <PermissionGate permiso="USUARIO_ELIMINAR">
            <Popconfirm title="Eliminar usuario" description={`Eliminar a ${u.username}?`}
                        onConfirm={() => eliminar(u)} okText="Si, eliminar" cancelText="Cancelar"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </PermissionGate>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Title level={2}>Usuarios</Title>
      <Card extra={
        <PermissionGate permiso="USUARIO_CREAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo usuario</Button>
        </PermissionGate>
      }>
        <Table rowKey="id" columns={columns} dataSource={usuarios} loading={loading}
               pagination={{ pageSize: 10 }} scroll={{ x: 'max-content' }} />
      </Card>

      <Modal title={
          modalMode === 'crear' ? 'Nuevo usuario' :
          modalMode === 'editar' ? `Editar ${editing?.username}` :
          modalMode === 'reset' ? `Resetear contrasena de ${editing?.username}` : ''
        }
        open={modalMode !== null} onOk={guardar} onCancel={cerrar} width={560} destroyOnClose>
        <Form form={form} layout="vertical">
          {modalMode === 'crear' && (
            <>
              <Form.Item name="username" label="Username" rules={[{ required: true, min: 3, max: 50 }]}>
                <Input />
              </Form.Item>
              <Form.Item name="password" label="Password inicial" rules={[{ required: true, min: 8 }]}>
                <Input.Password />
              </Form.Item>
            </>
          )}

          {(modalMode === 'crear' || modalMode === 'editar') && (
            <>
              <Form.Item name="email" label="Email" rules={[{ required: true, type: 'email' }]}><Input /></Form.Item>
              <Form.Item name="nombres" label="Nombres" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="apellidos" label="Apellidos" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="telefono" label="Telefono"><Input /></Form.Item>
              <Form.Item name="rolIds" label="Roles">
                <Select mode="multiple" placeholder="Selecciona roles"
                        options={roles.map((r) => ({ value: r.id, label: `${r.codigo} - ${r.nombre}` }))} />
              </Form.Item>
              {modalMode === 'editar' && (
                <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>
              )}
            </>
          )}

          {modalMode === 'reset' && (
            <Form.Item name="nuevoPassword" label="Nueva contrasena"
                       rules={[{ required: true, min: 8 }]}
                       extra="El usuario debera cambiarla en el siguiente ingreso">
              <Input.Password />
            </Form.Item>
          )}
        </Form>
      </Modal>
    </div>
  );
};
