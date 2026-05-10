import { useEffect, useState } from 'react';
import {
  Card, Table, Button, message, Tag, Space, Typography, Drawer, Descriptions,
  Tooltip, Select, Alert, Timeline, Row, Col,
} from 'antd';
import {
  EyeOutlined, ReloadOutlined, FileTextOutlined, DownloadOutlined,
  PrinterOutlined, RedoOutlined, FileProtectOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { comprobantesApi } from '../../api/facturacion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { ComprobanteElectronico, RespuestaSri, Page } from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const estadoTag = (e: string) => {
  const map: Record<string, { color: string; label: string }> = {
    BORRADOR:       { color: 'default', label: 'Borrador' },
    GENERADO:       { color: 'blue',    label: 'Generado' },
    FIRMADO:        { color: 'cyan',    label: 'Firmado' },
    ENVIADO:        { color: 'geekblue', label: 'Enviado' },
    RECIBIDO:       { color: 'purple',  label: 'Recibido' },
    AUTORIZADO:     { color: 'green',   label: 'Autorizado' },
    NO_AUTORIZADO:  { color: 'red',     label: 'No autorizado' },
    DEVUELTO:       { color: 'orange',  label: 'Devuelto' },
    ANULADO:        { color: 'red',     label: 'Anulado' },
    ERROR:          { color: 'red',     label: 'Error' },
  };
  const m = map[e] || { color: 'default', label: e };
  return <Tag color={m.color}>{m.label}</Tag>;
};

