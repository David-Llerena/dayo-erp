import { useEffect, useMemo, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, message, Tag, Typography, Tooltip,
} from 'antd';
import { EditOutlined, ReloadOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { parametrosApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Parametro } from '../../types';

const { Title, Text } = Typography;

export const ParametrosPage = () => {
  const [data, setData] = useState<Parametro[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Parametro | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await parametrosApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const grupos = useMemo(() => {
    const map: Record<string, Parametro[]> = {};
    for (const p of data) { const g = p.grupo || 'OTROS'; (map[g] = map[g] || []).push(p); }
    return map;
  }, [data]);

  const abrirEditar = (p: Parametro) => {
    setEditing(p); setOpen(true); form.setFieldsValue({ valor: p.valor });
  };

  const guardar = async () => {
    const values = await form.validateFields();
    if (!editing) return;
    try {
      await parametrosApi.actualizar(editing.id, values.valor);
      message.success('Parametro actualizado');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const renderTipo = (t: string) => {
    const colors: Record<string, string> = { STRING: 'blue', NUMBER: 'purple', BOOLEAN: 'cyan', JSON: 'gold' };
    return <Tag color={colors[t]}>{t}</Tag>;
  };

  const columns: ColumnsType<Parametro> = [
    { title: 'Clave', dataIndex: 'clave', render: (v) => <Text code>{v}</Text> },
    { title: 'Valor', dataIndex: 'valor', ellipsis: true,
      render: (v) => <Text>{v ?? <Text type="secondary">(vacio)</Text>}</Text> },
    { title: 'Tipo', dataIndex: 'tipoDato', width: 100, render: renderTipo },
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Editable', key: 'ed', width: 100,
      render: (_, p) => p.editable ? <Tag color="green">Si</Tag> : <Tag>No</Tag> },
    { title: 'Acciones', key: 'a', width: 90,
      render: (_, p) => (
        <PermissionGate permiso="PARAMETRO_GESTIONAR">
          <Tooltip title={p.editable ? 'Editar' : 'No editable'}>
            <Button size="small" icon={<EditOutlined />} disabled={!p.editable}
                    onClick={() => abrirEditar(p)} />
          </Tooltip>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}>Parametros del sistema</Title>
      <Text type="secondary">
        Configuracion global: ambiente SRI, tarifas IVA por defecto, dias de credito, emails, etc.
      </Text>

      <Card style={{ marginTop: 16 }} extra={
        <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
      } loading={loading}>
        {Object.keys(grupos).sort().map((g) => (
          <div key={g} style={{ marginBottom: 24 }}>
            <Title level={4}>{g}</Title>
            <Table
              size="small" rowKey="id" pagination={false}
              columns={columns} dataSource={grupos[g]}
            />
          </div>
        ))}
      </Card>

      <Modal title={`Editar ${editing?.clave}`} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose>
        {editing?.descripcion && (
          <p style={{ color: '#888', marginBottom: 16 }}>{editing.descripcion}</p>
        )}
        <Form form={form} layout="vertical">
          <Form.Item name="valor" label="Valor"
                     rules={[{ max: 500 }]}>
            {editing?.tipoDato === 'JSON'
              ? <Input.TextArea rows={6} />
              : <Input />}
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
