import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, message, Tag, Space, Typography, Tooltip, Drawer, Descriptions,
} from 'antd';
import { PlusOutlined, EditOutlined, ReloadOutlined, HistoryOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { secuencialesApi, catalogosApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Secuencial, CatalogoItem } from '../../types';

const { Title, Text } = Typography;

const ambienteLabel = (a: string) => a === '2'
  ? <Tag color="red">Produccion</Tag>
  : <Tag color="orange">Pruebas</Tag>;

export const SecuencialesPage = () => {
  const [data, setData] = useState<Secuencial[]>([]);
  const [tiposComp, setTiposComp] = useState<CatalogoItem[]>([]);
  const [loading, setLoading] = useState(false);

  const [openCrear, setOpenCrear] = useState(false);
  const [formCrear] = Form.useForm();

  const [openAjuste, setOpenAjuste] = useState(false);
  const [secuencialAjuste, setSecuencialAjuste] = useState<Secuencial | null>(null);
  const [formAjuste] = Form.useForm();

  const [openHistorial, setOpenHistorial] = useState(false);
  const [historial, setHistorial] = useState<any[]>([]);
  const [historialDeId, setHistorialDeId] = useState<number | null>(null);

  const cargar = async () => {
    setLoading(true);
    try {
      const [secs, tcs] = await Promise.all([secuencialesApi.listar(), catalogosApi.tiposComprobante()]);
      setData(secs); setTiposComp(tcs);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, []);

  const tipoCompNombre = (cod: string) => {
    const t = tiposComp.find(x => x.codigo === cod);
    return t ? `${t.codigo} - ${t.nombre}` : cod;
  };

  const guardarCrear = async () => {
    const values = await formCrear.validateFields();
    try {
      await secuencialesApi.crear(values);
      message.success('Secuencial creado');
      setOpenCrear(false); formCrear.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const abrirAjuste = (s: Secuencial) => {
    setSecuencialAjuste(s); setOpenAjuste(true);
    formAjuste.setFieldsValue({ nuevaSecuencia: s.secuenciaActual, motivo: '' });
  };
  const guardarAjuste = async () => {
    const values = await formAjuste.validateFields();
    if (!secuencialAjuste) return;
    try {
      await secuencialesApi.ajustar(secuencialAjuste.id, values);
      message.success('Secuencial ajustado');
      setOpenAjuste(false); formAjuste.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const verHistorial = async (s: Secuencial) => {
    try {
      setHistorialDeId(s.id);
      const h = await secuencialesApi.historial(s.id);
      setHistorial(h);
      setOpenHistorial(true);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<Secuencial> = [
    { title: 'Tipo comprobante', key: 'tc', render: (_, s) => tipoCompNombre(s.tipoComprobante) },
    { title: 'Estab.', dataIndex: 'establecimiento', width: 80, render: (v) => <Text code>{v}</Text> },
    { title: 'Pto. emi.', dataIndex: 'puntoEmision', width: 90, render: (v) => <Text code>{v}</Text> },
    { title: 'Ambiente', key: 'amb', width: 110, render: (_, s) => ambienteLabel(s.ambiente) },
    { title: 'Secuencia actual', dataIndex: 'secuenciaActual', width: 140 },
    { title: 'Siguiente', dataIndex: 'siguienteNumero', width: 200,
      render: (v: string) => <Text strong code>{v}</Text> },
    { title: 'Acciones', key: 'acc', width: 130,
      render: (_, s) => (
        <Space>
          <Tooltip title="Historial"><Button size="small" icon={<HistoryOutlined />} onClick={() => verHistorial(s)} /></Tooltip>
          <PermissionGate permiso="SECUENCIAL_GESTIONAR">
            <Tooltip title="Ajustar (sensible)">
              <Button size="small" icon={<EditOutlined />} onClick={() => abrirAjuste(s)} danger />
            </Tooltip>
          </PermissionGate>
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}>Secuenciales SRI</Title>
      <Text type="secondary">
        Numeros secuenciales por tipo de comprobante, establecimiento y punto de emision.
        Cualquier ajuste manual queda auditado.
      </Text>

      <Card style={{ marginTop: 16 }} extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="SECUENCIAL_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpenCrear(true)}>Nuevo secuencial</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={{ pageSize: 10 }} />
      </Card>

      {/* Crear */}
      <Modal title="Nuevo secuencial" open={openCrear} onOk={guardarCrear}
             onCancel={() => setOpenCrear(false)} destroyOnClose>
        <Form form={formCrear} layout="vertical">
          <Form.Item name="tipoComprobante" label="Tipo de comprobante" rules={[{ required: true }]}>
            <Select options={tiposComp.map(t => ({ value: t.codigo, label: `${t.codigo} - ${t.nombre}` }))} />
          </Form.Item>
          <Form.Item name="establecimiento" label="Establecimiento (3 digitos)"
                     rules={[{ required: true, pattern: /^\d{3}$/ }]}>
            <Input placeholder="001" maxLength={3} />
          </Form.Item>
          <Form.Item name="puntoEmision" label="Punto de emision (3 digitos)"
                     rules={[{ required: true, pattern: /^\d{3}$/ }]}>
            <Input placeholder="001" maxLength={3} />
          </Form.Item>
          <Form.Item name="ambiente" label="Ambiente" rules={[{ required: true }]}>
            <Select options={[
              { value: '1', label: '1 - Pruebas' },
              { value: '2', label: '2 - Produccion' },
            ]} />
          </Form.Item>
          <Form.Item name="secuenciaInicial" label="Secuencia inicial" rules={[{ required: true }]}>
            <InputNumber min={0} style={{ width: '100%' }} placeholder="0" />
          </Form.Item>
        </Form>
      </Modal>

      {/* Ajustar */}
      <Modal title="Ajustar secuencial" open={openAjuste} onOk={guardarAjuste}
             onCancel={() => setOpenAjuste(false)} destroyOnClose okButtonProps={{ danger: true }}>
        {secuencialAjuste && (
          <p>
            <Text type="warning">ATENCION:</Text> esta accion modifica el numero de comprobante y queda auditada.
            No se permite reducir el secuencial.
          </p>
        )}
        <Form form={formAjuste} layout="vertical">
          <Form.Item name="nuevaSecuencia" label="Nueva secuencia" rules={[{ required: true }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="motivo" label="Motivo del ajuste" rules={[{ required: true, min: 5 }]}>
            <Input.TextArea rows={3} placeholder="Explica por que se ajusta" />
          </Form.Item>
        </Form>
      </Modal>

      {/* Historial */}
      <Drawer title={`Historial de cambios del secuencial #${historialDeId}`} open={openHistorial}
              onClose={() => setOpenHistorial(false)} width={600}>
        {historial.length === 0 ? <p>Sin cambios manuales registrados.</p> : (
          historial.map((h, i) => (
            <Card key={i} size="small" style={{ marginBottom: 12 }}>
              <Descriptions size="small" column={1}>
                <Descriptions.Item label="Fecha">{new Date(h.fecha).toLocaleString()}</Descriptions.Item>
                <Descriptions.Item label="Usuario">{h.usuario}</Descriptions.Item>
                <Descriptions.Item label="Cambio">{h.secuenciaAnterior} → {h.secuenciaNueva}</Descriptions.Item>
                <Descriptions.Item label="Motivo">{h.motivo}</Descriptions.Item>
              </Descriptions>
            </Card>
          ))
        )}
      </Drawer>
    </div>
  );
};
