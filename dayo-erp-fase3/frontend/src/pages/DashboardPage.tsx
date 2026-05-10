import { Card, Col, Row, Statistic, Typography } from 'antd';
import { TeamOutlined, SafetyOutlined, AuditOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { useAuth } from '../hooks/useAuth';

const { Title, Paragraph, Text } = Typography;

export const DashboardPage = () => {
  const { usuario } = useAuth();

  return (
    <div>
      <Title level={2}>Bienvenido, {usuario?.nombres}</Title>
      <Paragraph type="secondary">
        Estas en la <Text strong>Fase 1: Seguridad</Text>. El sistema base de usuarios, roles y permisos esta operativo.
      </Paragraph>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card><Statistic title="Sesion" value="Activa" prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />} /></Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card><Statistic title="Roles asignados" value={usuario?.roles?.length || 0} prefix={<SafetyOutlined />} /></Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card><Statistic title="Permisos disponibles" value={usuario?.permisos?.length || 0} prefix={<TeamOutlined />} /></Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card><Statistic title="Fase actual" value="Fase 1" prefix={<AuditOutlined />} /></Card>
        </Col>
      </Row>

      <Card title="Proximos pasos" style={{ marginTop: 24 }}>
        <Paragraph>Con la Fase 1 funcionando ya puedes:</Paragraph>
        <ul>
          <li>Crear usuarios y asignarles roles</li>
          <li>Definir nuevos roles con permisos especificos</li>
          <li>Auditar logins y cambios sensibles del sistema</li>
        </ul>
        <Paragraph>
          La <Text strong>Fase 2</Text> agregara la configuracion para Ecuador: empresas, sucursales,
          establecimientos, puntos de emision, secuenciales y firma electronica para facturacion SRI.
        </Paragraph>
      </Card>
    </div>
  );
};
