import { useState } from 'react';
import { Card, Form, Input, Button, Alert, Typography, Space, Layout } from 'antd';
import { LockOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../api/auth';
import { useAuthStore } from '../store/authStore';

const { Title } = Typography;

export const CambiarPasswordPage = () => {
  const navigate = useNavigate();
  const usuario = useAuthStore((s) => s.usuario);
  const setUsuario = useAuthStore((s) => s.setUsuario);
  const logout = useAuthStore((s) => s.logout);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const debeCambiar = usuario?.debeCambiarPassword;

  const onFinish = async (values: { actual: string; nuevo: string; confirmar: string }) => {
    if (values.nuevo !== values.confirmar) {
      setError('La confirmacion no coincide');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      await authApi.cambiarPassword(values.actual, values.nuevo);
      setSuccess(true);
      if (usuario) setUsuario({ ...usuario, debeCambiarPassword: false });
      setTimeout(() => navigate('/', { replace: true }), 1500);
    } catch (e: any) {
      setError(e?.response?.data?.message || 'No se pudo cambiar la contrasena');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Layout style={{ minHeight: '100vh', background: '#f0f2f5' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', padding: 24, minHeight: '100vh' }}>
        <Card style={{ width: '100%', maxWidth: 460 }}>
          <Space direction="vertical" size="large" style={{ width: '100%' }}>
            <div>
              <Title level={3} style={{ marginBottom: 4 }}>Cambiar contrasena</Title>
              {debeCambiar && (
                <Alert type="warning" message="Debes cambiar tu contrasena antes de continuar"
                       showIcon style={{ marginTop: 12 }} />
              )}
            </div>

            {error && <Alert type="error" message={error} showIcon closable onClose={() => setError(null)} />}
            {success && <Alert type="success" message="Contrasena actualizada correctamente" showIcon />}

            <Form layout="vertical" onFinish={onFinish} size="large" autoComplete="off">
              <Form.Item name="actual" label="Contrasena actual" rules={[{ required: true, message: 'Requerido' }]}>
                <Input.Password prefix={<LockOutlined />} />
              </Form.Item>
              <Form.Item name="nuevo" label="Nueva contrasena"
                         rules={[{ required: true, message: 'Requerido' }, { min: 8, message: 'Minimo 8 caracteres' }]}>
                <Input.Password prefix={<LockOutlined />} />
              </Form.Item>
              <Form.Item name="confirmar" label="Confirmar nueva contrasena" rules={[{ required: true, message: 'Requerido' }]}>
                <Input.Password prefix={<LockOutlined />} />
              </Form.Item>
              <Form.Item style={{ marginBottom: 8 }}>
                <Button type="primary" htmlType="submit" block loading={loading}>Cambiar contrasena</Button>
              </Form.Item>

              {!debeCambiar && (
                <Button type="link" icon={<ArrowLeftOutlined />} onClick={() => navigate(-1)} block>Volver</Button>
              )}
              {debeCambiar && (
                <Button type="link" onClick={() => { logout(); navigate('/login'); }} block>Cerrar sesion</Button>
              )}
            </Form>
          </Space>
        </Card>
      </div>
    </Layout>
  );
};
