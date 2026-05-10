import { Form, Input, Select, Row, Col } from 'antd';

const TIPOS_ID = [
  { value: '04', label: '04 - RUC' },
  { value: '05', label: '05 - Cedula' },
  { value: '06', label: '06 - Pasaporte' },
  { value: '07', label: '07 - Consumidor final' },
  { value: '08', label: '08 - Identificacion exterior' },
];

interface Props {
  /** Si es edicion, ocultar tipoIdentificacion e identificacion (que son inmutables) */
  modoEdicion?: boolean;
  /** Prefijo de los campos (ej. 'persona' para envolver en object) */
  prefijo?: string;
}

const path = (prefijo: string | undefined, name: string) =>
  prefijo ? [prefijo, name] : name;

export const PersonaFields = ({ modoEdicion = false, prefijo }: Props) => {
  return (
    <>
      {!modoEdicion && (
        <Row gutter={12}>
          <Col span={10}>
            <Form.Item name={path(prefijo, 'tipoIdentificacion')} label="Tipo identificacion"
                       rules={[{ required: true }]} initialValue="05">
              <Select options={TIPOS_ID} />
            </Form.Item>
          </Col>
          <Col span={14}>
            <Form.Item name={path(prefijo, 'identificacion')} label="Identificacion"
                       rules={[{ required: true, max: 20 }]}>
              <Input placeholder="0102030405" />
            </Form.Item>
          </Col>
        </Row>
      )}
      <Form.Item name={path(prefijo, 'razonSocial')} label="Razon social / Nombre"
                 rules={[{ required: true, max: 300 }]}>
        <Input />
      </Form.Item>
      <Form.Item name={path(prefijo, 'nombreComercial')} label="Nombre comercial">
        <Input />
      </Form.Item>
      <Row gutter={12}>
        <Col span={12}>
          <Form.Item name={path(prefijo, 'email')} label="Email"
                     rules={[{ type: 'email' }]}>
            <Input />
          </Form.Item>
        </Col>
        <Col span={12}>
          <Form.Item name={path(prefijo, 'telefono')} label="Telefono">
            <Input />
          </Form.Item>
        </Col>
      </Row>
      <Row gutter={12}>
        <Col span={12}>
          <Form.Item name={path(prefijo, 'celular')} label="Celular">
            <Input />
          </Form.Item>
        </Col>
        <Col span={12}>
          <Form.Item name={path(prefijo, 'ciudad')} label="Ciudad">
            <Input />
          </Form.Item>
        </Col>
      </Row>
      <Form.Item name={path(prefijo, 'direccion')} label="Direccion">
        <Input />
      </Form.Item>
      <Form.Item name={path(prefijo, 'provincia')} label="Provincia">
        <Input />
      </Form.Item>
    </>
  );
};
