import { useEffect, useState } from 'react';
import {
  Card, Table, Button, message, Tag, Space, Typography, Popconfirm, Tooltip,
} from 'antd';
import { LockOutlined, UnlockOutlined, ReloadOutlined, CalendarOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { periodosApi } from '../../api/contabilidad';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type { PeriodoContable } from '../../types';
import dayjs from 'dayjs';

const { Title } = Typography;

export const PeriodosContablesPage = () => {
  const [data, setData] = useState<PeriodoContable[]>([]);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try { setData(await periodosApi.listar()); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { cargar(); }, []);

  const cerrar = async (id: number) => {
    try {
      await periodosApi.cerrar(id);
      message.success('Periodo cerrado');
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const reabrir = async (id: number) => {
    try {
      await periodosApi.reabrir(id);
      message.success('Periodo reabierto');
      cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const columns: ColumnsType<PeriodoContable> = [
    { title: 'Periodo', dataIndex: 'nombre', width: 150 },
    { title: 'Año', dataIndex: 'anio', width: 80 },
    { title: 'Mes', dataIndex: 'mes', width: 80,
      render: (v) => v ? v : <Tag>Anual</Tag> },
    { title: 'Inicio', dataIndex: 'fechaInicio', width: 130,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Fin', dataIndex: 'fechaFin', width: 130,
      render: (v) => dayjs(v).format('DD/MM/YYYY') },
    { title: 'Estado', dataIndex: 'estado', width: 130,
      render: (v) => v === 'CERRADO'
        ? <Tag color="red"><LockOutlined /> Cerrado</Tag>
        : <Tag color="green"><UnlockOutlined /> Abierto</Tag> },
    { title: 'Cierre', dataIndex: 'fechaCierre', width: 160,
      render: (v) => v ? dayjs(v).format('DD/MM/YYYY HH:mm') : '-' },
    { title: '', key: 'a', width: 110,
      render: (_, p) => (
        <PermissionGate permiso="PERIODO_CERRAR">
          {p.estado === 'ABIERTO' ? (
            <Popconfirm title="Cerrar periodo?"
                         description="No se podran registrar asientos en este periodo"
                         onConfirm={() => cerrar(p.id)} okText="Cerrar" cancelText="No"
                         okButtonProps={{ danger: true }}>
              <Tooltip title="Cerrar"><Button size="small" danger icon={<LockOutlined />} /></Tooltip>
            </Popconfirm>
          ) : (
            <Popconfirm title="Reabrir periodo?" onConfirm={() => reabrir(p.id)}
                         okText="Reabrir" cancelText="No">
              <Tooltip title="Reabrir"><Button size="small" icon={<UnlockOutlined />} /></Tooltip>
            </Popconfirm>
          )}
        </PermissionGate>
      )},
  ];

  return (
    <div>
      <Title level={2}><CalendarOutlined /> Periodos contables</Title>

      <Card extra={<Button icon={<ReloadOutlined />} onClick={cargar}>Recargar</Button>}>
        <Table rowKey="id" columns={columns} dataSource={data} loading={loading} pagination={false} />
      </Card>
    </div>
  );
};
