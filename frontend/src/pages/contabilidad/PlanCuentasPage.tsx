import { useEffect, useState } from 'react';
import {
  Card, Tree, Button, Modal, Form, Input, Select, message, Tag, Space, Typography,
  Drawer, Descriptions, Switch, Row, Col, Tooltip, Tabs,
} from 'antd';
import {
  PlusOutlined, EditOutlined, ReloadOutlined, AccountBookOutlined, SettingOutlined,
} from '@ant-design/icons';
import { planCuentasApi } from '../../api/contabilidad';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { CuentaArbol, CuentaContable, CuentaDefault } from '../../types';

const { Title, Text } = Typography;

const TIPOS = [
  { value: 'ACTIVO',     label: 'Activo' },
  { value: 'PASIVO',     label: 'Pasivo' },
  { value: 'PATRIMONIO', label: 'Patrimonio' },
  { value: 'INGRESO',    label: 'Ingreso' },
  { value: 'GASTO',      label: 'Gasto' },
  { value: 'COSTO',      label: 'Costo' },
  { value: 'ORDEN',      label: 'Orden' },
];

const tipoColor: Record<string, string> = {
  ACTIVO: 'blue', PASIVO: 'red', PATRIMONIO: 'purple',
  INGRESO: 'green', COSTO: 'orange', GASTO: 'volcano', ORDEN: 'default',
};

const construirTreeData = (nodos: CuentaArbol[]): any[] =>
  nodos.map(n => ({
    key: n.id,
    title: (
      <Space>
        <Text code style={{ fontSize: 11 }}>{n.codigo}</Text>
        <Text strong={n.nivel <= 2}>{n.nombre}</Text>
        <Tag color={tipoColor[n.tipo] || 'default'} style={{ fontSize: 10 }}>{n.tipo}</Tag>
        {n.movimiento && <Tag color="blue" style={{ fontSize: 10 }}>Mov</Tag>}
        <Text type="secondary" style={{ fontSize: 12 }}>${Number(n.saldo).toFixed(2)}</Text>
      </Space>
    ),
    children: n.hijos && n.hijos.length > 0 ? construirTreeData(n.hijos) : undefined,
  }));

