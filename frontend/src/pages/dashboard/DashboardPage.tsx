import { useEffect, useState } from 'react';
import {
  Card, Row, Col, Statistic, Typography, Space, Button, Spin, Tag, Tooltip,
  Table, message, Empty,
} from 'antd';
import {
  DashboardOutlined, ReloadOutlined, ArrowUpOutlined, ArrowDownOutlined,
  ShoppingCartOutlined, BankOutlined, WarningOutlined, RiseOutlined,
  CalendarOutlined, DollarOutlined,
} from '@ant-design/icons';
import { dashboardApi } from '../../api/reportes';
import type { DashboardCompleto } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;
const fmt = (v: number) => `$${Number(v || 0).toFixed(2)}`;

// Mini gráfico de barras hecho con divs
const MiniBars = ({ data, height = 120 }: { data: { fecha: string; monto: number }[]; height?: number }) => {
  if (data.length === 0) return <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="Sin datos" />;
  const max = Math.max(...data.map(d => d.monto), 1);
  return (
    <div style={{ display: 'flex', alignItems: 'flex-end', gap: 2, height, padding: '8px 0' }}>
      {data.map((d, i) => {
        const h = (d.monto / max) * (height - 30);
        return (
          <Tooltip key={i} title={`${dayjs(d.fecha).format('DD/MM')}: ${fmt(d.monto)}`}>
            <div style={{
              flex: 1,
              height: h || 2,
              minHeight: 2,
              background: 'linear-gradient(180deg, #1677ff 0%, #69b1ff 100%)',
              borderRadius: '2px 2px 0 0',
              cursor: 'pointer',
              transition: 'opacity 0.2s',
            }} />
          </Tooltip>
        );
      })}
    </div>
  );
};

export const DashboardPage = () => {
  const [data, setData] = useState<DashboardCompleto | null>(null);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try { setData(await dashboardApi.obtener()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  if (!data) return <Spin size="large" style={{ display: 'block', margin: 80 }} />;

  const k = data.kpis;
  const variacionPositiva = k.variacionMesPct >= 0;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={2} style={{ margin: 0 }}><DashboardOutlined /> Dashboard</Title>
        <Space>
          <Text type="secondary">Actualizado: {dayjs().format('DD/MM/YYYY HH:mm')}</Text>
          <Button icon={<ReloadOutlined />} onClick={cargar} loading={loading}>Actualizar</Button>
        </Space>
      </div>

      {/* KPIs principales */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Ventas hoy" value={k.ventasHoy} precision={2} prefix="$"
                        valueStyle={{ color: '#1677ff' }}
                        suffix={<Text type="secondary" style={{ fontSize: 14 }}>
                          ({k.cantidadVentasHoy} {k.cantidadVentasHoy === 1 ? 'venta' : 'ventas'})
                        </Text>} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Ventas del mes" value={k.ventasMes} precision={2} prefix="$"
                        valueStyle={{ color: '#1677ff' }} />
            <div style={{ marginTop: 8 }}>
              <Tag color={variacionPositiva ? 'green' : 'red'}>
                {variacionPositiva ? <ArrowUpOutlined /> : <ArrowDownOutlined />}
                {' '}{Math.abs(k.variacionMesPct).toFixed(1)}% vs mes anterior
              </Tag>
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Utilidad estimada del mes" value={k.utilidadMes} precision={2} prefix="$"
                        valueStyle={{ color: k.utilidadMes >= 0 ? '#52c41a' : '#ff4d4f' }}
                        />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Cuentas por cobrar" value={k.cxcTotal} precision={2} prefix="$"
                        valueStyle={{ color: '#fa8c16' }} />
            {k.cxcVencidas > 0 && (
              <Tag color="red" style={{ marginTop: 8 }}>
                <WarningOutlined /> {fmt(k.cxcVencidas)} vencidas
              </Tag>
            )}
          </Card>
        </Col>
      </Row>

      {/* Segunda fila */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Cuentas por pagar" value={k.cxpTotal} precision={2} prefix="$"
                        valueStyle={{ color: '#fa541c' }} />
            {k.cxpVencidas > 0 && (
              <Tag color="red" style={{ marginTop: 8 }}>
                <WarningOutlined /> {fmt(k.cxpVencidas)} vencidas
              </Tag>
            )}
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Valor en inventario" value={k.valorInventario} precision={2} prefix="$"
                        valueStyle={{ color: '#722ed1' }}
                        />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Saldo en bancos" value={k.saldoBancos} precision={2} prefix="$"
                        valueStyle={{ color: '#52c41a' }}
                        suffix={<Text type="secondary" style={{ fontSize: 14 }}>
                          ({k.cuentasBancos} {k.cuentasBancos === 1 ? 'cuenta' : 'cuentas'})
                        </Text>} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="Cajas abiertas" value={k.cajasAbiertas}
                        valueStyle={{ color: '#13c2c2' }}
                        suffix={<Text type="secondary" style={{ fontSize: 14 }}>
                          ({fmt(k.saldoCajasAbiertas)})
                        </Text>} />
          </Card>
        </Col>
      </Row>

      {/* Alertas */}
      {k.productosStockBajo > 0 && (
        <Card style={{ marginBottom: 16, background: '#fff7e6', border: '1px solid #ffd591' }}>
          <Space>
            <WarningOutlined style={{ color: '#fa8c16', fontSize: 20 }} />
            <Text strong>{k.productosStockBajo} producto(s) bajo el stock mínimo</Text>
          </Space>
        </Card>
      )}

      <Row gutter={16}>
        <Col xs={24} lg={14}>
          <Card title={<><CalendarOutlined /> Ventas últimos 30 días</>} style={{ marginBottom: 16 }}>
            <MiniBars data={data.serieVentas} height={180} />
            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 8, fontSize: 11, color: '#888' }}>
              {data.serieVentas.length > 0 && (
                <>
                  <span>{dayjs(data.serieVentas[0].fecha).format('DD/MM')}</span>
                  <span>{dayjs(data.serieVentas[data.serieVentas.length - 1].fecha).format('DD/MM')}</span>
                </>
              )}
            </div>
          </Card>
        </Col>
        <Col xs={24} lg={10}>
          <Card title={<><RiseOutlined /> Top 10 productos del mes</>}>
            <Table dataSource={data.topProductos} pagination={false} size="small" rowKey="codigo"
                   columns={[
                     { title: 'Producto', key: 'p', ellipsis: true,
                       render: (_, p) => (
                         <div>
                           <Text code style={{ fontSize: 10 }}>{p.codigo}</Text>
                           <div style={{ fontSize: 12 }}>{p.nombre}</div>
                         </div>
                       )},
                     { title: 'Cant', dataIndex: 'cantidad', width: 60, align: 'right',
                       render: (v: number) => Number(v).toFixed(0) },
                     { title: 'Monto', dataIndex: 'monto', width: 100, align: 'right',
                       render: (v: number) => <Text strong>{fmt(v)}</Text> },
                   ]} />
          </Card>
        </Col>
      </Row>
    </div>
  );
};
