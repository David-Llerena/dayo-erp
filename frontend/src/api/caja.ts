import { http } from './http';
import type { ApiResponse, Page, AperturaCaja, MovimientoCaja } from '../types';

export const cajaApi = {
  miApertura: async (): Promise<AperturaCaja | null> =>
    (await http.get<ApiResponse<AperturaCaja | null>>('/caja/mi-apertura')).data.data,
  aperturas: async (cajaId?: number, estado?: string, page = 0, size = 20): Promise<Page<AperturaCaja>> =>
    (await http.get<ApiResponse<Page<AperturaCaja>>>('/caja/aperturas', {
      params: { cajaId, estado, page, size },
    })).data.data,
  obtener: async (id: number): Promise<AperturaCaja> =>
    (await http.get<ApiResponse<AperturaCaja>>(`/caja/apertura/${id}`)).data.data,
  movimientos: async (id: number): Promise<MovimientoCaja[]> =>
    (await http.get<ApiResponse<MovimientoCaja[]>>(`/caja/apertura/${id}/movimientos`)).data.data,
  abrir: async (req: any): Promise<AperturaCaja> =>
    (await http.post<ApiResponse<AperturaCaja>>('/caja/abrir', req)).data.data,
  cerrar: async (id: number, req: any): Promise<AperturaCaja> =>
    (await http.post<ApiResponse<AperturaCaja>>(`/caja/apertura/${id}/cerrar`, req)).data.data,
  movimiento: async (id: number, req: any): Promise<MovimientoCaja> =>
    (await http.post<ApiResponse<MovimientoCaja>>(`/caja/apertura/${id}/movimiento`, req)).data.data,
};
