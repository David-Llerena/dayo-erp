import { useEffect, useState } from 'react';
import {
  Card, Table, Button, message, Tag, Space, Typography, Drawer, Descriptions,
  Tooltip, Select, Alert,
} from 'antd';
import { EyeOutlined, ReloadOutlined, RedoOutlined, NotificationOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { webhooksApi } from '../../api/pagos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { WebhookPago, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const estadoTag = (e: string) => {
  const map: Record<string, { c: string; l: string }> = {
    PENDIENTE:      { c: 'blue',    l: 'Pendiente' },
    PROCESADO:      { c: 'green',   l: 'Procesado' },
    ERROR:          { c: 'red',     l: 'Error' },
    IGNORADO:       { c: 'default', l: 'Ignorado' },
    FIRMA_INVALIDA: { c: 'red',     l: 'Firma invalida' },
  };
  const m = map[e] || { c: 'default', l: e };
  return <Tag color={m.c}>{m.l}</Tag>;
};

export const WebhooksPage = () => {
  const [data, setData] = useState<Page<WebhookPago>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20
  });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroProveedor, setFiltroProveedor] = useState<string | undefined>();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [webhookSel, setWebhookSel] = useState<WebhookPago | null>(null);

  const cargar = async () => {
    setLoading(true);
    try { setData(await webhooksApi.listar(filtroEstado, filtroProveedor, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroEstado, filtroProveedor]);

  const reintentar = async (id: number) => {
    try {
      await webhooksApi.reintentar(id);
      message.success('Webhook reintentado');
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<WebhookPago> = [
    { title: 'Recibido', dataIndex: 'fechaRecepcion', width: 150,
      render: (v) => dayjs(v).format('DD/MM/YYYY HH:mm:ss') },
    { title: 'Proveedor', dataIndex: 'proveedor', width: 120, render: (v) => <Tag>{v}</Tag> },
    { title: 'Evento', dataIndex: 'eventoTipo', width: 160,
      render: (v) => v ? <Text code style={{ fontSize: 11 }}>{v}</Text> : '-' },
    { title: 'Tx', dataIndex: 'transaccionId', width: 80,
      render: (v) => v || '-' },
    { title: 'Firma', dataIndex: 'firmaValida', width: 90,
      render: (v) => v ? <Tag color="green">OK</Tag> : <Tag color="red">Invalida</Tag> },
    { title: 'IP', dataIndex: 'ipOrigen', width: 130,
      render: (v) => v ? <Text code style={{ fontSize: 11 }}>{v}</Text> : '-' },
    { title: 'Intentos', dataIndex: 'intentos', width: 80, align: 'center' },
    { title: 'Estado', dataIndex: 'estadoProcesamiento', width: 130, render: estadoTag },
    { title: '', key: 'a', width: 100,
      render: (_, w) => (
        <Space>
          <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />}
                                         onClick={() => { setWebhookSel(w); setDrawerOpen(true); }} /></Tooltip>
          {(w.estadoProcesamiento === 'ERROR' || w.estadoProcesamiento === 'IGNORADO' ||
            w.estadoProcesamiento === 'FIRMA_INVALIDA') && (
            <PermissionGate permiso="PAGOS_CONCILIAR">
              <Tooltip title="Reintentar">
                <Button size="small" icon={<RedoOutlined />} onClick={() => reintentar(w.id)} />
              </Tooltip>
            </PermissionGate>
          )}
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}><NotificationOutlined /> Webhooks de pasarelas</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Eventos recibidos de las pasarelas"
             description="Cada notificacion que envia una pasarela queda registrada aqui (procesada o no), incluyendo eventos con firma invalida o transacciones desconocidas. Util para auditoria y depuracion." />

      <Card extra={
        <Space>
          <Select placeholder="Proveedor" value={filtroProveedor} onChange={setFiltroProveedor}
                  allowClear style={{ width: 160 }}
                  options={[
                    { value: 'PAYPHONE', label: 'PayPhone' },
                    { value: 'DATAFAST', label: 'Datafast' },
                    { value: 'KUSHKI',   label: 'Kushki' },
                    { value: 'MANUAL',   label: 'Manual' },
                  ]} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado}
                  allowClear style={{ width: 160 }}
                  options={[
                    { value: 'PROCESADO',      label: 'Procesados' },
                    { value: 'PENDIENTE',      label: 'Pendientes' },
                    { value: 'ERROR',          label: 'Con error' },
                    { value: 'FIRMA_INVALIDA', label: 'Firma invalida' },
                    { value: 'IGNORADO',       label: 'Ignorados' },
                  ]} />
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      <Drawer title={webhookSel ? `Webhook #${webhookSel.id}` : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={700}>
        {webhookSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Proveedor">{webhookSel.proveedor}</Descriptions.Item>
              <Descriptions.Item label="Estado">{estadoTag(webhookSel.estadoProcesamiento)}</Descriptions.Item>
              <Descriptions.Item label="Evento">{webhookSel.eventoTipo || '-'}</Descriptions.Item>
              <Descriptions.Item label="Firma">
                {webhookSel.firmaValida ? <Tag color="green">Valida</Tag> : <Tag color="red">Invalida</Tag>}
              </Descriptions.Item>
              <Descriptions.Item label="Transaccion">{webhookSel.transaccionId || '-'}</Descriptions.Item>
              <Descriptions.Item label="Pasarela">{webhookSel.pasarelaId || '-'}</Descriptions.Item>
              <Descriptions.Item label="IP origen">{webhookSel.ipOrigen || '-'}</Descriptions.Item>
              <Descriptions.Item label="Intentos">{webhookSel.intentos}</Descriptions.Item>
              <Descriptions.Item label="Recibido" span={2}>
                {dayjs(webhookSel.fechaRecepcion).format('DD/MM/YYYY HH:mm:ss')}
              </Descriptions.Item>
              {webhookSel.fechaProcesamiento && (
                <Descriptions.Item label="Procesado" span={2}>
                  {dayjs(webhookSel.fechaProcesamiento).format('DD/MM/YYYY HH:mm:ss')}
                </Descriptions.Item>
              )}
              {webhookSel.mensajeProcesamiento && (
                <Descriptions.Item label="Mensaje" span={2}>
                  {webhookSel.mensajeProcesamiento}
                </Descriptions.Item>
              )}
            </Descriptions>
          </>
        )}
      </Drawer>
    </div>
  );
};
