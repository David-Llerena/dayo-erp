import { useEffect, useState } from 'react';
import {
  Card, Table, Button, message, Tag, Space, Typography, Alert, Tooltip, Popconfirm,
} from 'antd';
import {
  CheckCircleOutlined, ReloadOutlined, SwapOutlined, ToolOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { ordenesPagoApi } from '../../api/pagos';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { TransaccionPago } from '../../types';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

export const ConciliacionPage = () => {
  const [data, setData] = useState<TransaccionPago[]>([]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try { setData(await ordenesPagoApi.pendientesConciliar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const conciliar = async (id: number) => {
    try {
      await ordenesPagoApi.conciliar(id);
      message.success('Transaccion conciliada. Cobro registrado en CxC.');
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const total = data.reduce((acc, t) => acc + Number(t.monto), 0);

  const columns: ColumnsType<TransaccionPago> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 130, render: (v) => <Text code>{v}</Text> },
    { title: 'Pasarela', dataIndex: 'pasarelaNombre', width: 180 },
    { title: 'Metodo', dataIndex: 'metodoPago', width: 130,
      render: (v, t) => v ? (t.ultimos4Tarjeta ? `${t.marcaTarjeta || ''} ****${t.ultimos4Tarjeta}` : v) : '-' },
    { title: 'Auth', dataIndex: 'authorizationCode', width: 150,
      render: (v) => v ? <Text code style={{ fontSize: 11 }}>{v}</Text> : '-' },
    { title: 'Monto', dataIndex: 'monto', width: 110, align: 'right',
      render: (v: number) => <Text strong>${Number(v).toFixed(2)}</Text> },
    { title: 'Aprobada', dataIndex: 'fechaAprobacion', width: 150,
      render: (v) => v ? dayjs(v).format('DD/MM/YYYY HH:mm') : '-' },
    { title: '', key: 'a', width: 130,
      render: (_, t) => (
        <PermissionGate permiso="PAGOS_CONCILIAR">
          <Popconfirm title="Conciliar transaccion?"
                       description="Se registrara el cobro automaticamente en la CxC asociada"
                       onConfirm={() => conciliar(t.id)} okText="Conciliar" cancelText="No">
            <Button size="small" type="primary" icon={<CheckCircleOutlined />}>Conciliar</Button>
          </Popconfirm>
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}><SwapOutlined /> Conciliacion de pagos</Title>

      <Alert type="info" showIcon style={{ marginBottom: 16 }}
             message="Transacciones APROBADAS pendientes de conciliar"
             description={
               <div>
                 La <b>conciliacion</b> registra el cobro definitivo en CxC y enlaza la transaccion al cobro generado.
                 En modo simulacion las transacciones aprobadas via simulacion se conciliacian automaticamente al
                 ejecutar la accion. En produccion, el webhook de la pasarela las marca como APROBADAS automaticamente,
                 y desde aqui se concilian al CxC.
               </div>
             } />

      <Card title={`${data.length} transaccion${data.length !== 1 ? 'es' : ''} por conciliar - $${total.toFixed(2)}`}
            extra={<Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>}>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
               locale={{ emptyText: 'No hay transacciones pendientes' }} />
      </Card>
    </div>
  );
};
