import { useEffect, useState } from 'react';
import { Card, Form, Input, Button, Switch, Select, Typography, message, Row, Col, Alert } from 'antd';
import { SaveOutlined } from '@ant-design/icons';
import { empresaApi } from '../../api/configuracion';
import type { Empresa } from '../../types';
import { PermissionGate } from '../../components/auth/PermissionGate';

const { Title, Paragraph } = Typography;

export const EmpresaPage = () => {
  const [form] = Form.useForm<Empresa>();
  const [loading, setLoading] = useState(false);
  const [exists, setExists] = useState(false);

  const cargar = async () => {
    try {
      const e = await empresaApi.obtener();
      form.setFieldsValue(e);
      setExists(true);
    } catch {
      setExists(false);
      form.setFieldsValue({
        ambienteSri: '1', tipoEmision: '1',
        obligadoContabilidad: false, regimenRimpe: false,
      } as any);
    }
  };

  useEffect(() => { cargar(); }, []);

  const guardar = async () => {
    const values = await form.validateFields();
    setLoading(true);
    try {
      await empresaApi.guardar(values);
      message.success('Empresa guardada correctamente');
      setExists(true);
    } catch (e: any) {
      message.error(e?.response?.data?.message || 'Error al guardar');
    } finally { setLoading(false); }
  };

  return (
    <div>
      <Title level={2}>Configuracion de empresa</Title>
      <Paragraph type="secondary">
        Datos fiscales de la empresa. Esta informacion se usa en facturacion electronica al SRI.
      </Paragraph>

      {!exists && (
        <Alert type="info" message="Configura los datos de la empresa para poder emitir comprobantes"
               style={{ marginBottom: 16 }} showIcon />
      )}

      <Card>
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item name="ruc" label="RUC"
                         rules={[{ required: true }, { pattern: /^\d{13}$/, message: '13 digitos' }]}>
                <Input placeholder="1234567890001" />
              </Form.Item>
            </Col>
            <Col xs={24} md={16}>
              <Form.Item name="razonSocial" label="Razon social" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} md={12}>
              <Form.Item name="nombreComercial" label="Nombre comercial"><Input /></Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item name="direccionMatriz" label="Direccion matriz" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item name="telefono" label="Telefono"><Input /></Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item name="email" label="Email" rules={[{ type: 'email' }]}><Input /></Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item name="sitioWeb" label="Sitio web"><Input /></Form.Item>
            </Col>
          </Row>

          <Title level={5}>Configuracion fiscal</Title>

          <Row gutter={16}>
            <Col xs={24} md={6}>
              <Form.Item name="obligadoContabilidad" label="Obligado a contabilidad" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
            <Col xs={24} md={6}>
              <Form.Item name="regimenRimpe" label="Regimen RIMPE" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
            <Col xs={24} md={6}>
              <Form.Item name="contribuyenteEspecial" label="Contribuyente especial">
                <Input placeholder="Nro. resolucion" />
              </Form.Item>
            </Col>
            <Col xs={24} md={6}>
              <Form.Item name="agenteRetencion" label="Agente de retencion">
                <Input placeholder="Nro. resolucion" />
              </Form.Item>
            </Col>
          </Row>

          <Title level={5}>Ambiente SRI</Title>

          <Row gutter={16}>
            <Col xs={24} md={12}>
              <Form.Item name="ambienteSri" label="Ambiente" rules={[{ required: true }]}>
                <Select options={[
                  { value: '1', label: '1 - Pruebas' },
                  { value: '2', label: '2 - Produccion' },
                ]} />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item name="tipoEmision" label="Tipo de emision" rules={[{ required: true }]}>
                <Select options={[
                  { value: '1', label: '1 - Normal (online)' },
                  { value: '2', label: '2 - Contingencia' },
                ]} />
              </Form.Item>
            </Col>
          </Row>

          <PermissionGate permiso="EMPRESA_CONFIGURAR">
            <Button type="primary" icon={<SaveOutlined />} onClick={guardar} loading={loading} size="large">
              Guardar
            </Button>
          </PermissionGate>
        </Form>
      </Card>
    </div>
  );
};
