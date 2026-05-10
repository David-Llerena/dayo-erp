import { Card, Descriptions, Tag, Typography, Space, Button } from 'antd';
import { KeyOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

export const PerfilPage = () => {
  const { usuario } = useAuth();
  const navigate = useNavigate();

  if (!usuario) return null;

  return (
    <div>
      <Title level={2}>Mi perfil</Title>

      <Card title="Datos personales"
            extra={<Button icon={<KeyOutlined />} onClick={() => navigate('/cambiar-password')}>Cambiar contrasena</Button>}>
        <Descriptions bordered column={1}>
          <Descriptions.Item label="Username">{usuario.username}</Descriptions.Item>
          <Descriptions.Item label="Nombres">{usuario.nombres}</Descriptions.Item>
          <Descriptions.Item label="Apellidos">{usuario.apellidos}</Descriptions.Item>
          <Descriptions.Item label="Email">{usuario.email}</Descriptions.Item>
          <Descriptions.Item label="Roles">
            <Space wrap>{usuario.roles.map((r) => (<Tag key={r} color="blue">{r}</Tag>))}</Space>
          </Descriptions.Item>
        </Descriptions>
      </Card>

      <Card title="Permisos asignados" style={{ marginTop: 16 }}>
        <Space wrap>
          {usuario.permisos.length === 0 && <span>Sin permisos asignados</span>}
          {usuario.permisos.map((p) => (<Tag key={p}>{p}</Tag>))}
        </Space>
      </Card>
    </div>
  );
};
