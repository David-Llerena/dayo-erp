import { http } from './http';
import type {
  ApiResponse, Page,
  Cliente, Proveedor, Vendedor,
  MarcaProducto, CategoriaProducto, CategoriaNodo, UnidadMedida,
  Producto, CodigoAlterno, CompatibilidadVehicular,
  MarcaVehiculo, ModeloVehiculo,
} from '../types';

// ============ CLIENTES ============
export const clientesApi = {
  buscar: async (q?: string, page = 0, size = 20): Promise<Page<Cliente>> =>
    (await http.get<ApiResponse<Page<Cliente>>>('/clientes', { params: { q, page, size } })).data.data,
  obtener: async (id: number): Promise<Cliente> =>
    (await http.get<ApiResponse<Cliente>>(`/clientes/${id}`)).data.data,
  crear: async (req: any): Promise<Cliente> =>
    (await http.post<ApiResponse<Cliente>>('/clientes', req)).data.data,
  editar: async (id: number, req: any): Promise<Cliente> =>
    (await http.put<ApiResponse<Cliente>>(`/clientes/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/clientes/${id}`);
  },
};

// ============ PROVEEDORES ============
export const proveedoresApi = {
  buscar: async (q?: string, page = 0, size = 20): Promise<Page<Proveedor>> =>
    (await http.get<ApiResponse<Page<Proveedor>>>('/proveedores', { params: { q, page, size } })).data.data,
  obtener: async (id: number): Promise<Proveedor> =>
    (await http.get<ApiResponse<Proveedor>>(`/proveedores/${id}`)).data.data,
  crear: async (req: any): Promise<Proveedor> =>
    (await http.post<ApiResponse<Proveedor>>('/proveedores', req)).data.data,
  editar: async (id: number, req: any): Promise<Proveedor> =>
    (await http.put<ApiResponse<Proveedor>>(`/proveedores/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/proveedores/${id}`);
  },
};

// ============ VENDEDORES ============
export const vendedoresApi = {
  listar: async (): Promise<Vendedor[]> =>
    (await http.get<ApiResponse<Vendedor[]>>('/vendedores')).data.data,
  crear: async (req: any): Promise<Vendedor> =>
    (await http.post<ApiResponse<Vendedor>>('/vendedores', req)).data.data,
  editar: async (id: number, req: any): Promise<Vendedor> =>
    (await http.put<ApiResponse<Vendedor>>(`/vendedores/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/vendedores/${id}`);
  },
};

// ============ MARCAS PRODUCTO ============
export const marcasProductoApi = {
  listar: async (): Promise<MarcaProducto[]> =>
    (await http.get<ApiResponse<MarcaProducto[]>>('/marcas-producto')).data.data,
  crear: async (req: Partial<MarcaProducto>): Promise<MarcaProducto> =>
    (await http.post<ApiResponse<MarcaProducto>>('/marcas-producto', req)).data.data,
  editar: async (id: number, req: Partial<MarcaProducto>): Promise<MarcaProducto> =>
    (await http.put<ApiResponse<MarcaProducto>>(`/marcas-producto/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/marcas-producto/${id}`);
  },
};

// ============ CATEGORIAS PRODUCTO ============
export const categoriasProductoApi = {
  listar: async (): Promise<CategoriaProducto[]> =>
    (await http.get<ApiResponse<CategoriaProducto[]>>('/categorias-producto')).data.data,
  arbol: async (): Promise<CategoriaNodo[]> =>
    (await http.get<ApiResponse<CategoriaNodo[]>>('/categorias-producto/arbol')).data.data,
  crear: async (req: Partial<CategoriaProducto>): Promise<CategoriaProducto> =>
    (await http.post<ApiResponse<CategoriaProducto>>('/categorias-producto', req)).data.data,
  editar: async (id: number, req: Partial<CategoriaProducto>): Promise<CategoriaProducto> =>
    (await http.put<ApiResponse<CategoriaProducto>>(`/categorias-producto/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/categorias-producto/${id}`);
  },
};

