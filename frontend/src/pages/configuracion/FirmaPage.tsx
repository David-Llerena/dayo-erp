import { useEffect, useState } from 'react';
import {
  Card, Button, Modal, Form, Input, Upload, message, Tag, Typography, Descriptions, Alert, Space,
} from 'antd';
import { UploadOutlined, FileProtectOutlined, ReloadOutlined } from '@ant-design/icons';
import type { UploadFile } from 'antd/es/upload/interface';
import { firmaApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { InfoFirma } from '../../types';

const { Title, Text } = Typography;

export const FirmaPage = () => {
  const [info, setInfo] = useState<InfoFirma | null>(null);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [archivo, setArchivo] = useState<UploadFile | null>(null);
  const [form] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    setInfo(await firmaApi.obtenerInfo());
    setLoading(false);
  };

  useEffect(() => { cargar(); }, []);

  const subir = async () => {
    const values = await form.validateFields();
    if (!archivo?.originFileObj) { message.error('Selecciona un archivo .p12'); return; }
    setLoading(true);
    try {
      await firmaApi.subir(archivo.originFileObj as File, values.password);
      message.success('Firma cargada exitosamente');
      setOpen(false); form.resetFields(); setArchivo(null); cargar();
    } catch (e: any) {
      message.error(e?.response?.data?.message || 'No se pudo cargar la firma');
    } finally { setLoading(false); }
  };

  const fmt = (s?: string) => s ? new Date(s).toLocaleString() : '-';

  const renderEstado = () => {
    if (!info) return null;
    if (info.caducada) return <Alert type="error" showIcon
      message="La firma electronica esta caducada. Carga una nueva para poder facturar." />;
    if (info.caducaPronto) return <Alert type="warning" showIcon
      message={`La firma caduca en ${info.diasParaCaducar} dia(s). Renuevala pronto.`} />;
    return <Alert type="success" showIcon
      message={`Firma activa. Caduca en ${info.diasParaCaducar} dias.`} />;
  };

  return (
    <div>
      <Title level={2}><FileProtectOutlined /> Firma electronica</Title>
      <Text type="secondary">
        Certificado digital (.p12) emitido por una entidad autorizada (BCE, Security Data, ANF, etc.)
        utilizado para firmar comprobantes electronicos.
      </Text>

      <Card style={{ marginTop: 16 }} extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="FIRMA_GESTIONAR">
            <Button type="primary" icon={<UploadOutlined />} onClick={() => setOpen(true)}>
              {info ? 'Reemplazar firma' : 'Cargar firma'}
            </Button>
          </PermissionGate>
        </Space>
      } loading={loading}>
        {!info ? (
          <Alert type="info" showIcon message="No hay firma electronica configurada"
                 description="Carga el archivo .p12 para poder emitir comprobantes electronicos al SRI." />
        ) : (
          <>
            <div style={{ marginBottom: 16 }}>{renderEstado()}</div>
            <Descriptions bordered column={1} size="small">
              <Descriptions.Item label="Firmante">{info.nombreFirmante}</Descriptions.Item>
              <Descriptions.Item label="Cedula">{info.cedulaFirmante || '-'}</Descriptions.Item>
              <Descriptions.Item label="Emisor">{info.emisor || '-'}</Descriptions.Item>
              <Descriptions.Item label="Emision">{fmt(info.fechaEmision)}</Descriptions.Item>
              <Descriptions.Item label="Caducidad">
                {fmt(info.fechaCaducidad)} {info.caducada
                  ? <Tag color="red">Caducada</Tag>
                  : info.caducaPronto ? <Tag color="orange">Caduca pronto</Tag>
                  : <Tag color="green">Vigente</Tag>}
              </Descriptions.Item>
              <Descriptions.Item label="Estado">
                {info.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag>}
              </Descriptions.Item>
            </Descriptions>
          </>
        )}
      </Card>

      <Modal title="Cargar firma electronica" open={open}
             onOk={subir} onCancel={() => { setOpen(false); setArchivo(null); form.resetFields(); }}
             okText="Cargar" confirmLoading={loading}>
        <Alert type="info" showIcon style={{ marginBottom: 16 }}
               message="El archivo .p12 y el password seran cifrados antes de almacenarse." />
        <Form form={form} layout="vertical">
          <Form.Item label="Archivo .p12" required>
            <Upload
              accept=".p12,.pfx" maxCount={1} beforeUpload={() => false}
              onChange={(info) => setArchivo(info.fileList[0] || null)}
              fileList={archivo ? [archivo] : []}
              onRemove={() => setArchivo(null)}>
              <Button icon={<UploadOutlined />}>Seleccionar archivo</Button>
            </Upload>
          </Form.Item>
          <Form.Item name="password" label="Password del certificado"
                     rules={[{ required: true, min: 1 }]}>
            <Input.Password autoComplete="new-password" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
