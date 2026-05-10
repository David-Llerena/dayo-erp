import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  Card, Button, Form, Input, message, Tag, Space, Typography, Alert, Spin,
  Result, Row, Col, Divider,
} from 'antd';
import {
  CreditCardOutlined, BankOutlined, CheckCircleOutlined, CloseCircleOutlined,
  ClockCircleOutlined, LockOutlined, LoadingOutlined,
} from '@ant-design/icons';
import { pagoPublicoApi } from '../../api/pagos';
import type { InfoPagoPublica, PasarelaPublica } from '../../types';
import dayjs from 'dayjs';

const { Title, Text, Paragraph } = Typography;

const proveedorIcono: Record<string, React.ReactNode> = {
  PAYPHONE:  '📱',
  DATAFAST:  '💳',
  KUSHKI:    '🌐',
  PLACETOPAY:'🏦',
  NUVEI:     '💼',
  PAYPAL:    '🅿️',
  MANUAL:    '🏛️',
};

export const PagoPublicoPage = () => {
  const { token } = useParams<{ token: string }>();
  const [info, setInfo] = useState<InfoPagoPublica | null>(null);
  const [loading, setLoading] = useState(true);
  const [iniciando, setIniciando] = useState(false);
  const [pasarelaSel, setPasarelaSel] = useState<PasarelaPublica | null>(null);
  const [formManual] = Form.useForm();
  const [pagoCompletado, setPagoCompletado] = useState<{ tipo: 'redireccion' | 'manual' | 'error'; mensaje: string } | null>(null);

  useEffect(() => {
    if (!token) return;
    cargarInfo();
  }, [token]);

  const cargarInfo = async () => {
    if (!token) return;
    setLoading(true);
    try {
      const i = await pagoPublicoApi.info(token);
      setInfo(i);
    } catch (e: any) {
      message.error(e?.response?.data?.message || 'Link invalido o expirado');
    } finally { setLoading(false); }
  };

  const iniciarPago = async (pasarela: PasarelaPublica) => {
    if (!token) return;
    if (pasarela.proveedor === 'MANUAL') {
      setPasarelaSel(pasarela);
      return;
    }
    setIniciando(true);
    try {
      const r = await pagoPublicoApi.iniciar(token, pasarela.id);
      // En produccion redirigir a la URL de la pasarela
      // En simulacion, mostrar info de exito
      if (r.urlRedireccion && r.urlRedireccion.startsWith('http')) {
        window.location.href = r.urlRedireccion;
      } else {
        setPagoCompletado({
          tipo: 'redireccion',
          mensaje: `Pago iniciado en ${pasarela.nombre}. En produccion serias redirigido a la pasarela. ID: ${r.paymentId}`,
        });
      }
    } catch (e: any) {
      setPagoCompletado({
        tipo: 'error',
        mensaje: e?.response?.data?.message || 'Error iniciando el pago',
      });
    } finally { setIniciando(false); }
  };

  const reportarManual = async () => {
    if (!token) return;
    const v = await formManual.validateFields();
    setIniciando(true);
    try {
      await pagoPublicoApi.reportarManual(token, v.referencia, v.observacion);
      setPagoCompletado({
        tipo: 'manual',
        mensaje: 'Hemos recibido tu reporte. El comercio validara tu transferencia y te notificara cuando se confirme.',
      });
    } catch (e: any) {
      setPagoCompletado({
        tipo: 'error',
        mensaje: e?.response?.data?.message || 'Error reportando el pago',
      });
    } finally { setIniciando(false); }
  };

  if (loading) {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 480, textAlign: 'center', padding: 40 }}>
          <Spin indicator={<LoadingOutlined style={{ fontSize: 48 }} spin />} />
          <Paragraph style={{ marginTop: 16 }} type="secondary">Cargando informacion del pago...</Paragraph>
        </Card>
      </div>
    );
  }

  if (!info) {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 480 }}>
          <Result status="error" title="Link no valido"
                  subTitle="El link de pago no existe o ya no esta disponible." />
        </Card>
      </div>
    );
  }

  if (pagoCompletado) {
    const status = pagoCompletado.tipo === 'manual' ? 'success'
                 : pagoCompletado.tipo === 'redireccion' ? 'info' : 'error';
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 540 }}>
          <Result status={status as any}
                  title={pagoCompletado.tipo === 'manual' ? 'Pago reportado'
                       : pagoCompletado.tipo === 'redireccion' ? 'Pago iniciado'
                       : 'No se pudo procesar'}
                  subTitle={pagoCompletado.mensaje}
                  extra={
                    <Button onClick={() => { setPagoCompletado(null); setPasarelaSel(null); cargarInfo(); }}>
                      Volver
                    </Button>
                  } />
        </Card>
      </div>
    );
  }

  if (info.expirada || info.estado === 'EXPIRADA') {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 480 }}>
          <Result icon={<ClockCircleOutlined style={{ color: '#faad14' }} />}
                  title="Link expirado"
                  subTitle="Este link de pago ha expirado. Solicita uno nuevo al comercio." />
        </Card>
      </div>
    );
  }

  if (info.estado === 'APROBADA') {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 480 }}>
          <Result icon={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
                  title="Pago completado"
                  subTitle="Este pago ya fue procesado correctamente. Gracias!" />
        </Card>
      </div>
    );
  }

  if (info.estado === 'ANULADA' || info.estado === 'RECHAZADA') {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 480 }}>
          <Result icon={<CloseCircleOutlined style={{ color: '#ff4d4f' }} />}
                  title="Pago no disponible"
                  subTitle="Este link fue anulado o rechazado." />
        </Card>
      </div>
    );
  }

  // Pasarela manual seleccionada -> formulario de reporte
  if (pasarelaSel && pasarelaSel.proveedor === 'MANUAL') {
    return (
      <div style={contenedorEstilo}>
        <Card style={{ width: 540 }}>
          <Title level={4}><BankOutlined /> Transferencia bancaria</Title>
          <Alert type="info" showIcon style={{ marginBottom: 16 }}
                 message="Realiza la transferencia y reporta tu comprobante"
                 description="Una vez que hagas la transferencia, escribe el numero de comprobante o referencia bancaria abajo. El comercio validara y confirmara tu pago." />

          <Card size="small" style={{ background: '#fafafa', marginBottom: 16 }}>
            <Row>
              <Col span={12}><Text type="secondary">Monto a pagar:</Text></Col>
              <Col span={12} style={{ textAlign: 'right' }}>
                <Text strong style={{ fontSize: 20 }}>${Number(info.monto).toFixed(2)}</Text>
              </Col>
            </Row>
            <Row>
              <Col span={12}><Text type="secondary">Concepto:</Text></Col>
              <Col span={12} style={{ textAlign: 'right' }}>{info.descripcion}</Col>
            </Row>
          </Card>

          <Form form={formManual} layout="vertical" onFinish={reportarManual}>
            <Form.Item name="referencia" label="Numero de comprobante / referencia"
                       rules={[{ required: true, max: 100 }]}>
              <Input placeholder="Ej. 123456789 o transferencia del 20/01/2025" size="large" />
            </Form.Item>
            <Form.Item name="observacion" label="Observacion (opcional)">
              <Input.TextArea rows={2} maxLength={1000}
                              placeholder="Datos adicionales que ayuden a identificar el pago" />
            </Form.Item>
            <Space>
              <Button onClick={() => setPasarelaSel(null)}>Volver</Button>
              <Button type="primary" htmlType="submit" loading={iniciando}>
                Reportar pago
              </Button>
            </Space>
          </Form>
        </Card>
      </div>
    );
  }

  // Pantalla principal: seleccionar pasarela
  return (
    <div style={contenedorEstilo}>
      <Card style={{ width: 560 }}>
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <div style={{ textAlign: 'center' }}>
            <LockOutlined style={{ fontSize: 32, color: '#1677ff' }} />
            <Title level={3} style={{ margin: '8px 0 0 0' }}>Pago seguro en linea</Title>
            <Text type="secondary">Selecciona tu metodo de pago preferido</Text>
          </div>

          <Card size="small" style={{ background: '#f0f7ff' }}>
            <Row>
              <Col span={14}>
                <Text type="secondary" style={{ fontSize: 12 }}>Concepto</Text>
                <div>{info.descripcion}</div>
                {info.documentoNumero && (
                  <Tag style={{ marginTop: 4 }}>{info.documentoNumero}</Tag>
                )}
              </Col>
              <Col span={10} style={{ textAlign: 'right' }}>
                <Text type="secondary" style={{ fontSize: 12 }}>Monto a pagar</Text>
                <div style={{ fontSize: 28, fontWeight: 700, color: '#1677ff' }}>
                  ${Number(info.monto).toFixed(2)}
                </div>
                <Text type="secondary" style={{ fontSize: 11 }}>{info.moneda}</Text>
              </Col>
            </Row>
            {info.clienteNombre && (
              <>
                <Divider style={{ margin: '12px 0' }} />
                <Text type="secondary" style={{ fontSize: 12 }}>Cliente: </Text>
                <Text>{info.clienteNombre}</Text>
              </>
            )}
            {info.fechaExpiracion && (
              <div style={{ marginTop: 8 }}>
                <Text type="secondary" style={{ fontSize: 11 }}>
                  <ClockCircleOutlined /> Valido hasta {dayjs(info.fechaExpiracion).format('DD/MM/YYYY HH:mm')}
                </Text>
              </div>
            )}
          </Card>

          {info.pasarelasDisponibles.length === 0 ? (
            <Alert type="warning" showIcon
                   message="No hay metodos de pago disponibles"
                   description="Por favor, contacta al comercio para coordinar el pago." />
          ) : (
            <div>
              <Text strong>Metodos de pago disponibles:</Text>
              <div style={{ marginTop: 12, display: 'flex', flexDirection: 'column', gap: 8 }}>
                {info.pasarelasDisponibles.map(p => (
                  <Card key={p.id} hoverable size="small"
                        onClick={() => !iniciando && iniciarPago(p)}
                        style={{ cursor: iniciando ? 'not-allowed' : 'pointer', opacity: iniciando ? 0.6 : 1 }}>
                    <Row align="middle" gutter={12}>
                      <Col><div style={{ fontSize: 28 }}>{proveedorIcono[p.proveedor] || '💳'}</div></Col>
                      <Col flex="auto">
                        <div style={{ fontWeight: 600 }}>{p.nombre}</div>
                        <Text type="secondary" style={{ fontSize: 12 }}>
                          {p.proveedor === 'MANUAL' ? 'Transferencia bancaria - reporte manual'
                           : `Pago con ${p.proveedor}`}
                          {p.ambiente === 'PRUEBAS' && (
                            <Tag color="orange" style={{ marginLeft: 8 }}>SIMULACION</Tag>
                          )}
                        </Text>
                      </Col>
                      <Col><CreditCardOutlined style={{ fontSize: 18, color: '#999' }} /></Col>
                    </Row>
                  </Card>
                ))}
              </div>
            </div>
          )}

          <Alert type="success" showIcon
                 message="Tu pago es seguro"
                 description="Procesamos los pagos a traves de pasarelas certificadas. No almacenamos tus datos de tarjeta." />
        </Space>
      </Card>
    </div>
  );
};

const contenedorEstilo: React.CSSProperties = {
  minHeight: '100vh',
  background: 'linear-gradient(135deg, #1677ff 0%, #722ed1 100%)',
  display: 'flex', alignItems: 'center', justifyContent: 'center', padding: 20,
};
