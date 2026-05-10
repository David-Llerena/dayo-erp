import { useEffect, useState } from 'react';
import {
  Card, Button, Modal, Form, Input, Upload, message, Tag, Space, Typography,
  Descriptions, Empty, Alert, Popconfirm,
} from 'antd';
import {
  UploadOutlined, DeleteOutlined, FileProtectOutlined, ReloadOutlined,
} from '@ant-design/icons';
import { certificadoApi } from '../../api/facturacion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { CertificadoInfo } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

export const CertificadoPage = () => {
  const [cert, setCert] = useState<CertificadoInfo | null>(null);
  const [loading, setLoading] = useState(false);
  const [openCargar, setOpenCargar] = useState(false);
  const [archivo, setArchivo] = useState<File | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setCert(await certificadoApi.obtener()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const subir = async () => {
    if (!archivo) { message.error('Selecciona un archivo .p12'); return; }
    const v = await form.validateFields();
    setLoading(true);
    try {
      await certificadoApi.cargar(archivo, v.password);
      message.success('Certificado cargado');
      setOpenCargar(false); form.resetFields(); setArchivo(null);
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  const eliminar = async () => {
    try {
      await certificadoApi.eliminar();
      message.success('Certificado eliminado');
      setCert(null);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  return (
    <div>
      <Title level={2}><FileProtectOutlined /> Certificado digital</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Acerca del certificado digital"
             description={
               <div>
                 Para emitir comprobantes electronicos validos en el SRI necesitas un certificado digital
                 de firma electronica con archivo .p12 o .pfx, emitido por una entidad certificadora
                 acreditada en Ecuador (BCE, Security Data, ANF, etc.).
                 <br /><br />
                 <Text strong>Nota:</Text> mientras el sistema este en modo simulacion (parametro
                 <Text code>sri.modo_simulacion=true</Text>), no se hacen llamadas reales al SRI y no
                 es necesario tener un certificado cargado. Cuando estes listo para produccion, carga el .p12
                 y cambia el parametro a <Text code>false</Text>.
               </div>
             } />

      <Card title="Estado del certificado"
            extra={
              <Space>
                <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
                <PermissionGate permiso="CERTIFICADO_GESTIONAR">
                  <Button type="primary" icon={<UploadOutlined />} onClick={() => setOpenCargar(true)}>
                    {cert ? 'Reemplazar' : 'Cargar certificado'}
                  </Button>
                </PermissionGate>
              </Space>
            } loading={loading}>
        {!cert ? (
          <Empty description="No hay certificado cargado">
            <PermissionGate permiso="CERTIFICADO_GESTIONAR">
              <Button type="primary" icon={<UploadOutlined />} onClick={() => setOpenCargar(true)}>
                Cargar certificado .p12
              </Button>
            </PermissionGate>
          </Empty>
        ) : (
          <>
            {cert.expirado && (
              <Alert type="error" showIcon message="Certificado expirado"
                     description={`El certificado vencio el ${dayjs(cert.fechaExpiracion).format('DD/MM/YYYY')}. Solicita uno nuevo y cargalo.`}
                     style={{ marginBottom: 16 }} />
            )}
            {!cert.expirado && cert.diasParaVencer < 30 && (
              <Alert type="warning" showIcon
                     message={`El certificado vence en ${cert.diasParaVencer} dias`}
                     description="Renueva tu certificado pronto para evitar interrupciones."
                     style={{ marginBottom: 16 }} />
            )}

            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="Archivo" span={2}><Text code>{cert.nombreArchivo}</Text></Descriptions.Item>
              <Descriptions.Item label="Razon social" span={2}>{cert.razonSocial}</Descriptions.Item>
              <Descriptions.Item label="Serial">
                <Text code style={{ fontSize: 11 }}>{cert.serial}</Text>
              </Descriptions.Item>
              <Descriptions.Item label="Estado">
                <Tag color={cert.activo && !cert.expirado ? 'green' : 'red'}>
                  {cert.expirado ? 'EXPIRADO' : cert.activo ? 'ACTIVO' : 'INACTIVO'}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="Emision">{dayjs(cert.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Expiracion">
                {dayjs(cert.fechaExpiracion).format('DD/MM/YYYY')}
                {!cert.expirado && (
                  <Text type={cert.diasParaVencer < 30 ? 'warning' : 'secondary'} style={{ marginLeft: 8 }}>
                    ({cert.diasParaVencer} dias)
                  </Text>
                )}
              </Descriptions.Item>
            </Descriptions>

            <PermissionGate permiso="CERTIFICADO_GESTIONAR">
              <div style={{ marginTop: 16 }}>
                <Popconfirm title="Eliminar certificado?"
                             description="Sin certificado no se podran firmar comprobantes en modo real."
                             onConfirm={eliminar} okText="Eliminar" cancelText="No"
                             okButtonProps={{ danger: true }}>
                  <Button danger icon={<DeleteOutlined />}>Eliminar certificado</Button>
                </Popconfirm>
              </div>
            </PermissionGate>
          </>
        )}
      </Card>

      <Modal title="Cargar certificado digital" open={openCargar} onOk={subir}
             onCancel={() => { setOpenCargar(false); form.resetFields(); setArchivo(null); }}
             destroyOnClose okText="Cargar" confirmLoading={loading}>
        <Alert type="warning" showIcon style={{ marginBottom: 16 }}
               message="Seguridad"
               description="La password del certificado se almacena cifrada. El archivo .p12 nunca sale del servidor." />

        <Form form={form} layout="vertical">
          <Form.Item label="Archivo .p12 o .pfx" required>
            <Upload accept=".p12,.pfx" maxCount={1} beforeUpload={(file) => {
              setArchivo(file);
              return false;
            }} onRemove={() => setArchivo(null)}>
              <Button icon={<UploadOutlined />}>Seleccionar archivo</Button>
            </Upload>
          </Form.Item>
          <Form.Item name="password" label="Password del certificado"
                     rules={[{ required: true, message: 'Requerido' }]}>
            <Input.Password placeholder="La password con la que se exporto el .p12" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
