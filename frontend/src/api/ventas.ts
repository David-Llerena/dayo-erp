import { http } from './http';
import type {
  ApiResponse, Page, Cotizacion, Venta, NotaCredito, Cxc, Cobro,
} from '../types';

export const cotizacionesApi = {
  buscar: async (clienteId?: number, estado?: string, page = 0, size = 20): Promise<Page<Cotizacion>> =>
    (await http.get<ApiResponse<Page<Cotizacion>>>('/cotizaciones', {
      params: { clienteId, estado, page, size },
    })).data.data,
  obtener: async (id: number): Promise<Cotizacion> =>
    (await http.get<ApiResponse<Cotizacion>>(`/cotizaciones/${id}`)).data.data,
  crear: async (req: any): Promise<Cotizacion> =>
    (await http.post<ApiResponse<Cotizacion>>('/cotizaciones', req)).data.data,
  anular: async (id: number): Promise<Cotizacion> =>
    (await http.post<ApiResponse<Cotizacion>>(`/cotizaciones/${id}/anular`)).data.data,
};

export const ventasApi = {
  buscar: async (clienteId?: number, estado?: string, aperturaCajaId?: number,
                   page = 0, size = 20): Promise<Page<Venta>> =>
    (await http.get<ApiResponse<Page<Venta>>>('/ventas', {
      params: { clienteId, estado, aperturaCajaId, page, size },
    })).data.data,
  obtener: async (id: number): Promise<Venta> =>
    (await http.get<ApiResponse<Venta>>(`/ventas/${id}`)).data.data,
  emitir: async (req: any): Promise<Venta> =>
    (await http.post<ApiResponse<Venta>>('/ventas', req)).data.data,
  anular: async (id: number, motivo: string): Promise<Venta> =>
    (await http.post<ApiResponse<Venta>>(`/ventas/${id}/anular`, { motivo })).data.data,
};

export const notasCreditoApi = {
  porVenta: async (ventaId: number): Promise<NotaCredito[]> =>
    (await http.get<ApiResponse<NotaCredito[]>>(`/notas-credito/venta/${ventaId}`)).data.data,
  obtener: async (id: number): Promise<NotaCredito> =>
    (await http.get<ApiResponse<NotaCredito>>(`/notas-credito/${id}`)).data.data,
  crear: async (req: any): Promise<NotaCredito> =>
    (await http.post<ApiResponse<NotaCredito>>('/notas-credito', req)).data.data,
};

export const cxcApi = {
  buscar: async (clienteId?: number, estado?: string): Promise<Cxc[]> =>
    (await http.get<ApiResponse<Cxc[]>>('/cxc', { params: { clienteId, estado } })).data.data,
  obtener: async (id: number): Promise<Cxc> =>
    (await http.get<ApiResponse<Cxc>>(`/cxc/${id}`)).data.data,
  cobros: async (id: number): Promise<Cobro[]> =>
    (await http.get<ApiResponse<Cobro[]>>(`/cxc/${id}/cobros`)).data.data,
  registrarCobro: async (id: number, req: any): Promise<Cobro> =>
    (await http.post<ApiResponse<Cobro>>(`/cxc/${id}/cobro`, req)).data.data,
};
