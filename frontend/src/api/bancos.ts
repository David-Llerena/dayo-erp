import { http } from './http';
import type {
  ApiResponse, Page, Banco, CuentaBancaria, MovimientoBancario, TransferenciaBancaria,
  ConciliacionBancaria, LineaExtracto,
} from '../types';

export const bancosApi = {
  listar: async (): Promise<Banco[]> =>
    (await http.get<ApiResponse<Banco[]>>('/bancos')).data.data,
  crear: async (req: any): Promise<Banco> =>
    (await http.post<ApiResponse<Banco>>('/bancos', req)).data.data,
};

export const cuentasBancariasApi = {
  listar: async (): Promise<CuentaBancaria[]> =>
    (await http.get<ApiResponse<CuentaBancaria[]>>('/cuentas-bancarias')).data.data,
  obtener: async (id: number): Promise<CuentaBancaria> =>
    (await http.get<ApiResponse<CuentaBancaria>>(`/cuentas-bancarias/${id}`)).data.data,
  crear: async (req: any): Promise<CuentaBancaria> =>
    (await http.post<ApiResponse<CuentaBancaria>>('/cuentas-bancarias', req)).data.data,
  editar: async (id: number, req: any): Promise<CuentaBancaria> =>
    (await http.put<ApiResponse<CuentaBancaria>>(`/cuentas-bancarias/${id}`, req)).data.data,
};

export const movimientosBancariosApi = {
  buscar: async (cuentaId: number, tipo?: string, desde?: string, hasta?: string,
                   soloNoConciliados = false, page = 0, size = 30): Promise<Page<MovimientoBancario>> =>
    (await http.get<ApiResponse<Page<MovimientoBancario>>>('/movimientos-bancarios', {
      params: { cuentaId, tipo, desde, hasta, soloNoConciliados, page, size },
    })).data.data,
  crear: async (req: any): Promise<MovimientoBancario> =>
    (await http.post<ApiResponse<MovimientoBancario>>('/movimientos-bancarios', req)).data.data,
  transferencias: async (): Promise<TransferenciaBancaria[]> =>
    (await http.get<ApiResponse<TransferenciaBancaria[]>>('/movimientos-bancarios/transferencias')).data.data,
  crearTransferencia: async (req: any): Promise<TransferenciaBancaria> =>
    (await http.post<ApiResponse<TransferenciaBancaria>>('/movimientos-bancarios/transferencias', req)).data.data,
};

export const conciliacionesApi = {
  buscar: async (cuentaId?: number, estado?: string, page = 0, size = 20): Promise<Page<ConciliacionBancaria>> =>
    (await http.get<ApiResponse<Page<ConciliacionBancaria>>>('/conciliaciones-bancarias', {
      params: { cuentaId, estado, page, size },
    })).data.data,
  obtener: async (id: number): Promise<ConciliacionBancaria> =>
    (await http.get<ApiResponse<ConciliacionBancaria>>(`/conciliaciones-bancarias/${id}`)).data.data,
  lineas: async (id: number): Promise<LineaExtracto[]> =>
    (await http.get<ApiResponse<LineaExtracto[]>>(`/conciliaciones-bancarias/${id}/lineas`)).data.data,
  crear: async (req: any): Promise<ConciliacionBancaria> =>
    (await http.post<ApiResponse<ConciliacionBancaria>>('/conciliaciones-bancarias', req)).data.data,
  agregarLineas: async (id: number, lineas: any[]): Promise<LineaExtracto[]> =>
    (await http.post<ApiResponse<LineaExtracto[]>>(`/conciliaciones-bancarias/${id}/lineas`,
      { lineas })).data.data,
  autoMatch: async (id: number): Promise<ConciliacionBancaria> =>
    (await http.post<ApiResponse<ConciliacionBancaria>>(`/conciliaciones-bancarias/${id}/auto-match`)).data.data,
  matchearManual: async (id: number, lineaExtractoId: number, movimientoBancarioId: number): Promise<LineaExtracto> =>
    (await http.post<ApiResponse<LineaExtracto>>(`/conciliaciones-bancarias/${id}/match`,
      { lineaExtractoId, movimientoBancarioId })).data.data,
  noEncontrado: async (id: number, lineaId: number, ignorar = false): Promise<LineaExtracto> =>
    (await http.post<ApiResponse<LineaExtracto>>(
      `/conciliaciones-bancarias/${id}/lineas/${lineaId}/no-encontrado?ignorar=${ignorar}`)).data.data,
  cerrar: async (id: number, observacion?: string): Promise<ConciliacionBancaria> =>
    (await http.post<ApiResponse<ConciliacionBancaria>>(`/conciliaciones-bancarias/${id}/cerrar`,
      { observacion })).data.data,
};
