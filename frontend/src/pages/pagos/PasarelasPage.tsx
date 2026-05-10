import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography,
  Drawer, Switch, Alert, Row, Col, Tooltip,
} from 'antd';
import { PlusOutlined, SettingOutlined, ApiOutlined, ReloadOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { pasarelasApi } from '../../api/pagos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Pasarela } from '../../types';

const { Title, Text } = Typography;

const PROVEEDORES = [
  { value: 'PAYPHONE',  label: 'PayPhone' },
  { value: 'DATAFAST',  label: 'Datafast' },
  { value: 'KUSHKI',    label: 'Kushki' },
  { value: 'PLACETOPAY', label: 'PlaceToPay' },
  { value: 'NUVEI',     label: 'Nuvei' },
  { value: 'PAYPAL',    label: 'PayPal' },
  { value: 'MANUAL',    label: 'Transferencia manual' },
];

const proveedorTag = (p: string) => {
  const colors: Record<string, string> = {
    PAYPHONE: 'magenta', DATAFAST: 'red', KUSHKI: 'cyan',
    PLACETOPAY: 'orange', NUVEI: 'purple', PAYPAL: 'blue',
    MANUAL: 'default',
  };
  return <Tag color={colors[p] || 'default'}>{p}</Tag>;
};

export const PasarelasPage = () => {
  const [data, setData] = useState<Pasarela[]>([]);
  const [loading, setLoading] = useState(false);
  const [openCrear, setOpenCrear] = useState(false);
  const [openConfig, setOpenConfig] = useState(false);
  const [pasarelaSel, setPasarelaSel] = useState<Pasarela | null>(null);
  const [formCrear] = Form.useForm();
  const [formConfig] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await pasarelasApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const crear = async () => {
    const v = await formCrear.validateFields();
    try {
      await pasarelasApi.crear(v);
      message.success('Pasarela creada');
      setOpenCrear(false); formCrear.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const abrirConfig = (p: Pasarela) => {
    setPasarelaSel(p);
    formConfig.resetFields();
    formConfig.setFieldsValue({
      activo: p.activo, ambiente: p.ambiente, merchantId: p.merchantId,
      urlBasePruebas: p.urlBasePruebas, urlBaseProduccion: p.urlBaseProduccion,
      comisionPorcentaje: p.comisionPorcentaje, comisionFija: p.comisionFija,
    });
    setOpenConfig(true);
  };

  const guardarConfig = async () => {
    if (!pasarelaSel) return;
    const v = await formConfig.validateFields();
    try {
      await pasarelasApi.configurar(pasarelaSel.id, v);
      message.success('Configuracion guardada');
      setOpenConfig(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Pasarela> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 200, render: (v) => <Text code>{v}</Text> },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Proveedor', dataIndex: 'proveedor', width: 130, render: proveedorTag },
    { title: 'Ambiente', dataIndex: 'ambiente', width: 110,
      render: (v) => <Tag color={v === 'PRODUCCION' ? 'green' : 'orange'}>{v}</Tag> },
    { title: 'Comision', key: 'c', width: 120, align: 'right',
      render: (_, p) => `${Number(p.comisionPorcentaje).toFixed(2)}% + $${Number(p.comisionFija).toFixed(2)}` },
    { title: 'Credenciales', dataIndex: 'credencialesConfiguradas', width: 130,
      render: (v, p) => p.proveedor === 'MANUAL' ? <Tag>N/A</Tag> :
        v ? <Tag color="green">Configuradas</Tag> : <Tag color="orange">Pendientes</Tag> },
    { title: 'Activa', dataIndex: 'activo', width: 90,
      render: (v) => v ? <Tag color="green">Si</Tag> : <Tag>No</Tag> },
    { title: '', key: 'a', width: 50,
      render: (_, p) => (
        <PermissionGate permiso="PASARELAS_GESTIONAR">
          <Tooltip title="Configurar"><Button size="small" icon={<SettingOutlined />}
                                                onClick={() => abrirConfig(p)} /></Tooltip>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}><ApiOutlined /> Pasarelas de pago</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Las credenciales de cada pasarela se almacenan cifradas"
             description="Para activar una pasarela en modo produccion necesitas un contrato firmado con el proveedor y las credenciales que ellos te entregan. En desarrollo puedes operar en modo simulacion sin credenciales reales." />

      <Card extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="PASARELAS_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpenCrear(true)}>
              Nueva pasarela
            </Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={false} />
      </Card>

      <Modal title="Nueva pasarela" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose>
        <Form form={formCrear} layout="vertical" initialValues={{ ambiente: 'PRUEBAS', moneda: 'USD' }}>
          <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 30 }]}>
            <Input placeholder="PAYPHONE_PROD" />
          </Form.Item>
          <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 150 }]}>
            <Input placeholder="PayPhone Produccion" />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="proveedor" label="Proveedor" rules={[{ required: true }]}>
                <Select options={PROVEEDORES} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="ambiente" label="Ambiente" rules={[{ required: true }]}>
                <Select options={[
                  { value: 'PRUEBAS', label: 'Pruebas' },
                  { value: 'PRODUCCION', label: 'Produccion' },
                ]} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="moneda" label="Moneda" rules={[{ required: true }]}>
                <Select options={[{ value: 'USD', label: 'USD' }]} />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>

      <Drawer title={pasarelaSel ? `Configurar ${pasarelaSel.nombre}` : ''} open={openConfig}
              onClose={() => setOpenConfig(false)} width={500}
              extra={<Button type="primary" onClick={guardarConfig}>Guardar</Button>}>
        {pasarelaSel && (
          <Form form={formConfig} layout="vertical">
            <Form.Item name="activo" label="Pasarela activa" valuePropName="checked">
              <Switch />
            </Form.Item>
            <Form.Item name="ambiente" label="Ambiente">
              <Select options={[
                { value: 'PRUEBAS',    label: 'Pruebas' },
                { value: 'PRODUCCION', label: 'Produccion' },
              ]} />
            </Form.Item>

            {pasarelaSel.proveedor !== 'MANUAL' && (
              <>
                <Title level={5} style={{ marginTop: 24 }}>Credenciales</Title>
                <Alert type="warning" showIcon style={{ marginBottom: 12 }}
                       message="Solo necesitas ingresar credenciales que cambian. Deja los campos vacios para mantener los actuales." />
                <Form.Item name="apiKey" label="API Key">
                  <Input.Password placeholder="Dejar vacio para no cambiar" />
                </Form.Item>
                <Form.Item name="apiSecret" label="API Secret">
                  <Input.Password placeholder="Dejar vacio para no cambiar" />
                </Form.Item>
                <Form.Item name="merchantId" label="Merchant ID">
                  <Input />
                </Form.Item>
                <Form.Item name="webhookSecret" label="Webhook secret">
                  <Input.Password placeholder="Dejar vacio para no cambiar" />
                </Form.Item>

                <Title level={5} style={{ marginTop: 16 }}>URLs base</Title>
                <Form.Item name="urlBasePruebas" label="URL base PRUEBAS">
                  <Input />
                </Form.Item>
                <Form.Item name="urlBaseProduccion" label="URL base PRODUCCION">
                  <Input />
                </Form.Item>
              </>
            )}

            <Title level={5} style={{ marginTop: 16 }}>Comisiones</Title>
            <Row gutter={12}>
              <Col span={12}>
                <Form.Item name="comisionPorcentaje" label="% Comision">
                  <InputNumber min={0} max={100} step={0.01} style={{ width: '100%' }} suffix="%" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="comisionFija" label="Comision fija">
                  <InputNumber min={0} step={0.01} style={{ width: '100%' }} prefix="$" />
                </Form.Item>
              </Col>
            </Row>
          </Form>
        )}
      </Drawer>
    </div>
  );
};
