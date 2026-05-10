import { useEffect, useState } from 'react';
import {
  Card, Table, Button, DatePicker, Select, message, Tag, Space, Typography, Tabs,
  Row, Col, Statistic, Empty, Divider,
} from 'antd';
import { ReloadOutlined, FileSearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { reportesContablesApi, planCuentasApi } from '../../api/contabilidad';
import type {
  FilaLibroDiario, LibroMayor, FilaBalanceComprobacion, EstadoResultados, BalanceGeneral,
  CuentaContable,
} from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const fmt = (v: number) => `$${Number(v || 0).toFixed(2)}`;

// =========== LIBRO DIARIO ===========
const TabLibroDiario = () => {
  const [data, setData] = useState<FilaLibroDiario[]>([]);
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs().endOf('month')]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    if (!rango || !rango[0] || !rango[1]) return;
    setLoading(true);
    try {
      setData(await reportesContablesApi.libroDiario(
        rango[0].format('YYYY-MM-DD'), rango[1].format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const totalDebe = data.reduce((s, f) => s + Number(f.debe), 0);
  const totalHaber = data.reduce((s, f) => s + Number(f.haber), 0);

  const columns: ColumnsType<FilaLibroDiario> = [
    { title: 'Fecha', dataIndex: 'fecha', width: 100,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Asiento', dataIndex: 'numero', width: 130, render: (v) => <Text code style={{ fontSize: 10 }}>{v}</Text> },
    { title: 'Tipo', dataIndex: 'tipo', width: 100,
      render: (v) => <Tag style={{ fontSize: 10 }}>{v}</Tag> },
    { title: 'Cuenta', key: 'c', width: 280,
      render: (_, f) => (
        <div>
          <Text code style={{ fontSize: 10 }}>{f.cuentaCodigo}</Text>{' '}
          <Text>{f.cuentaNombre}</Text>
        </div>
      )},
    { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
    { title: 'Debe', dataIndex: 'debe', width: 110, align: 'right',
      render: (v: number) => v > 0 ? <Text strong style={{ color: '#1677ff' }}>{fmt(v)}</Text> : '' },
    { title: 'Haber', dataIndex: 'haber', width: 110, align: 'right',
      render: (v: number) => v > 0 ? <Text strong style={{ color: '#52c41a' }}>{fmt(v)}</Text> : '' },
  ];

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar}>Generar</Button>
      </Space>
      <Table rowKey={(_, i) => `${i}`} columns={columns} dataSource={data} loading={loading}
             pagination={{ pageSize: 50 }} size="small"
             summary={() => (
               <Table.Summary.Row>
                 <Table.Summary.Cell index={0} colSpan={5}><Text strong>TOTALES</Text></Table.Summary.Cell>
                 <Table.Summary.Cell index={1} align="right">
                   <Text strong>{fmt(totalDebe)}</Text>
                 </Table.Summary.Cell>
                 <Table.Summary.Cell index={2} align="right">
                   <Text strong>{fmt(totalHaber)}</Text>
                 </Table.Summary.Cell>
               </Table.Summary.Row>
             )} />
    </div>
  );
};

// =========== LIBRO MAYOR ===========
const TabLibroMayor = () => {
  const [cuentas, setCuentas] = useState<CuentaContable[]>([]);
  const [cuentaId, setCuentaId] = useState<number | undefined>();
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs().endOf('month')]);
  const [data, setData] = useState<LibroMayor | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    planCuentasApi.cuentasMovimiento().then(setCuentas);
  }, []);

  const cargar = async () => {
    if (!cuentaId || !rango?.[0] || !rango?.[1]) return;
    setLoading(true);
    try {
      setData(await reportesContablesApi.libroMayor(
        cuentaId, rango[0].format('YYYY-MM-DD'), rango[1].format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  return (
    <div>
      <Space wrap style={{ marginBottom: 16 }}>
        <Select showSearch optionFilterProp="label" style={{ width: 380 }}
                value={cuentaId} onChange={setCuentaId}
                placeholder="Selecciona una cuenta de movimiento"
                options={cuentas.map(c => ({
                  value: c.id, label: `${c.codigo} - ${c.nombre}`,
                }))} />
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar} disabled={!cuentaId}>
          Generar
        </Button>
      </Space>

      {!data ? (
        <Empty description="Selecciona una cuenta y un rango" />
      ) : (
        <>
          <Card style={{ marginBottom: 16, background: '#f0f7ff' }} loading={loading}>
            <Title level={5} style={{ marginTop: 0 }}>
              {data.cuentaCodigo} - {data.cuentaNombre}
              <Tag color={data.naturaleza === 'DEUDORA' ? 'blue' : 'orange'} style={{ marginLeft: 8 }}>
                {data.naturaleza}
              </Tag>
            </Title>
            <Row gutter={16}>
              <Col span={6}><Statistic title="Saldo inicial" value={data.saldoInicial} precision={2} prefix="$" /></Col>
              <Col span={6}><Statistic title="Total Debe" value={data.totalDebe} precision={2} prefix="$"
                                         valueStyle={{ color: '#1677ff' }} /></Col>
              <Col span={6}><Statistic title="Total Haber" value={data.totalHaber} precision={2} prefix="$"
                                         valueStyle={{ color: '#52c41a' }} /></Col>
              <Col span={6}><Statistic title="Saldo final" value={data.saldoFinal} precision={2} prefix="$"
                                         valueStyle={{ color: '#722ed1', fontWeight: 700 }} /></Col>
            </Row>
          </Card>

          <Table rowKey={(_, i) => `${i}`} dataSource={data.movimientos} pagination={false} size="small"
                 columns={[
                   { title: 'Fecha', dataIndex: 'fecha', width: 110,
                     render: (v) => dayjs(v).format('DD/MM/YYYY') },
                   { title: 'Asiento', dataIndex: 'numero', width: 130,
                     render: (v) => <Text code style={{ fontSize: 10 }}>{v}</Text> },
                   { title: 'Descripcion', dataIndex: 'descripcion', ellipsis: true },
                   { title: 'Doc.', dataIndex: 'documentoNumero', width: 110,
                     render: (v) => v ? <Text code style={{ fontSize: 10 }}>{v}</Text> : '-' },
                   { title: 'Debe', dataIndex: 'debe', width: 110, align: 'right',
                     render: (v: number) => v > 0 ? <Text>{fmt(v)}</Text> : '' },
                   { title: 'Haber', dataIndex: 'haber', width: 110, align: 'right',
                     render: (v: number) => v > 0 ? <Text>{fmt(v)}</Text> : '' },
                   { title: 'Saldo', dataIndex: 'saldoCorrido', width: 130, align: 'right',
                     render: (v: number) => <Text strong>{fmt(v)}</Text> },
                 ]} />
        </>
      )}
    </div>
  );
};

// =========== BALANCE DE COMPROBACION ===========
const TabBalanceComprobacion = () => {
  const [data, setData] = useState<FilaBalanceComprobacion[]>([]);
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs().endOf('month')]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try {
      setData(await reportesContablesApi.balanceComprobacion(
        rango?.[0]?.format('YYYY-MM-DD'),
        rango?.[1]?.format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const totales = data.reduce((acc, f) => ({
    si: acc.si + Number(f.saldoInicial),
    d: acc.d + Number(f.totalDebe),
    h: acc.h + Number(f.totalHaber),
    sf: acc.sf + Number(f.saldoFinal),
  }), { si: 0, d: 0, h: 0, sf: 0 });

  const columns: ColumnsType<FilaBalanceComprobacion> = [
    { title: 'Codigo', dataIndex: 'cuentaCodigo', width: 110,
      render: (v) => <Text code style={{ fontSize: 11 }}>{v}</Text> },
    { title: 'Cuenta', dataIndex: 'cuentaNombre', ellipsis: true },
    { title: 'Tipo', dataIndex: 'tipo', width: 110, render: (v) => <Tag>{v}</Tag> },
    { title: 'Saldo inicial', dataIndex: 'saldoInicial', width: 130, align: 'right', render: fmt },
    { title: 'Debe', dataIndex: 'totalDebe', width: 130, align: 'right',
      render: (v: number) => <Text style={{ color: '#1677ff' }}>{fmt(v)}</Text> },
    { title: 'Haber', dataIndex: 'totalHaber', width: 130, align: 'right',
      render: (v: number) => <Text style={{ color: '#52c41a' }}>{fmt(v)}</Text> },
    { title: 'Saldo final', dataIndex: 'saldoFinal', width: 140, align: 'right',
      render: (v: number) => <Text strong>{fmt(v)}</Text> },
  ];

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar}>Generar</Button>
      </Space>
      <Table rowKey="cuentaId" columns={columns} dataSource={data} loading={loading}
             pagination={{ pageSize: 50 }} size="small"
             summary={() => (
               <Table.Summary.Row>
                 <Table.Summary.Cell index={0} colSpan={3}><Text strong>TOTALES</Text></Table.Summary.Cell>
                 <Table.Summary.Cell index={3} align="right"><Text strong>{fmt(totales.si)}</Text></Table.Summary.Cell>
                 <Table.Summary.Cell index={4} align="right"><Text strong>{fmt(totales.d)}</Text></Table.Summary.Cell>
                 <Table.Summary.Cell index={5} align="right"><Text strong>{fmt(totales.h)}</Text></Table.Summary.Cell>
                 <Table.Summary.Cell index={6} align="right"><Text strong>{fmt(totales.sf)}</Text></Table.Summary.Cell>
               </Table.Summary.Row>
             )} />
    </div>
  );
};

// =========== ESTADO DE RESULTADOS ===========
const TabEstadoResultados = () => {
  const [data, setData] = useState<EstadoResultados | null>(null);
  const [rango, setRango] = useState<any>([dayjs().startOf('month'), dayjs().endOf('month')]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    if (!rango?.[0] || !rango?.[1]) return;
    setLoading(true);
    try {
      setData(await reportesContablesApi.estadoResultados(
        rango[0].format('YYYY-MM-DD'), rango[1].format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker.RangePicker value={rango} onChange={setRango} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar}>Generar</Button>
      </Space>

      {!data ? <Empty /> : (
        <Card loading={loading}>
          <Title level={4} style={{ textAlign: 'center', margin: 0 }}>Estado de Resultados</Title>
          <Paragraph style={{ textAlign: 'center', marginTop: 4 }}>
            Del {dayjs(data.fechaInicio).format('DD/MM/YYYY')} al {dayjs(data.fechaFin).format('DD/MM/YYYY')}
          </Paragraph>

          <Divider />
          <Title level={5} style={{ color: '#52c41a' }}>INGRESOS</Title>
          {data.ingresos.length === 0
            ? <Text type="secondary">Sin ingresos en el periodo</Text>
            : data.ingresos.map((i, idx) => (
                <Row key={idx} style={{ padding: '4px 0' }}>
                  <Col span={4}><Text code style={{ fontSize: 11 }}>{i.codigo}</Text></Col>
                  <Col span={14}>{i.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}><Text>{fmt(i.monto)}</Text></Col>
                </Row>
              ))}
          <Row style={{ padding: '8px 0', borderTop: '1px solid #d9d9d9', marginTop: 8 }}>
            <Col span={18}><Text strong>TOTAL INGRESOS</Text></Col>
            <Col span={6} style={{ textAlign: 'right' }}>
              <Text strong style={{ color: '#52c41a' }}>{fmt(data.totalIngresos)}</Text>
            </Col>
          </Row>

          <Divider />
          <Title level={5} style={{ color: '#fa8c16' }}>(-) COSTOS</Title>
          {data.costos.length === 0
            ? <Text type="secondary">Sin costos en el periodo</Text>
            : data.costos.map((c, idx) => (
                <Row key={idx} style={{ padding: '4px 0' }}>
                  <Col span={4}><Text code style={{ fontSize: 11 }}>{c.codigo}</Text></Col>
                  <Col span={14}>{c.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}><Text>{fmt(c.monto)}</Text></Col>
                </Row>
              ))}
          <Row style={{ padding: '8px 0', borderTop: '1px solid #d9d9d9', marginTop: 8 }}>
            <Col span={18}><Text strong>TOTAL COSTOS</Text></Col>
            <Col span={6} style={{ textAlign: 'right' }}>
              <Text strong style={{ color: '#fa8c16' }}>{fmt(data.totalCostos)}</Text>
            </Col>
          </Row>

          <Row style={{ padding: '8px 0', background: '#f0f7ff', marginTop: 8 }}>
            <Col span={18}><Text strong>= UTILIDAD BRUTA</Text></Col>
            <Col span={6} style={{ textAlign: 'right' }}>
              <Text strong style={{ color: '#1677ff' }}>{fmt(data.utilidadBruta)}</Text>
            </Col>
          </Row>

          <Divider />
          <Title level={5} style={{ color: '#ff4d4f' }}>(-) GASTOS</Title>
          {data.gastos.length === 0
            ? <Text type="secondary">Sin gastos en el periodo</Text>
            : data.gastos.map((g, idx) => (
                <Row key={idx} style={{ padding: '4px 0' }}>
                  <Col span={4}><Text code style={{ fontSize: 11 }}>{g.codigo}</Text></Col>
                  <Col span={14}>{g.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}><Text>{fmt(g.monto)}</Text></Col>
                </Row>
              ))}
          <Row style={{ padding: '8px 0', borderTop: '1px solid #d9d9d9', marginTop: 8 }}>
            <Col span={18}><Text strong>TOTAL GASTOS</Text></Col>
            <Col span={6} style={{ textAlign: 'right' }}>
              <Text strong style={{ color: '#ff4d4f' }}>{fmt(data.totalGastos)}</Text>
            </Col>
          </Row>

          <Divider />
          <Row style={{ padding: '12px 0', background: '#f6ffed', border: '2px solid #52c41a', borderRadius: 4 }}>
            <Col span={18}><Title level={4} style={{ margin: 0 }}>= UTILIDAD NETA</Title></Col>
            <Col span={6} style={{ textAlign: 'right' }}>
              <Title level={4} style={{ margin: 0,
                color: data.utilidadNeta >= 0 ? '#52c41a' : '#ff4d4f' }}>
                {fmt(data.utilidadNeta)}
              </Title>
            </Col>
          </Row>
        </Card>
      )}
    </div>
  );
};

// =========== BALANCE GENERAL ===========
const TabBalanceGeneral = () => {
  const [data, setData] = useState<BalanceGeneral | null>(null);
  const [fecha, setFecha] = useState<any>(dayjs());
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    if (!fecha) return;
    setLoading(true);
    try {
      setData(await reportesContablesApi.balanceGeneral(fecha.format('YYYY-MM-DD')));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <DatePicker value={fecha} onChange={setFecha} format="DD/MM/YYYY" />
        <Button type="primary" icon={<ReloadOutlined />} onClick={cargar}>Generar</Button>
      </Space>

      {!data ? <Empty /> : (
        <Card loading={loading}>
          <Title level={4} style={{ textAlign: 'center', margin: 0 }}>Balance General</Title>
          <Paragraph style={{ textAlign: 'center', marginTop: 4 }}>
            Al {dayjs(data.fechaCorte).format('DD/MM/YYYY')}
          </Paragraph>

          <Row gutter={32}>
            <Col span={12}>
              <Title level={5} style={{ color: '#1677ff' }}>ACTIVO</Title>
              {data.activos.map((a, i) => (
                <Row key={i} style={{ padding: '3px 0',
                                       paddingLeft: (a.nivel - 1) * 12,
                                       fontWeight: a.nivel <= 2 ? 600 : 400 }}>
                  <Col span={6}><Text code style={{ fontSize: 10 }}>{a.codigo}</Text></Col>
                  <Col span={12}>{a.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}>{fmt(a.saldo)}</Col>
                </Row>
              ))}
              <Row style={{ padding: '12px 0', background: '#e6f4ff', marginTop: 8, borderTop: '2px solid #1677ff' }}>
                <Col span={18}><Text strong>TOTAL ACTIVO</Text></Col>
                <Col span={6} style={{ textAlign: 'right' }}>
                  <Text strong style={{ color: '#1677ff' }}>{fmt(data.totalActivo)}</Text>
                </Col>
              </Row>
            </Col>

            <Col span={12}>
              <Title level={5} style={{ color: '#ff4d4f' }}>PASIVO</Title>
              {data.pasivos.map((p, i) => (
                <Row key={i} style={{ padding: '3px 0',
                                       paddingLeft: (p.nivel - 1) * 12,
                                       fontWeight: p.nivel <= 2 ? 600 : 400 }}>
                  <Col span={6}><Text code style={{ fontSize: 10 }}>{p.codigo}</Text></Col>
                  <Col span={12}>{p.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}>{fmt(p.saldo)}</Col>
                </Row>
              ))}
              <Row style={{ padding: '8px 0', borderTop: '1px solid #d9d9d9', marginTop: 8 }}>
                <Col span={18}><Text strong>TOTAL PASIVO</Text></Col>
                <Col span={6} style={{ textAlign: 'right' }}>
                  <Text strong style={{ color: '#ff4d4f' }}>{fmt(data.totalPasivo)}</Text>
                </Col>
              </Row>

              <Title level={5} style={{ color: '#722ed1', marginTop: 16 }}>PATRIMONIO</Title>
              {data.patrimonio.map((p, i) => (
                <Row key={i} style={{ padding: '3px 0',
                                       paddingLeft: (p.nivel - 1) * 12,
                                       fontWeight: p.nivel <= 2 ? 600 : 400 }}>
                  <Col span={6}><Text code style={{ fontSize: 10 }}>{p.codigo}</Text></Col>
                  <Col span={12}>{p.nombre}</Col>
                  <Col span={6} style={{ textAlign: 'right' }}>{fmt(p.saldo)}</Col>
                </Row>
              ))}
              <Row style={{ padding: '8px 0', borderTop: '1px solid #d9d9d9', marginTop: 8 }}>
                <Col span={18}><Text strong>TOTAL PATRIMONIO</Text></Col>
                <Col span={6} style={{ textAlign: 'right' }}>
                  <Text strong style={{ color: '#722ed1' }}>{fmt(data.totalPatrimonio)}</Text>
                </Col>
              </Row>

              <Row style={{ padding: '12px 0', background: '#f9f0ff', marginTop: 8, borderTop: '2px solid #722ed1' }}>
                <Col span={18}><Text strong>TOTAL PASIVO + PATRIMONIO</Text></Col>
                <Col span={6} style={{ textAlign: 'right' }}>
                  <Text strong>{fmt(Number(data.totalPasivo) + Number(data.totalPatrimonio))}</Text>
                </Col>
              </Row>
            </Col>
          </Row>

          {Math.abs(Number(data.totalActivo) - (Number(data.totalPasivo) + Number(data.totalPatrimonio))) > 0.01 && (
            <Card size="small" style={{ marginTop: 16, background: '#fff2f0' }}>
              <Text strong style={{ color: '#ff4d4f' }}>
                ⚠ Balance descuadrado:
              </Text>{' '}
              Diferencia de {fmt(Number(data.totalActivo) - (Number(data.totalPasivo) + Number(data.totalPatrimonio)))}
            </Card>
          )}
        </Card>
      )}
    </div>
  );
};

export const ReportesContablesPage = () => {
  return (
    <div>
      <Title level={2}><FileSearchOutlined /> Reportes contables</Title>

      <Tabs defaultActiveKey="diario" items={[
        { key: 'diario',     label: 'Libro Diario',           children: <TabLibroDiario /> },
        { key: 'mayor',      label: 'Libro Mayor',            children: <TabLibroMayor /> },
        { key: 'balance',    label: 'Balance Comprobacion',   children: <TabBalanceComprobacion /> },
        { key: 'resultados', label: 'Estado de Resultados',   children: <TabEstadoResultados /> },
        { key: 'general',    label: 'Balance General',        children: <TabBalanceGeneral /> },
      ]} />
    </div>
  );
};
