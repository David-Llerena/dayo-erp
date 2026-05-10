import { http } from './http';
import type { ApiResponse, Page, Compra, Cxp, PagoCxp } from '../types';

export const comprasApi = {
  buscar: async (proveedorId?: number, estado?: string, bodegaId?: number,
                   page = 0, size = 20): Promise<Page<Compra>> =>
    (await http.get<ApiResponse<Page<Compra>>>('/compras', {
      params: { proveedorId, estado, bodegaId, page, size },
    })).data.data,
  obtener: async (id: number): Promise<Compra> =>
    (await http.get<ApiResponse<Compra>>(`/compras/${id}`)).data.data,
  crear: async (req: any): Promise<Compra> =>
    (await http.post<ApiResponse<Compra>>('/compras', req)).data.data,
  aplicar: async (id: number): Promise<Compra> =>
    (await http.post<ApiResponse<Compra>>(`/compras/${id}/aplicar`)).data.data,
  anular: async (id: number, motivo: string): Promise<Compra> =>
    (await http.post<ApiResponse<Compra>>(`/compras/${id}/anular`, { motivo })).data.data,
  eliminar: async (id: number): Promise<void> => {
    await http.delete(`/compras/${id}`);
  },
};

export const cxpApi = {
  buscar: async (proveedorId?: number, estado?: string): Promise<Cxp[]> =>
    (await http.get<ApiResponse<Cxp[]>>('/cxp', { params: { proveedorId, estado } })).data.data,
  obtener: async (id: number): Promise<Cxp> =>
    (await http.get<ApiResponse<Cxp>>(`/cxp/${id}`)).data.data,
  pagos: async (id: number): Promise<PagoCxp[]> =>
    (await http.get<ApiResponse<PagoCxp[]>>(`/cxp/${id}/pagos`)).data.data,
  registrarPago: async (id: number, req: any): Promise<PagoCxp> =>
    (await http.post<ApiResponse<PagoCxp>>(`/cxp/${id}/pago`, req)).data.data,
};