// ============ UNIDADES MEDIDA ============
export const unidadesMedidaApi = {
  listar: async (): Promise<UnidadMedida[]> =>
    (await http.get<ApiResponse<UnidadMedida[]>>('/unidades-medida')).data.data,
  crear: async (req: Partial<UnidadMedida>): Promise<UnidadMedida> =>
    (await http.post<ApiResponse<UnidadMedida>>('/unidades-medida', req)).data.data,
  editar: async (id: number, req: Partial<UnidadMedida>): Promise<UnidadMedida> =>
    (await http.put<ApiResponse<UnidadMedida>>(`/unidades-medida/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/unidades-medida/${id}`);
  },
};

// ============ PRODUCTOS ============
export interface ProductoFiltro {
  q?: string;
  marcaId?: number;
  categoriaId?: number;
  soloActivos?: boolean;
  page?: number;
  size?: number;
}

export const productosApi = {
  buscar: async (filtro: ProductoFiltro = {}): Promise<Page<Producto>> =>
    (await http.get<ApiResponse<Page<Producto>>>('/productos', { params: filtro })).data.data,
  obtener: async (id: number): Promise<Producto> =>
    (await http.get<ApiResponse<Producto>>(`/productos/${id}`)).data.data,
  obtenerPorCodigo: async (codigo: string): Promise<Producto> =>
    (await http.get<ApiResponse<Producto>>(`/productos/codigo/${codigo}`)).data.data,
  crear: async (req: any): Promise<Producto> =>
    (await http.post<ApiResponse<Producto>>('/productos', req)).data.data,
  editar: async (id: number, req: any): Promise<Producto> =>
    (await http.put<ApiResponse<Producto>>(`/productos/${id}`, req)).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/productos/${id}`);
  },

  // Codigos alternos
  listarCodigos: async (productoId: number): Promise<CodigoAlterno[]> =>
    (await http.get<ApiResponse<CodigoAlterno[]>>(`/productos/${productoId}/codigos-alternos`)).data.data,
  agregarCodigo: async (productoId: number, req: any): Promise<CodigoAlterno> =>
    (await http.post<ApiResponse<CodigoAlterno>>(`/productos/${productoId}/codigos-alternos`, req)).data.data,
  eliminarCodigo: async (codigoId: number): Promise<void> => {
    await http.delete(`/productos/codigos-alternos/${codigoId}`);
  },

  // Compatibilidad vehicular
  listarCompatibilidad: async (productoId: number): Promise<CompatibilidadVehicular[]> =>
    (await http.get<ApiResponse<CompatibilidadVehicular[]>>(`/productos/${productoId}/compatibilidad`)).data.data,
  agregarCompatibilidad: async (productoId: number, req: any): Promise<CompatibilidadVehicular> =>
    (await http.post<ApiResponse<CompatibilidadVehicular>>(`/productos/${productoId}/compatibilidad`, req)).data.data,
  eliminarCompatibilidad: async (compatId: number): Promise<void> => {
    await http.delete(`/productos/compatibilidad/${compatId}`);
  },
};

// ============ VEHICULOS ============
export const vehiculosApi = {
  listarMarcas: async (): Promise<MarcaVehiculo[]> =>
    (await http.get<ApiResponse<MarcaVehiculo[]>>('/vehiculos/marcas')).data.data,
  listarModelos: async (marcaId: number): Promise<ModeloVehiculo[]> =>
    (await http.get<ApiResponse<ModeloVehiculo[]>>(`/vehiculos/marcas/${marcaId}/modelos`)).data.data,
  crearMarca: async (req: any): Promise<MarcaVehiculo> =>
    (await http.post<ApiResponse<MarcaVehiculo>>('/vehiculos/marcas', req)).data.data,
  editarMarca: async (id: number, req: any): Promise<MarcaVehiculo> =>
    (await http.put<ApiResponse<MarcaVehiculo>>(`/vehiculos/marcas/${id}`, req)).data.data,
  eliminarMarca: async (id: number): Promise<void> => {
    await http.delete(`/vehiculos/marcas/${id}`);
  },
  crearModelo: async (req: any): Promise<ModeloVehiculo> =>
    (await http.post<ApiResponse<ModeloVehiculo>>('/vehiculos/modelos', req)).data.data,
  editarModelo: async (id: number, req: any): Promise<ModeloVehiculo> =>
    (await http.put<ApiResponse<ModeloVehiculo>>(`/vehiculos/modelos/${id}`, req)).data.data,
  eliminarModelo: async (id: number): Promise<void> => {
    await http.delete(`/vehiculos/modelos/${id}`);
  },
};
