import { useEffect, useState } from 'react';
import {
  Card, Table, Select, Input, Switch, message, Tag, Space, Typography, Statistic, Row, Col, Button, Alert,
} from 'antd';
import { SearchOutlined, ReloadOutlined, WarningOutlined, DatabaseOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { stockApi } from '../../api/inventario';
import { sucursalesApi, bodegasApi } from '../../api/configuracion';
import type { StockDetalle, Bodega } from '../../types';

const { Title, Text } = Typography;

export const StockPage = () => {
  const [bodegas, setBodegas] = useState<Bodega[]>([]);
  const [bodegaId, setBodegaId] = useState<number | undefined>();
  const [data, setData] = useState<StockDetalle[]>([]);
  const [loading, setLoading] = useState(false);
  const [soloConStock, setSoloConStock] = useState(true);
  const [soloBajo, setSoloBajo] = useState(false);
  const [busqueda, setBusqueda] = useState('');

  useEffect(() => {
    bodegasApi.listar().then(bs => {
      setBodegas(bs);
      if (bs.length > 0) setBodegaId(bs[0].id);
    });
  }, []);

  const cargar = async () => {
    if (!bodegaId) return;
    setLoading(true);
    try {
      const d = soloBajo
        ? await stockApi.stockBajo(bodegaId)
        : await stockApi.porBodega(bodegaId, soloConStock);
      setData(d);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargar(); }, [bodegaId, soloConStock, soloBajo]);

  const filtrados = data.filter(s => !busqueda
    || s.productoCodigo.toLowerCase().includes(busqueda.toLowerCase())
    || s.productoNombre.toLowerCase().includes(busqueda.toLowerCase()));

  const totalProductos = filtrados.length;
  const totalUnidades = filtrados.reduce((acc, s) => acc + Number(s.cantidad), 0);
  const valorTotal = filtrados.reduce((acc, s) => acc + Number(s.valorTotal), 0);
  const conStockBajo = filtrados.filter(s => s.stockBajo).length;

  const columns: ColumnsType<StockDetalle> = [
    { title: 'Codigo', dataIndex: 'productoCodigo', width: 110, render: (v) => <Text code>{v}</Text> },
    { title: 'Producto', dataIndex: 'productoNombre' },
    { title: 'Cantidad', dataIndex: 'cantidad', width: 110, align: 'right',
      render: (v: number, s) => (
        <Space>
          <Text strong style={{ color: v <= 0 ? '#ff4d4f' : undefined }}>{Number(v).toFixed(s.cantidad % 1 === 0 ? 0 : 2)}</Text>
          {s.stockBajo && <WarningOutlined style={{ color: '#faad14' }} title="Stock bajo" />}
        </Space>
      )},
    { title: 'Costo prom.', dataIndex: 'costoPromedio', width: 120, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(4)}` },
    { title: 'Valor total', dataIndex: 'valorTotal', width: 130, align: 'right',
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Min', dataIndex: 'stockMinimo', width: 80, align: 'right',
      render: (v: number) => v > 0 ? Number(v).toFixed(0) : '-' },
    { title: 'Max', dataIndex: 'stockMaximo', width: 80, align: 'right',
      render: (v: number) => v > 0 ? Number(v).toFixed(0) : '-' },
  ];

  return (
    <div>
      <Title level={2}><DatabaseOutlined /> Stock</Title>

      {bodegas.length === 0 && (
        <Alert type="warning" showIcon message="No hay bodegas configuradas. Crea al menos una en Configuracion → Bodegas." />
      )}

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={16}>
          <Col span={6}>
            <Statistic title="Productos" value={totalProductos} />
          </Col>
          <Col span={6}>
            <Statistic title="Unidades totales" value={totalUnidades} precision={2} />
          </Col>
          <Col span={6}>
            <Statistic title="Valor inventario" value={valorTotal} precision={2} prefix="$" />
          </Col>
          <Col span={6}>
            <Statistic title="Con stock bajo" value={conStockBajo}
                        valueStyle={{ color: conStockBajo > 0 ? '#faad14' : undefined }} />
          </Col>
        </Row>
      </Card>

      <Card extra={<Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>}>
        <Row gutter={12} style={{ marginBottom: 16 }}>
          <Col span={8}>
            <Select placeholder="Bodega" value={bodegaId} onChange={setBodegaId} style={{ width: '100%' }}
                    options={bodegas.map(b => ({ value: b.id, label: `${b.codigo} - ${b.nombre}` }))} />
          </Col>
          <Col span={8}>
            <Input placeholder="Buscar por codigo o nombre" value={busqueda}
                   onChange={(e) => setBusqueda(e.target.value)} prefix={<SearchOutlined />} allowClear />
          </Col>
          <Col span={4}>
            <Space>
              <Switch checked={soloConStock} onChange={setSoloConStock} disabled={soloBajo} />
              <Text>Solo con stock</Text>
            </Space>
          </Col>
          <Col span={4}>
            <Space>
              <Switch checked={soloBajo} onChange={setSoloBajo} />
              <Text>Solo stock bajo</Text>
            </Space>
          </Col>
        </Row>

        <Table rowKey={(s) => `${s.productoId}-${s.bodegaId}`}
               columns={columns} dataSource={filtrados} loading={loading}
               pagination={{ pageSize: 25 }} size="small" />
      </Card>
    </div>
  );
};
