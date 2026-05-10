import { http } from './http';
import type {
  ApiResponse, Page,
  StockDetalle, KardexLinea, MovimientoDetalle, TomaFisica, TomaFisicaLinea,
} from '../types';

// ============ STOCK ============
export const stockApi = {
  porProducto: async (productoId: number): Promise<StockDetalle[]> =>
    (await http.get<ApiResponse<StockDetalle[]>>(`/stock/producto/${productoId}`)).data.data,
  porBodega: async (bodegaId: number, soloConStock = false): Promise<StockDetalle[]> =>
    (await http.get<ApiResponse<StockDetalle[]>>(`/stock/bodega/${bodegaId}`, { params: { soloConStock } })).data.data,
  stockBajo: async (bodegaId: number): Promise<StockDetalle[]> =>
    (await http.get<ApiResponse<StockDetalle[]>>(`/stock/bodega/${bodegaId}/stock-bajo`)).data.data,
  totalProducto: async (productoId: number): Promise<number> =>
    (await http.get<ApiResponse<number>>(`/stock/producto/${productoId}/total`)).data.data,
};

// ============ KARDEX ============
export const kardexApi = {
  consultar: async (productoId: number, bodegaId?: number, desde?: string, hasta?: string,
                      page = 0, size = 50): Promise<Page<KardexLinea>> =>
    (await http.get<ApiResponse<Page<KardexLinea>>>(`/kardex/producto/${productoId}`, {
      params: { bodegaId, desde, hasta, page, size },
    })).data.data,
};

// ============ MOVIMIENTOS ============
export const movimientosApi = {
  buscar: async (tipo?: string, estado?: string, bodegaId?: number,
                   page = 0, size = 20): Promise<Page<MovimientoDetalle>> =>
    (await http.get<ApiResponse<Page<MovimientoDetalle>>>('/inventario/movimientos', {
      params: { tipo, estado, bodegaId, page, size },
    })).data.data,
  obtener: async (id: number): Promise<MovimientoDetalle> =>
    (await http.get<ApiResponse<MovimientoDetalle>>(`/inventario/movimientos/${id}`)).data.data,
  ajuste: async (req: any): Promise<MovimientoDetalle> =>
    (await http.post<ApiResponse<MovimientoDetalle>>('/inventario/movimientos/ajuste', req)).data.data,
  transferencia: async (req: any): Promise<MovimientoDetalle> =>
    (await http.post<ApiResponse<MovimientoDetalle>>('/inventario/movimientos/transferencia', req)).data.data,
};

// ============ TOMA FISICA ============
export const tomaFisicaApi = {
  listar: async (estado?: string): Promise<TomaFisica[]> =>
    (await http.get<ApiResponse<TomaFisica[]>>('/inventario/toma-fisica', { params: { estado } })).data.data,
  obtener: async (id: number): Promise<TomaFisica> =>
    (await http.get<ApiResponse<TomaFisica>>(`/inventario/toma-fisica/${id}`)).data.data,
  lineas: async (id: number): Promise<TomaFisicaLinea[]> =>
    (await http.get<ApiResponse<TomaFisicaLinea[]>>(`/inventario/toma-fisica/${id}/lineas`)).data.data,
  abrir: async (req: any): Promise<TomaFisica> =>
    (await http.post<ApiResponse<TomaFisica>>('/inventario/toma-fisica', req)).data.data,
  conteo: async (id: number, req: any): Promise<TomaFisicaLinea> =>
    (await http.post<ApiResponse<TomaFisicaLinea>>(`/inventario/toma-fisica/${id}/conteo`, req)).data.data,
  cerrar: async (id: number): Promise<TomaFisica> =>
    (await http.post<ApiResponse<TomaFisica>>(`/inventario/toma-fisica/${id}/cerrar`)).data.data,
  anular: async (id: number): Promise<void> => {
    await http.post(`/inventario/toma-fisica/${id}/anular`);
  },
};
