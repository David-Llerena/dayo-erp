import { useState } from 'react';
import { Card, Form, Input, Button, Typography, Alert, Space } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { authApi } from '../api/auth';
import { useAuthStore } from '../store/authStore';

const { Title, Text } = Typography;

export const LoginPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const setSession = useAuthStore((s) => s.setSession);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const from = (location.state as { from?: { pathname?: string } } | null)?.from?.pathname || '/';

  const onFinish = async (values: { username: string; password: string }) => {
    setLoading(true);
    setError(null);
    try {
      const data = await authApi.login(values.username, values.password);
      setSession(data.accessToken, data.refreshToken, data.usuario);
      if (data.usuario.debeCambiarPassword) {
        navigate('/cambiar-password', { replace: true });
      } else {
        navigate(from, { replace: true });
      }
    } catch (e: any) {
      setError(e?.response?.data?.message || 'No se pudo iniciar sesion');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
      background: 'linear-gradient(135deg, #1677ff 0%, #003a8c 100%)', padding: 16,
    }}>
      <Card style={{ width: '100%', maxWidth: 420, boxShadow: '0 8px 32px rgba(0,0,0,0.2)' }}>
        <Space direction="vertical" size="large" style={{ width: '100%' }}>
          <div style={{ textAlign: 'center' }}>
            <Title level={2} style={{ marginBottom: 4 }}>Dayo ERP</Title>
            <Text type="secondary">Inicia sesion para continuar</Text>
          </div>

          {error && <Alert type="error" message={error} showIcon closable onClose={() => setError(null)} />}

          <Form layout="vertical" onFinish={onFinish} size="large" autoComplete="off">
            <Form.Item name="username" label="Usuario" rules={[{ required: true, message: 'Ingresa tu usuario' }]}>
              <Input prefix={<UserOutlined />} placeholder="admin" autoFocus />
            </Form.Item>
            <Form.Item name="password" label="Contrasena" rules={[{ required: true, message: 'Ingresa tu contrasena' }]}>
              <Input.Password prefix={<LockOutlined />} placeholder="********" />
            </Form.Item>
            <Form.Item style={{ marginBottom: 8 }}>
              <Button type="primary" htmlType="submit" block loading={loading}>Iniciar sesion</Button>
            </Form.Item>
          </Form>

          <div style={{ textAlign: 'center' }}>
            <Text type="secondary" style={{ fontSize: 12 }}>Dayo ERP v0.2.0 - Fase 1</Text>
          </div>
        </Space>
      </Card>
    </div>
  );
};