export const PlanCuentasPage = () => {
  const [arbol, setArbol] = useState<CuentaArbol[]>([]);
  const [cuentas, setCuentas] = useState<CuentaContable[]>([]);
  const [defaults, setDefaults] = useState<CuentaDefault[]>([]);
  const [loading, setLoading] = useState(false);

  const [openCrear, setOpenCrear] = useState(false);
  const [openEditar, setOpenEditar] = useState(false);
  const [openDefaults, setOpenDefaults] = useState(false);
  const [cuentaSel, setCuentaSel] = useState<CuentaContable | null>(null);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [formCrear] = Form.useForm();
  const [formEditar] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try {
      const [a, c, d] = await Promise.all([
        planCuentasApi.arbol(),
        planCuentasApi.listar(),
        planCuentasApi.defaults(),
      ]);
      setArbol(a); setCuentas(c); setDefaults(d);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const onSelect = (keys: any[]) => {
    if (keys.length === 0) return;
    const c = cuentas.find(x => x.id === Number(keys[0]));
    if (c) { setCuentaSel(c); setDrawerOpen(true); }
  };

  const crear = async () => {
    const v = await formCrear.validateFields();
    try {
      await planCuentasApi.crear(v);
      message.success('Cuenta creada');
      setOpenCrear(false); formCrear.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const editar = async () => {
    if (!cuentaSel) return;
    const v = await formEditar.validateFields();
    try {
      await planCuentasApi.editar(cuentaSel.id, v);
      message.success('Cuenta editada');
      setOpenEditar(false); cargar();
      setDrawerOpen(false);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const abrirEditar = () => {
    if (!cuentaSel) return;
    formEditar.setFieldsValue({
      nombre: cuentaSel.nombre, activo: cuentaSel.activo,
      movimiento: cuentaSel.movimiento, descripcion: cuentaSel.descripcion,
    });
    setOpenEditar(true);
  };

  const cuentasMovimiento = cuentas.filter(c => c.movimiento && c.activo);

  return (
    <div>
      <Title level={2}><AccountBookOutlined /> Plan de cuentas</Title>

      <Card extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="CONTABILIDAD_CONFIG">
            <Button icon={<SettingOutlined />} onClick={() => setOpenDefaults(true)}>
              Cuentas por defecto
            </Button>
          </PermissionGate>
          <PermissionGate permiso="PLAN_CUENTAS_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              formCrear.resetFields();
              formCrear.setFieldsValue({ movimiento: true, naturaleza: 'DEUDORA', tipo: 'ACTIVO' });
              setOpenCrear(true);
            }}>Nueva cuenta</Button>
          </PermissionGate>
        </Space>
      } loading={loading}>
        <Tree treeData={construirTreeData(arbol)} onSelect={onSelect}
              defaultExpandAll={false} showLine />
      </Card>

      <Modal title="Nueva cuenta" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose width={600}>
        <Form form={formCrear} layout="vertical">
          <Row gutter={12}>
            <Col span={10}>
              <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 30 }]}>
                <Input placeholder="Ej. 1.1.05.001" />
              </Form.Item>
            </Col>
            <Col span={14}>
              <Form.Item name="padreId" label="Cuenta padre">
                <Select showSearch optionFilterProp="label" allowClear
                        options={cuentas.map(c => ({
                          value: c.id,
                          label: `${c.codigo} - ${c.nombre}`,
                        }))} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 200 }]}>
            <Input />
          </Form.Item>
          <Row gutter={12}>
            <Col span={10}>
              <Form.Item name="tipo" label="Tipo" rules={[{ required: true }]}>
                <Select options={TIPOS} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="naturaleza" label="Naturaleza" rules={[{ required: true }]}>
                <Select options={[
                  { value: 'DEUDORA',   label: 'Deudora' },
                  { value: 'ACREEDORA', label: 'Acreedora' },
                ]} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="movimiento" label="Acepta movimientos" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="descripcion" label="Descripcion">
            <Input.TextArea rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal title="Editar cuenta" open={openEditar} onOk={editar}
             onCancel={() => setOpenEditar(false)} destroyOnClose>
        <Form form={formEditar} layout="vertical">
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 200 }]}>
            <Input />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="activo" label="Activa" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="movimiento" label="Acepta movimientos" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="descripcion" label="Descripcion">
            <Input.TextArea rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </Modal>

      <Drawer title={cuentaSel ? `${cuentaSel.codigo} - ${cuentaSel.nombre}` : ''}
              open={drawerOpen} onClose={() => setDrawerOpen(false)} width={500}
              extra={cuentaSel && (
                <PermissionGate permiso="PLAN_CUENTAS_GESTIONAR">
                  <Button icon={<EditOutlined />} onClick={abrirEditar}>Editar</Button>
                </PermissionGate>
              )}>
        {cuentaSel && (
          <Descriptions column={1} bordered size="small">
            <Descriptions.Item label="Codigo"><Text code>{cuentaSel.codigo}</Text></Descriptions.Item>
            <Descriptions.Item label="Nombre">{cuentaSel.nombre}</Descriptions.Item>
            <Descriptions.Item label="Padre">{cuentaSel.padreCodigo || '—'}</Descriptions.Item>
            <Descriptions.Item label="Nivel">{cuentaSel.nivel}</Descriptions.Item>
            <Descriptions.Item label="Tipo">
              <Tag color={tipoColor[cuentaSel.tipo]}>{cuentaSel.tipo}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="Naturaleza">{cuentaSel.naturaleza}</Descriptions.Item>
            <Descriptions.Item label="Acepta movimientos">
              {cuentaSel.movimiento ? <Tag color="blue">Si</Tag> : <Tag>Agrupadora</Tag>}
            </Descriptions.Item>
            <Descriptions.Item label="Activa">
              {cuentaSel.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag>}
            </Descriptions.Item>
            <Descriptions.Item label="Saldo">
              <Text strong style={{ color: '#1677ff' }}>${Number(cuentaSel.saldo).toFixed(2)}</Text>
            </Descriptions.Item>
            {cuentaSel.descripcion && (
              <Descriptions.Item label="Descripcion">{cuentaSel.descripcion}</Descriptions.Item>
            )}
          </Descriptions>
        )}
      </Drawer>

      <Modal title="Cuentas por defecto" open={openDefaults} onCancel={() => setOpenDefaults(false)}
             footer={null} width={700}>
        <Text type="secondary">
          Estas cuentas se usan automaticamente al generar asientos contables desde otros modulos.
          Si una no esta configurada, los asientos automaticos para esos conceptos fallaran.
        </Text>
        <div style={{ marginTop: 16 }}>
          {defaults.map(d => (
            <Row key={d.id} gutter={12} style={{ marginBottom: 12, alignItems: 'center' }}>
              <Col span={8}>
                <Text strong>{d.concepto}</Text>
                {d.descripcion && (
                  <div><Text type="secondary" style={{ fontSize: 11 }}>{d.descripcion}</Text></div>
                )}
              </Col>
              <Col span={16}>
                <Select style={{ width: '100%' }} showSearch optionFilterProp="label"
                        value={d.cuentaId} placeholder="Sin asignar"
                        onChange={async (v) => {
                          try {
                            await planCuentasApi.asignarDefault(d.concepto, v);
                            message.success('Asignada');
                            cargar();
                          } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
                        }}
                        options={cuentasMovimiento.map(c => ({
                          value: c.id, label: `${c.codigo} - ${c.nombre}`,
                        }))} />
              </Col>
            </Row>
          ))}
        </div>
      </Modal>
    </div>
  );
};
