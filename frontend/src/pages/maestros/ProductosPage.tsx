import { useEffect, useState } from 'react';
import {
  Card, Table, Button, Modal, Form, Input, InputNumber, Select, Switch, Tabs, Row, Col,
  message, Tag, Space, Popconfirm, Typography, Tooltip, Drawer, Descriptions, List, Empty,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, EyeOutlined, AppstoreOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import {
  productosApi, marcasProductoApi, categoriasProductoApi, unidadesMedidaApi, vehiculosApi,
} from '../../api/maestros';
import { catalogosApi } from '../../api/configuracion';
import { PermissionGate } from '../../components/auth/PermissionGate';
import type {
  Producto, MarcaProducto, CategoriaProducto, UnidadMedida, MarcaVehiculo, ModeloVehiculo,
  CodigoAlterno, CompatibilidadVehicular, CatalogoItem, Page,
} from '../../types';

const { Title, Text } = Typography;

const TIPOS_CODIGO_ALTERNO = [
  { value: 'OEM',        label: 'OEM' },
  { value: 'FABRICANTE', label: 'Fabricante' },
  { value: 'ANTIGUO',    label: 'Codigo antiguo' },
  { value: 'PROVEEDOR',  label: 'Codigo proveedor' },
];

export const ProductosPage = () => {
  const [data, setData] = useState<Page<Producto>>({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  const [loading, setLoading] = useState(false);

  // Filtros
  const [q, setQ] = useState('');
  const [marcaId, setMarcaId] = useState<number | undefined>();
  const [categoriaId, setCategoriaId] = useState<number | undefined>();
  const [soloActivos, setSoloActivos] = useState(true);
  const [page, setPage] = useState(0);

  // Catalogos
  const [marcas, setMarcas] = useState<MarcaProducto[]>([]);
  const [categorias, setCategorias] = useState<CategoriaProducto[]>([]);
  const [unidades, setUnidades] = useState<UnidadMedida[]>([]);
  const [tarifasIva, setTarifasIva] = useState<CatalogoItem[]>([]);
  const [marcasVeh, setMarcasVeh] = useState<MarcaVehiculo[]>([]);

  // Modal CRUD
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Producto | null>(null);
  const [form] = Form.useForm();

  // Drawer detalle
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [productoSel, setProductoSel] = useState<Producto | null>(null);
  const [codigosAlt, setCodigosAlt] = useState<CodigoAlterno[]>([]);
  const [compats, setCompats] = useState<CompatibilidadVehicular[]>([]);

  // Sub-modales
  const [openCodigoAlt, setOpenCodigoAlt] = useState(false);
  const [formCodigoAlt] = Form.useForm();
  const [openCompat, setOpenCompat] = useState(false);
  const [formCompat] = Form.useForm();
  const [marcaVehSel, setMarcaVehSel] = useState<number | undefined>();
  const [modelosVeh, setModelosVeh] = useState<ModeloVehiculo[]>([]);

  const cargarCatalogos = async () => {
    try {
      const [m, c, u, ti, mv] = await Promise.all([
        marcasProductoApi.listar(),
        categoriasProductoApi.listar(),
        unidadesMedidaApi.listar(),
        catalogosApi.tarifasImpuesto(),
        vehiculosApi.listarMarcas(),
      ]);
      setMarcas(m); setCategorias(c); setUnidades(u);
      setTarifasIva(ti.filter((t: any) => t.tipoImpuesto === '2')); // IVA
      setMarcasVeh(mv);
    } catch (e: any) { message.error('Error cargando catalogos'); }
  };

  const cargar = async () => {
    setLoading(true);
    try { setData(await productosApi.buscar({ q, marcaId, categoriaId, soloActivos, page, size: 20 })); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { cargarCatalogos(); }, []);
  useEffect(() => { cargar(); }, [page]);

  const buscar = () => { setPage(0); cargar(); };

  const abrirCrear = () => { setEditing(null); setOpen(true); form.resetFields(); };

  const abrirEditar = (p: Producto) => {
    setEditing(p); setOpen(true); form.setFieldsValue(p);
  };

  const guardar = async () => {
    const v = await form.validateFields();
    try {
      if (editing) await productosApi.editar(editing.id, v);
      else await productosApi.crear(v);
      message.success(editing ? 'Producto actualizado' : 'Producto creado');
      setOpen(false); cargar();
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminar = async (id: number) => {
    try { await productosApi.eliminar(id); message.success('Eliminado'); cargar(); }
    catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // === Drawer detalle ===
  const verDetalle = async (p: Producto) => {
    setProductoSel(p); setDrawerOpen(true);
    try {
      const [ca, co] = await Promise.all([
        productosApi.listarCodigos(p.id),
        productosApi.listarCompatibilidad(p.id),
      ]);
      setCodigosAlt(ca); setCompats(co);
    } catch (e: any) { message.error('Error al cargar detalle'); }
  };

  const agregarCodigoAlt = async () => {
    if (!productoSel) return;
    const v = await formCodigoAlt.validateFields();
    try {
      await productosApi.agregarCodigo(productoSel.id, v);
      message.success('Agregado');
      setOpenCodigoAlt(false); formCodigoAlt.resetFields();
      setCodigosAlt(await productosApi.listarCodigos(productoSel.id));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminarCodigoAlt = async (id: number) => {
    try {
      await productosApi.eliminarCodigo(id);
      if (productoSel) setCodigosAlt(await productosApi.listarCodigos(productoSel.id));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  // Compatibilidad: cuando cambia marca, cargar modelos
  useEffect(() => {
    if (marcaVehSel) {
      vehiculosApi.listarModelos(marcaVehSel).then(setModelosVeh);
      formCompat.setFieldsValue({ modeloId: undefined });
    } else { setModelosVeh([]); }
  }, [marcaVehSel]);

  const agregarCompat = async () => {
    if (!productoSel) return;
    const v = await formCompat.validateFields();
    try {
      await productosApi.agregarCompatibilidad(productoSel.id, v);
      message.success('Compatibilidad agregada');
      setOpenCompat(false); formCompat.resetFields(); setMarcaVehSel(undefined);
      setCompats(await productosApi.listarCompatibilidad(productoSel.id));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const eliminarCompat = async (id: number) => {
    try {
      await productosApi.eliminarCompatibilidad(id);
      if (productoSel) setCompats(await productosApi.listarCompatibilidad(productoSel.id));
    } catch (e: any) { message.error(e?.response?.data?.message || 'Error'); }
  };

  const marcaNombre = (id?: number) => id ? marcas.find(m => m.id === id)?.nombre || '-' : '-';
  const categoriaNombre = (id?: number) => id ? categorias.find(c => c.id === id)?.nombre || '-' : '-';
  const unidadCodigo = (id: number) => unidades.find(u => u.id === id)?.codigo || '-';

  const columns: ColumnsType<Producto> = [
    { title: 'Codigo', dataIndex: 'codigo', width: 120, render: (v) => <Text code>{v}</Text> },
    { title: 'Nombre', dataIndex: 'nombre' },
    { title: 'Marca', key: 'm', width: 120, render: (_, p) => marcaNombre(p.marcaId) },
    { title: 'Categoria', key: 'c', width: 130, render: (_, p) => categoriaNombre(p.categoriaId) },
    { title: 'Und', key: 'u', width: 70, render: (_, p) => unidadCodigo(p.unidadMedidaId) },
    { title: 'P. Minorista', dataIndex: 'precioMinorista', width: 110,
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'P. Mayorista', dataIndex: 'precioMayorista', width: 110,
      render: (v: number) => `$${Number(v).toFixed(2)}` },
    { title: 'Estado', key: 'e', width: 90,
      render: (_, p) => p.activo ? <Tag color="green">Activo</Tag> : <Tag>Inactivo</Tag> },
    { title: 'Acciones', key: 'a', width: 140,
      render: (_, p) => (
        <Space>
          <Tooltip title="Ver detalle"><Button size="small" icon={<EyeOutlined />} onClick={() => verDetalle(p)} /></Tooltip>
          <PermissionGate permiso="PRODUCTO_GESTIONAR">
            <Tooltip title="Editar"><Button size="small" icon={<EditOutlined />} onClick={() => abrirEditar(p)} /></Tooltip>
            <Popconfirm title="Eliminar?" onConfirm={() => eliminar(p.id)} okText="Si" cancelText="No"
                        okButtonProps={{ danger: true }}>
              <Button size="small" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </PermissionGate>
        </Space>
      )},
  ];

  return (
    <div>
      <Title level={2}><AppstoreOutlined /> Productos</Title>

      <Card extra={
        <PermissionGate permiso="PRODUCTO_GESTIONAR">
          <Button type="primary" icon={<PlusOutlined />} onClick={abrirCrear}>Nuevo producto</Button>
        </PermissionGate>
      }>
        <Row gutter={12} style={{ marginBottom: 16 }}>
          <Col span={8}>
            <Input placeholder="Buscar (codigo, nombre, fabricante)" value={q}
                   onChange={(e) => setQ(e.target.value)} onPressEnter={buscar}
                   prefix={<SearchOutlined />} allowClear />
          </Col>
          <Col span={5}>
            <Select placeholder="Marca" value={marcaId} onChange={setMarcaId} allowClear style={{ width: '100%' }}
                    options={marcas.map(m => ({ value: m.id, label: m.nombre }))} />
          </Col>
          <Col span={5}>
            <Select placeholder="Categoria" value={categoriaId} onChange={setCategoriaId} allowClear style={{ width: '100%' }}
                    options={categorias.map(c => ({ value: c.id, label: c.nombre }))} />
          </Col>
          <Col span={3}>
            <Space>
              <Switch checked={soloActivos} onChange={setSoloActivos} />
              <Text>Solo activos</Text>
            </Space>
          </Col>
          <Col span={3}>
            <Button onClick={buscar} type="primary" ghost block>Filtrar</Button>
          </Col>
        </Row>

        <Table rowKey="id" columns={columns} dataSource={data.content} loading={loading}
               pagination={{
                 current: data.number + 1, pageSize: data.size, total: data.totalElements,
                 onChange: (p) => setPage(p - 1), showSizeChanger: false,
               }} />
      </Card>

      {/* Modal CRUD */}
      <Modal title={editing ? `Editar ${editing.codigo}` : 'Nuevo producto'} open={open}
             onOk={guardar} onCancel={() => setOpen(false)} destroyOnClose width={800}>
        <Form form={form} layout="vertical" initialValues={{
          controlaStock: true, permiteDecimales: false, costoPromedio: 0,
          precioMinorista: 0, precioMayorista: 0, precioEspecial: 0,
          stockMinimo: 0, stockMaximo: 0,
        }}>
          <Tabs items={[
            {
              key: 'datos', label: 'Datos generales',
              children: (
                <>
                  <Row gutter={12}>
                    <Col span={8}>
                      {!editing && (
                        <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 50 }]}>
                          <Input placeholder="P001" />
                        </Form.Item>
                      )}
                    </Col>
                    <Col span={8}>
                      <Form.Item name="codigoBarras" label="Codigo de barras">
                        <Input />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="codigoFabricante" label="Codigo fabricante">
                        <Input />
                      </Form.Item>
                    </Col>
                  </Row>
                  <Form.Item name="nombre" label="Nombre" rules={[{ required: true, max: 300 }]}>
                    <Input />
                  </Form.Item>
                  <Form.Item name="descripcion" label="Descripcion">
                    <Input.TextArea rows={2} />
                  </Form.Item>
                  <Row gutter={12}>
                    <Col span={8}>
                      <Form.Item name="marcaId" label="Marca">
                        <Select allowClear options={marcas.map(m => ({ value: m.id, label: m.nombre }))} />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="categoriaId" label="Categoria">
                        <Select allowClear options={categorias.map(c => ({ value: c.id, label: c.nombre }))} />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="unidadMedidaId" label="Unidad" rules={[{ required: true }]}>
                        <Select options={unidades.map(u => ({ value: u.id, label: `${u.codigo} - ${u.nombre}` }))} />
                      </Form.Item>
                    </Col>
                  </Row>
                  <Row gutter={12}>
                    <Col span={8}>
                      <Form.Item name="controlaStock" label="Controla stock" valuePropName="checked"><Switch /></Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="permiteDecimales" label="Permite decimales" valuePropName="checked"><Switch /></Form.Item>
                    </Col>
                    {editing && (
                      <Col span={8}>
                        <Form.Item name="activo" label="Activo" valuePropName="checked"><Switch /></Form.Item>
                      </Col>
                    )}
                  </Row>
                </>
              ),
            },
            {
              key: 'precios', label: 'Precios e impuestos',
              children: (
                <>
                  <Row gutter={12}>
                    <Col span={8}>
                      {!editing && (
                        <Form.Item name="costoPromedio" label="Costo inicial">
                          <InputNumber style={{ width: '100%' }} min={0} step={0.01} prefix="$" />
                        </Form.Item>
                      )}
                    </Col>
                    <Col span={8}>
                      <Form.Item name="ivaTarifaId" label="IVA">
                        <Select allowClear options={tarifasIva.map((t: any) => ({ value: t.id, label: t.descripcion }))} />
                      </Form.Item>
                    </Col>
                  </Row>
                  <Row gutter={12}>
                    <Col span={8}>
                      <Form.Item name="precioMinorista" label="P. Minorista">
                        <InputNumber style={{ width: '100%' }} min={0} step={0.01} prefix="$" />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="precioMayorista" label="P. Mayorista">
                        <InputNumber style={{ width: '100%' }} min={0} step={0.01} prefix="$" />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="precioEspecial" label="P. Especial">
                        <InputNumber style={{ width: '100%' }} min={0} step={0.01} prefix="$" />
                      </Form.Item>
                    </Col>
                  </Row>
                </>
              ),
            },
            {
              key: 'stock', label: 'Stock',
              children: (
                <>
                  <Row gutter={12}>
                    <Col span={12}>
                      <Form.Item name="stockMinimo" label="Stock minimo">
                        <InputNumber style={{ width: '100%' }} min={0} step={1} />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item name="stockMaximo" label="Stock maximo">
                        <InputNumber style={{ width: '100%' }} min={0} step={1} />
                      </Form.Item>
                    </Col>
                  </Row>
                  <Form.Item name="observaciones" label="Observaciones">
                    <Input.TextArea rows={3} />
                  </Form.Item>
                </>
              ),
            },
          ]} />
        </Form>
      </Modal>

      {/* Drawer detalle: codigos alternos + compatibilidad */}
      <Drawer title={productoSel ? `${productoSel.codigo} - ${productoSel.nombre}` : ''}
              open={drawerOpen} onClose={() => setDrawerOpen(false)} width={700}>
        {productoSel && (
          <>
            <Descriptions column={2} size="small" bordered style={{ marginBottom: 24 }}>
              <Descriptions.Item label="Marca">{marcaNombre(productoSel.marcaId)}</Descriptions.Item>
              <Descriptions.Item label="Categoria">{categoriaNombre(productoSel.categoriaId)}</Descriptions.Item>
              <Descriptions.Item label="Cod. fabricante">{productoSel.codigoFabricante || '-'}</Descriptions.Item>
              <Descriptions.Item label="Cod. barras">{productoSel.codigoBarras || '-'}</Descriptions.Item>
              <Descriptions.Item label="Costo">${Number(productoSel.costoPromedio).toFixed(4)}</Descriptions.Item>
              <Descriptions.Item label="P. Minorista">${Number(productoSel.precioMinorista).toFixed(2)}</Descriptions.Item>
            </Descriptions>

            <Tabs items={[
              {
                key: 'cod', label: `Codigos alternos (${codigosAlt.length})`,
                children: (
                  <>
                    <PermissionGate permiso="PRODUCTO_GESTIONAR">
                      <Button type="primary" size="small" icon={<PlusOutlined />}
                              onClick={() => setOpenCodigoAlt(true)} style={{ marginBottom: 12 }}>
                        Agregar codigo alterno
                      </Button>
                    </PermissionGate>
                    {codigosAlt.length === 0 ? <Empty description="Sin codigos alternos" /> : (
                      <List dataSource={codigosAlt} renderItem={(c) => (
                        <List.Item actions={[
                          <PermissionGate permiso="PRODUCTO_GESTIONAR" key="d">
                            <Popconfirm title="Eliminar?" onConfirm={() => eliminarCodigoAlt(c.id)}>
                              <Button size="small" icon={<DeleteOutlined />} danger />
                            </Popconfirm>
                          </PermissionGate>,
                        ]}>
                          <List.Item.Meta
                            title={<><Tag color="blue">{c.tipo}</Tag><Text code>{c.codigo}</Text></>}
                            description={c.descripcion} />
                        </List.Item>
                      )} />
                    )}
                  </>
                ),
              },
              {
                key: 'comp', label: `Compatibilidad (${compats.length})`,
                children: (
                  <>
                    <PermissionGate permiso="PRODUCTO_GESTIONAR">
                      <Button type="primary" size="small" icon={<PlusOutlined />}
                              onClick={() => setOpenCompat(true)} style={{ marginBottom: 12 }}>
                        Agregar compatibilidad
                      </Button>
                    </PermissionGate>
                    {compats.length === 0 ? <Empty description="Sin compatibilidad registrada" /> : (
                      <List dataSource={compats} renderItem={(c) => (
                        <List.Item actions={[
                          <PermissionGate permiso="PRODUCTO_GESTIONAR" key="d">
                            <Popconfirm title="Eliminar?" onConfirm={() => eliminarCompat(c.id)}>
                              <Button size="small" icon={<DeleteOutlined />} danger />
                            </Popconfirm>
                          </PermissionGate>,
                        ]}>
                          <List.Item.Meta
                            title={`${c.marcaNombre} ${c.modeloNombre}`}
                            description={
                              (c.anioDesde || c.anioHasta)
                                ? `${c.anioDesde || '?'} - ${c.anioHasta || '?'}${c.observaciones ? ' | ' + c.observaciones : ''}`
                                : (c.observaciones || 'Todos los años')
                            } />
                        </List.Item>
                      )} />
                    )}
                  </>
                ),
              },
            ]} />
          </>
        )}
      </Drawer>

      {/* Modal codigo alterno */}
      <Modal title="Agregar codigo alterno" open={openCodigoAlt}
             onOk={agregarCodigoAlt} onCancel={() => setOpenCodigoAlt(false)} destroyOnClose>
        <Form form={formCodigoAlt} layout="vertical">
          <Form.Item name="tipo" label="Tipo" rules={[{ required: true }]}>
            <Select options={TIPOS_CODIGO_ALTERNO} />
          </Form.Item>
          <Form.Item name="codigo" label="Codigo" rules={[{ required: true, max: 80 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="descripcion" label="Descripcion (opcional)">
            <Input />
          </Form.Item>
        </Form>
      </Modal>

      {/* Modal compatibilidad */}
      <Modal title="Agregar compatibilidad vehicular" open={openCompat}
             onOk={agregarCompat} onCancel={() => { setOpenCompat(false); setMarcaVehSel(undefined); }} destroyOnClose>
        <Form form={formCompat} layout="vertical">
          <Form.Item label="Marca de vehiculo" required>
            <Select placeholder="Selecciona marca" value={marcaVehSel} onChange={setMarcaVehSel}
                    options={marcasVeh.map(m => ({ value: m.id, label: m.nombre }))} />
          </Form.Item>
          <Form.Item name="modeloId" label="Modelo" rules={[{ required: true }]}>
            <Select placeholder="Selecciona modelo" disabled={!marcaVehSel}
                    options={modelosVeh.map(m => ({ value: m.id, label: m.nombre }))} />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="anioDesde" label="Año desde">
                <InputNumber style={{ width: '100%' }} min={1950} max={2100} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="anioHasta" label="Año hasta">
                <InputNumber style={{ width: '100%' }} min={1950} max={2100} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="observaciones" label="Observaciones">
            <Input />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};
