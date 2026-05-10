import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, DatePicker, message,
  Tag, Space, Typography, Drawer, Descriptions, Tooltip, Switch, Row, Col, Statistic,
} from 'antd';
import {
  PlusOutlined, EyeOutlined, EditOutlined, ReloadOutlined, BankOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { bancosApi, cuentasBancariasApi } from '../../api/bancos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { Banco, CuentaBancaria } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const TIPOS_CUENTA = [
  { value: 'CORRIENTE', label: 'Corriente' },
  { value: 'AHORROS',   label: 'Ahorros' },
  { value: 'INVERSION', label: 'Inversion' },
];

export const CuentasBancariasPage = () => {
  const [data, setData] = useState<CuentaBancaria[]>([]);
  const [bancos, setBancos] = useState<Banco[]>([]);
  const [loading, setLoading] = useState(false);

  const [openCrear, setOpenCrear] = useState(false);
  const [openEditar, setOpenEditar] = useState(false);
  const [cuentaSel, setCuentaSel] = useState<CuentaBancaria | null>(null);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [formCrear] = Form.useForm();
  const [formEditar] = Form.useForm();

  const cargar = async () => {
    setLoading(true);
    try { setData(await cuentasBancariasApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => {
    cargar();
    bancosApi.listar().then(setBancos);
  }, []);

  const crear = async () => {
    const v = await formCrear.validateFields();
    try {
      await cuentasBancariasApi.crear({
        ...v,
        fechaApertura: v.fechaApertura ? v.fechaApertura.format('YYYY-MM-DD') : null,
      });
      message.success('Cuenta creada');
      setOpenCrear(false); formCrear.resetFields(); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const abrirEditar = (c: CuentaBancaria) => {
    setCuentaSel(c);
    formEditar.setFieldsValue({
      alias: c.alias, titular: c.titular, activo: c.activo, observacion: c.observacion,
    });
    setOpenEditar(true);
  };

  const editar = async () => {
    if (!cuentaSel) return;
    const v = await formEditar.validateFields();
    try {
      await cuentasBancariasApi.editar(cuentaSel.id, v);
      message.success('Cuenta actualizada');
      setOpenEditar(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const totalActual = data.filter(c => c.activo).reduce((acc, c) => acc + Number(c.saldoActual), 0);
  const totalConciliado = data.filter(c => c.activo).reduce((acc, c) => acc + Number(c.saldoConciliado), 0);
  const cuentasActivas = data.filter(c => c.activo).length;

  const columns: ColumnsType<CuentaBancaria> = [
    { title: 'Banco', dataIndex: 'bancoNombre', width: 180 },
    { title: 'Alias', dataIndex: 'alias', width: 200 },
    { title: 'Numero', dataIndex: 'numeroCuenta', width: 160,
      render: (v) => <Text code>{v}</Text> },
    { title: 'Tipo', dataIndex: 'tipoCuenta', width: 110,
      render: (v) => <Tag>{v}</Tag> },
    { title: 'Titular', dataIndex: 'titular', ellipsis: true },
    { title: 'Saldo actual', dataIndex: 'saldoActual', width: 130, align: 'right',
      render: (v: number) => <Text strong style={{ color: v < 0 ? '#ff4d4f' : '#1677ff' }}>
        ${Number(v).toFixed(2)}
      </Text> },
    { title: 'Conciliado', dataIndex: 'saldoConciliado', width: 130, align: 'right',
      render: (v: number, c) => {
        const diff = Number(c.saldoActual) - Number(v);
        return (
          <div>
            <div>${Number(v).toFixed(2)}</div>
            {Math.abs(diff) > 0.01 && (
              <Text type="secondary" style={{ fontSize: 11 }}>
                Δ ${diff.toFixed(2)}
              </Text>
            )}
          </div>
        );
      }},
    { title: 'Estado', dataIndex: 'activo', width: 90,
      render: (v) => v ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag> },
    { title: '', key: 'a', width: 80,
      render: (_, c) => (
        <Space>
          <Tooltip title="Ver">
            <Button size="small" icon={<EyeOutlined />}
                     onClick={() => { setCuentaSel(c); setDrawerOpen(true); }} />
          </Tooltip>
          <PermissionGate permiso="BANCO_GESTIONAR">
            <Tooltip title="Editar">
              <Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(c)} />
            </Tooltip>
          </PermissionGate>
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}><BankOutlined /> Cuentas bancarias</Title>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Card><Statistic title="Cuentas activas" value={cuentasActivas} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="Saldo total ERP" value={totalActual} precision={2} prefix="$"
                           valueStyle={{ color: '#1677ff' }} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="Saldo total conciliado" value={totalConciliado} precision={2} prefix="$"
                           valueStyle={{ color: '#52c41a' }} /></Card>
        </Col>
      </Row>

      <Card extra={
        <Space>
          <Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>
          <PermissionGate permiso="BANCO_GESTIONAR">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => {
              formCrear.resetFields();
              formCrear.setFieldsValue({ tipoCuenta: 'CORRIENTE', moneda: 'USD', saldoInicial: 0 });
              setOpenCrear(true);
            }}>Nueva cuenta</Button>
          </PermissionGate>
        </Space>
      }>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
               pagination={{ pageSize: 20 }} />
      </Card>

      <Modal title="Nueva cuenta bancaria" open={openCrear} onOk={crear}
             onCancel={() => setOpenCrear(false)} destroyOnClose width={600}>
        <Form form={formCrear} layout="vertical">
          <Row gutter={12}>
            <Col span={14}>
              <Form.Item name="bancoId" label="Banco" rules={[{ required: true }]}>
                <Select showSearch optionFilterProp="label"
                        options={bancos.map(b => ({ value: b.id, label: b.nombre }))} />
              </Form.Item>
            </Col>
            <Col span={10}>
              <Form.Item name="tipoCuenta" label="Tipo" rules={[{ required: true }]}>
                <Select options={TIPOS_CUENTA} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="alias" label="Alias (nombre interno)" rules={[{ required: true, max: 100 }]}>
            <Input placeholder="Ej. Pichincha Operativa" />
          </Form.Item>
          <Row gutter={12}>
            <Col span={14}>
              <Form.Item name="numeroCuenta" label="Numero de cuenta" rules={[{ required: true, max: 40 }]}>
                <Input />
              </Form.Item>
            </Col>
            <Col span={10}>
              <Form.Item name="moneda" label="Moneda">
                <Select options={[{ value: 'USD', label: 'USD' }]} defaultValue="USD" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="titular" label="Titular" rules={[{ required: true, max: 200 }]}>
            <Input />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="saldoInicial" label="Saldo inicial"
                          rules={[{ required: true, type: 'number', min: 0 }]}>
                <InputNumber style={{ width: '100%' }} prefix="$" min={0} step={0.01} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="fechaApertura" label="Fecha de apertura">
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal title="Editar cuenta" open={openEditar} onOk={editar}
             onCancel={() => setOpenEditar(false)} destroyOnClose>
        <Form form={formEditar} layout="vertical">
          <Form.Item name="alias" label="Alias" rules={[{ required: true, max: 100 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="titular" label="Titular" rules={[{ required: true, max: 200 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="activo" label="Activa" valuePropName="checked">
            <Switch />
          </Form.Item>
          <Form.Item name="observacion" label="Observacion">
            <Input.TextArea rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </Modal>

      <Drawer title={cuentaSel ? cuentaSel.alias : ''} open={drawerOpen}
              onClose={() => setDrawerOpen(false)} width={600}>
        {cuentaSel && (
          <>
            <Descriptions column={1} bordered size="small">
              <Descriptions.Item label="Banco">{cuentaSel.bancoNombre}</Descriptions.Item>
              <Descriptions.Item label="Numero de cuenta">
                <Text code>{cuentaSel.numeroCuenta}</Text>
              </Descriptions.Item>
              <Descriptions.Item label="Tipo">{cuentaSel.tipoCuenta}</Descriptions.Item>
              <Descriptions.Item label="Titular">{cuentaSel.titular}</Descriptions.Item>
              <Descriptions.Item label="Moneda">{cuentaSel.moneda}</Descriptions.Item>
              <Descriptions.Item label="Saldo inicial">${Number(cuentaSel.saldoInicial).toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="Saldo actual ERP">
                <Text strong style={{ color: '#1677ff' }}>${Number(cuentaSel.saldoActual).toFixed(2)}</Text>
              </Descriptions.Item>
              <Descriptions.Item label="Saldo conciliado">
                <Text strong style={{ color: '#52c41a' }}>${Number(cuentaSel.saldoConciliado).toFixed(2)}</Text>
              </Descriptions.Item>
              {cuentaSel.fechaApertura && (
                <Descriptions.Item label="Fecha apertura">
                  {dayjs(cuentaSel.fechaApertura).format('DD/MM/YYYY')}
                </Descriptions.Item>
              )}
              <Descriptions.Item label="Estado">
                {cuentaSel.activo ? <Tag color="green">Activa</Tag> : <Tag>Inactiva</Tag>}
              </Descriptions.Item>
              {cuentaSel.observacion && (
                <Descriptions.Item label="Observacion">{cuentaSel.observacion}</Descriptions.Item>
              )}
            </Descriptions>
          </>
        )}
      </Drawer>
    </div>
  );
};