export const ComprobantesPage = () => {
  const [data, setData] = useState<Page<ComprobanteElectronico>>({
    content: [], totalElements: 0, totalPages: 0, number: 0, size: 20
  });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [filtroEstado, setFiltroEstado] = useState<string | undefined>();
  const [filtroTipo, setFiltroTipo] = useState<string | undefined>();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [compSel, setCompSel] = useState<ComprobanteElectronico | null>(null);
  const [respuestas, setRespuestas] = useState<RespuestaSri[]>([]);

  const cargar = async () => {
    setLoading(true);
    try { setData(await comprobantesApi.buscar(filtroEstado, filtroTipo, undefined, page, 20)); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, [page, filtroEstado, filtroTipo]);

  const verDetalle = async (c: ComprobanteElectronico) => {
    setCompSel(c); setDrawerOpen(true);
    try { setRespuestas(await comprobantesApi.respuestas(c.id)); } catch { setRespuestas([]); }
  };

  const reenviar = async (id: number) => {
    try {
      await comprobantesApi.reenviar(id);
      message.success('Reintento enviado');
      cargar();
      if (compSel) {
        const refresh = await comprobantesApi.obtener(id);
        setCompSel(refresh);
        setRespuestas(await comprobantesApi.respuestas(id));
      }
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<ComprobanteElectronico> = [
    { title: 'Tipo', dataIndex: 'tipoComprobante', width: 130,
      render: (v) => <Tag>{v}</Tag> },
    { title: 'Numero', dataIndex: 'numeroCompleto', width: 150,
      render: (v) => <Text code>{v}</Text> },
    { title: 'Cliente', key: 'r', ellipsis: true,
      render: (_, c) => `${c.identificacionReceptor || '-'} - ${c.razonSocialReceptor || '-'}` },
    { title: 'Doc. origen', dataIndex: 'documentoNumero', width: 110,
      render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
    { title: 'Fecha', dataIndex: 'fechaEmision', width: 110,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Total', dataIndex: 'importeTotal', width: 100, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Amb.', dataIndex: 'ambiente', width: 80,
      render: (v) => <Tag color={v === '2' ? 'green' : 'orange'}>{v === '2' ? 'PROD' : 'PRUEB'}</Tag> },
    { title: 'Estado', dataIndex: 'estado', width: 120, render: estadoTag },
    { title: '', key: 'a', width: 50,
      render: (_, c) => (
        <Tooltip title="Ver"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(c)} /></Tooltip>
      )},
  ];

  return (
    <div>
      <Title level={2}><FileTextOutlined /> Comprobantes electronicos</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Los comprobantes se emiten desde la pantalla de Ventas o de Notas de credito"
             description="Aqui puedes consultar el estado, descargar el XML y RIDE, y reintentar el envio si quedo en error o devuelto." />

      <Card extra={
        <Space>
          <Select placeholder="Tipo" value={filtroTipo} onChange={setFiltroTipo} allowClear style={{ width: 160 }}
                  options={[
                    { value: 'FACTURA',      label: 'Facturas' },
                    { value: 'NOTA_CREDITO', label: 'Notas de credito' },
                    { value: 'NOTA_DEBITO',  label: 'Notas de debito' },
                    { value: 'GUIA_REMISION',label: 'Guias de remision' },
                    { value: 'RETENCION',    label: 'Retenciones' },
                  ]} />
          <Select placeholder="Estado" value={filtroEstado} onChange={setFiltroEstado} allowClear style={{ width: 180 }}
                  options={[
                    { value: 'AUTORIZADO',     label: 'Autorizados' },
                    { value: 'NO_AUTORIZADO',  label: 'No autorizados' },
                    { value: 'DEVUELTO',       label: 'Devueltos' },
                    { value: 'ERROR',          label: 'En error' },
                    { value: 'GENERADO',       label: 'Generados' },
                    { value: 'FIRMADO',        label: 'Firmados' },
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

      <Drawer title={compSel ? `Comprobante ${compSel.numeroCompleto}` : ''}
              open={drawerOpen} onClose={() => setDrawerOpen(false)} width={900}
              extra={compSel && (
                <Space>
                  <Button icon={<DownloadOutlined />} onClick={() => window.open(comprobantesApi.urlXml(compSel.id))}>
                    XML
                  </Button>
                  <Button icon={<PrinterOutlined />} onClick={() => window.open(comprobantesApi.urlRide(compSel.id))}>
                    RIDE
                  </Button>
                  {(compSel.estado === 'ERROR' || compSel.estado === 'DEVUELTO' || compSel.estado === 'NO_AUTORIZADO') && (
                    <PermissionGate permiso="FACTURACION_REENVIAR">
                      <Button type="primary" icon={<RedoOutlined />} onClick={() => reenviar(compSel.id)}>
                        Reintentar
                      </Button>
                    </PermissionGate>
                  )}
                </Space>
              )}>
        {compSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Tipo">{compSel.tipoComprobante}</Descriptions.Item>
              <Descriptions.Item label="Estado">{estadoTag(compSel.estado)}</Descriptions.Item>
              <Descriptions.Item label="Numero">{compSel.numeroCompleto}</Descriptions.Item>
              <Descriptions.Item label="Fecha">{dayjs(compSel.fechaEmision).format('DD/MM/YYYY')}</Descriptions.Item>
              <Descriptions.Item label="Ambiente" span={2}>
                {compSel.ambiente === '2' ? 'PRODUCCION' : 'PRUEBAS'}
                {' · Tipo emision: '}
                {compSel.tipoEmision === '1' ? 'NORMAL' : 'CONTINGENCIA'}
              </Descriptions.Item>
              <Descriptions.Item label="Clave de acceso" span={2}>
                <Text code style={{ fontSize: 11, wordBreak: 'break-all' }}>{compSel.claveAcceso}</Text>
              </Descriptions.Item>
              {compSel.numeroAutorizacion && (
                <Descriptions.Item label="No. autorizacion" span={2}>
                  <Text code style={{ fontSize: 11, wordBreak: 'break-all' }}>{compSel.numeroAutorizacion}</Text>
                </Descriptions.Item>
              )}
              {compSel.fechaAutorizacion && (
                <Descriptions.Item label="Autorizado en" span={2}>
                  {dayjs(compSel.fechaAutorizacion).format('DD/MM/YYYY HH:mm:ss')}
                </Descriptions.Item>
              )}
              <Descriptions.Item label="Receptor" span={2}>
                {compSel.identificacionReceptor} - {compSel.razonSocialReceptor}
              </Descriptions.Item>
              {compSel.emailReceptor && (
                <Descriptions.Item label="Email">{compSel.emailReceptor}</Descriptions.Item>
              )}
              <Descriptions.Item label="Doc. origen">
                <Text code>{compSel.documentoTipo} {compSel.documentoNumero}</Text>
              </Descriptions.Item>
            </Descriptions>

            <Row gutter={16} style={{ marginBottom: 16 }}>
              <Col span={6}>
                <Card size="small" bordered>
                  <Text type="secondary" style={{ fontSize: 11 }}>Subtotal sin imp.</Text>
                  <div style={{ fontSize: 16, fontWeight: 600 }}>${Number(compSel.totalSinImpuestos).toFixed(2)}</div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small" bordered>
                  <Text type="secondary" style={{ fontSize: 11 }}>Descuento</Text>
                  <div style={{ fontSize: 16, fontWeight: 600 }}>${Number(compSel.totalDescuento).toFixed(2)}</div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small" bordered>
                  <Text type="secondary" style={{ fontSize: 11 }}>IVA</Text>
                  <div style={{ fontSize: 16, fontWeight: 600 }}>${Number(compSel.valorIva).toFixed(2)}</div>
                </Card>
              </Col>
              <Col span={6}>
                <Card size="small" bordered style={{ background: '#f0f7ff' }}>
                  <Text type="secondary" style={{ fontSize: 11 }}>TOTAL</Text>
                  <div style={{ fontSize: 18, fontWeight: 700, color: '#1677ff' }}>
                    ${Number(compSel.importeTotal).toFixed(2)}
                  </div>
                </Card>
              </Col>
            </Row>

            {compSel.motivoRechazo && (
              <Alert type="error" showIcon message="Motivo del rechazo" description={compSel.motivoRechazo}
                     style={{ marginBottom: 16 }} />
            )}

            <Title level={5}>Historial de respuestas SRI</Title>
            {respuestas.length === 0 ? (
              <Paragraph type="secondary">Aun no hay respuestas registradas</Paragraph>
            ) : (
              <Timeline items={respuestas.map(r => ({
                color: r.estadoRespuesta === 'AUTORIZADO' || r.estadoRespuesta === 'RECIBIDA' ? 'green' :
                       r.estadoRespuesta?.includes('ERROR') ? 'red' : 'blue',
                children: (
                  <div>
                    <Space>
                      <Tag>{r.operacion}</Tag>
                      <Text strong>{r.estadoRespuesta}</Text>
                      <Text type="secondary">{dayjs(r.fecha).format('DD/MM/YYYY HH:mm:ss')}</Text>
                    </Space>
                    <Paragraph style={{ marginTop: 4, marginBottom: 0 }}>{r.mensaje}</Paragraph>
                  </div>
                )
              }))} />
            )}
          </>
        )}
      </Drawer>
    </div>
  );
};
