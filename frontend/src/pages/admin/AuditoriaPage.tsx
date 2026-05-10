import { useEffect, useState } from 'react';
import { Card, Table, Tabs, Tag, Typography, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { http } from '../../api/http';
import type { ApiResponse } from '../../types';

const { Title } = Typography;

interface AuditoriaItem {
  id: number; usuario: string; accion: string; entidad: string;
  entidadId?: string; descripcion?: string; ipOrigen?: string; fecha: string;
}

interface LoginItem {
  id: number; username: string; exitoso: boolean; motivoFallo?: string;
  ipOrigen?: string; userAgent?: string; fecha: string;
}

interface SpringPage<T> {
  content: T[]; totalElements: number; number: number; size: number;
}

export const AuditoriaPage = () => {
  const [auditoria, setAuditoria] = useState<AuditoriaItem[]>([]);
  const [logins, setLogins] = useState<LoginItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [auditoriaTotal, setAuditoriaTotal] = useState(0);
  const [loginsTotal, setLoginsTotal] = useState(0);
  const [auditoriaPage, setAuditoriaPage] = useState(0);
  const [loginsPage, setLoginsPage] = useState(0);

  const cargarAuditoria = async (page = 0) => {
    setLoading(true);
    try {
      const { data } = await http.get<ApiResponse<SpringPage<AuditoriaItem>>>(`/auditoria?page=${page}&size=20`);
      setAuditoria(data.data.content);
      setAuditoriaTotal(data.data.totalElements);
      setAuditoriaPage(page);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al cargar auditoria'); }
    finally { setLoading(false); }
  };

  const cargarLogins = async (page = 0) => {
    setLoading(true);
    try {
      const { data } = await http.get<ApiResponse<SpringPage<LoginItem>>>(`/auditoria/logins?page=${page}&size=20`);
      setLogins(data.data.content);
      setLoginsTotal(data.data.totalElements);
      setLoginsPage(page);
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error al cargar logins'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargarAuditoria(); cargarLogins(); }, []);

  const colsAuditoria: ColumnsType<AuditoriaItem> = [
    { title: 'Fecha', dataIndex: 'fecha', key: 'fecha', width: 180,
      render: (v) => new Date(v).toLocaleString('es-EC') },
    { title: 'Usuario', dataIndex: 'usuario', key: 'usuario', width: 140 },
    { title: 'Accion', dataIndex: 'accion', key: 'accion', width: 140,
      render: (v) => <Tag color="blue">{v}</Tag> },
    { title: 'Entidad', dataIndex: 'entidad', key: 'entidad', width: 120 },
    { title: 'ID', dataIndex: 'entidadId', key: 'entidadId', width: 80 },
    { title: 'Descripcion', dataIndex: 'descripcion', key: 'descripcion' },
    { title: 'IP', dataIndex: 'ipOrigen', key: 'ipOrigen', width: 130 },
  ];

  const colsLogins: ColumnsType<LoginItem> = [
    { title: 'Fecha', dataIndex: 'fecha', key: 'fecha', width: 180,
      render: (v) => new Date(v).toLocaleString('es-EC') },
    { title: 'Usuario', dataIndex: 'username', key: 'username', width: 140 },
    { title: 'Resultado', dataIndex: 'exitoso', key: 'exitoso', width: 110,
      render: (v) => v ? <Tag color="green">Exitoso</Tag> : <Tag color="red">Fallido</Tag> },
    { title: 'Motivo', dataIndex: 'motivoFallo', key: 'motivoFallo' },
    { title: 'IP', dataIndex: 'ipOrigen', key: 'ipOrigen', width: 130 },
    { title: 'User Agent', dataIndex: 'userAgent', key: 'userAgent', ellipsis: true },
  ];

  return (
    <div>
      <Title level={2}>Auditoria</Title>
      <Card>
        <Tabs items={[
          { key: 'cambios', label: 'Cambios y acciones',
            children: (
              <Table rowKey="id" columns={colsAuditoria} dataSource={auditoria} loading={loading}
                     pagination={{ total: auditoriaTotal, pageSize: 20, current: auditoriaPage + 1,
                       onChange: (p) => cargarAuditoria(p - 1), showSizeChanger: false }}
                     scroll={{ x: 'max-content' }} />
            )},
          { key: 'logins', label: 'Historial de logins',
            children: (
              <Table rowKey="id" columns={colsLogins} dataSource={logins} loading={loading}
                     pagination={{ total: loginsTotal, pageSize: 20, current: loginsPage + 1,
                       onChange: (p) => cargarLogins(p - 1), showSizeChanger: false }}
                     scroll={{ x: 'max-content' }} />
            )},
        ]} />
      </Card>
    </div>
  );
};
