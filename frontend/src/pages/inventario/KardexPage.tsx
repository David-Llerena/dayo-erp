import { useState } from 'react';
import {
  Card, Table, Form, DatePicker, Select, Button, message, Tag, Typography, Row, Col, Space, Empty,
} from 'antd';
import { SearchOutlined, FileTextOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { kardexApi } from '../../api/inventario';
import { bodegasApi } from '../../api/configuracion';
import { SelectorProducto } from '../../components/inventario/SelectorProducto';
import type { KardexLinea, Bodega, Page } from '../../types';
import { useEffect } from 'react';
import dayjs from 'dayjs';

const { Title } = Typography;
const { RangePicker } = DatePicker;

const tipoColor = (tipo: string): string => {
  if (tipo === 'INGRESO' || tipo === 'TRANSFERENCIA_IN' || tipo === 'AJUSTE_POS') return 'green';
  if (tipo === 'EGRESO' || tipo === 'TRANSFERENCIA_OUT' || tipo === 'AJUSTE_NEG') return 'red';
  if (tipo === 'TOMA_FISICA') return 'orange';
  return 'default';
};

const tipoLabel = (tipo: string) => tipo.replace(/_/g, ' ');

export const KardexPage = () => {
  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [productoId, setProductoId] = useState<number | undefined>();
  const [bodegaId, setBodegaId] = useState<number | undefined>();
  const [rango, setRango] = useState<any>(null);
  const [data, setData] = useState<Page<KardexLinea>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 50 });
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);

  useEffect(() => { bodegasApi.listar().then(setBodegas); }, []);

  const consultar = async () => {
    if (!productoId) { message.warning('Selecciona un producto'); return; }
    setLoading(true);
    try {
      const desde = rango?.[0] ? rango[0].toISOString() : undefined;
      const hasta = rango?.[1] ? rango[1].toISOString() : undefined;
      setData(await kardexApi.consultar(productoId, bodegaId, desde, hasta, page, 50));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { if (productoId) consultar(); }, [page]);

  const columns: ColumnsType<KardexLinea> = [
    { title: 'Fecha', dataIndex: 'fecha', width: 160,
      render: (v: string) => dayjs(v).format('DD/MM/YYYY HH:mm') },
    { title: 'Tipo', dataIndex: 'tipoMovimiento', width: 160,
      render: (v: string) => <Tag color={tipoColor(v)}>{tipoLabel(v)}</Tag> },
    { title: 'Bodega', dataIndex: 'bodegaNombre', width: 140 },
    { title: 'Cantidad', dataIndex: 'cantidad', width: 110, align: 'right',
      render: (v: number) => (
        <Typography.Text strong style={{ color: v >= 0 ? '#52c41a' : '#ff4d4f' }}>
          {v >= 0 ? '+' : ''}{Number(v).toFixed(2)}
        </Typography.Text>
      )},
    { title: 'Saldo ant.', dataIndex: 'saldoAnterior', width: 100, align: 'right',
      render: (v: number) => Number(v).toFixed(2) },
    { title: 'Saldo nuevo', dataIndex: 'saldoNuevo', width: 110, align: 'right',
      render: (v: number) => <Typography.Text strong>{Number(v).toFixed(2)}</Typography.Text> },
    { title: 'Costo unit.', dataIndex: 'costoUnitario', width: 110, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(4)}` },
    { title: 'Documento', key: 'doc', width: 160,
      render: (_, k) => k.documentoNumero
        ? <span><Tag>{k.documentoTipo}</Tag>{k.documentoNumero}</span>
        : '-' },
    { title: 'Usuario', dataIndex: 'usuario', width: 100 },
    { title: 'Observacion', dataIndex: 'observacion', ellipsis: true },
  ];

  return (
    <div>
      <Title level={2}><FileTextOutlined /> Kardex</Title>

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={12}>
          <Col span={8}>
            <SelectorProducto value={productoId} onChange={setProductoId} placeholder="Buscar producto..." />
          </Col>
          <Col span={6}>
            <Select placeholder="Todas las bodegas" value={bodegaId} onChange={setBodegaId} allowClear style={{ width: '100%' }}
                    options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
          </Col>
          <Col span={7}>
            <RangePicker showTime style={{ width: '100%' }} value={rango} onChange={setRango} />
          </Col>
          <Col span={3}>
            <Button type="primary" icon={<SearchOutlined />} onClick={consultar} block disabled={!productoId}>
              Consultar
            </Button>
          </Col>
        </Row>
      </Card>

      <Card>
        {!productoId ? (
          <Empty description="Selecciona un producto para ver su kardex" />
        ) : (
          <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
                 size="small"
                 pagination={{
                   current: data.number + 1, pageSize: data.size, total: data.totalElements,
                   onChange: (p) => setPage(p - 1), showSizeChanger: false,
                 }} />
        )}
      </Card>
    </div>
  );
};
