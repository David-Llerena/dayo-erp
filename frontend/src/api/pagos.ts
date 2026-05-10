import { http } from './http';
import type {
  ApiResponse, Page, Pasarela, OrdenPago, TransaccionPago, WebhookPago, InfoPagoPublica,
} from '../types';

export const pasarelasApi = {
  listar: async (): Promise<Pasarela[]> =>
    (await http.get<ApiResponse<Pasarela[]>>('/pasarelas')).data.data,
  obtener: async (id: number): Promise<Pasarela> =>
    (await http.get<ApiResponse<Pasarela>>(`/pasarelas/${id}`)).data.data,
  crear: async (req: any): Promise<Pasarela> =>
    (await http.post<ApiResponse<Pasarela>>('/pasarelas', req)).data.data,
  configurar: async (id: number, req: any): Promise<Pasarela> =>
    (await http.patch<ApiResponse<Pasarela>>(`/pasarelas/${id}`, req)).data.data,
};

export const ordenesPagoApi = {
  buscar: async (estado?: string, clienteId?: number, documentoTipo?: string,
                   page = 0, size = 20): Promise<Page<OrdenPago>> =>
    (await http.get<ApiResponse<Page<OrdenPago>>>('/ordenes-pago', {
      params: { estado, clienteId, documentoTipo, page, size },
    })).data.data,
  obtener: async (id: number): Promise<OrdenPago> =>
    (await http.get<ApiResponse<OrdenPago>>(`/ordenes-pago/${id}`)).data.data,
  transacciones: async (id: number): Promise<TransaccionPago[]> =>
    (await http.get<ApiResponse<TransaccionPago[]>>(`/ordenes-pago/${id}/transacciones`)).data.data,
  crear: async (req: any): Promise<OrdenPago> =>
    (await http.post<ApiResponse<OrdenPago>>('/ordenes-pago', req)).data.data,
  crearDesdeCxc: async (cxcId: number, horasExpiracion?: number): Promise<OrdenPago> =>
    (await http.post<ApiResponse<OrdenPago>>('/ordenes-pago/desde-cxc',
      { cxcId, horasExpiracion })).data.data,
  anular: async (id: number): Promise<OrdenPago> =>
    (await http.post<ApiResponse<OrdenPago>>(`/ordenes-pago/${id}/anular`)).data.data,
  simularConfirmacion: async (transaccionId: number, aprobar: boolean): Promise<TransaccionPago> =>
    (await http.post<ApiResponse<TransaccionPago>>(
      `/ordenes-pago/transaccion/${transaccionId}/simular-confirmacion?aprobar=${aprobar}`)).data.data,
  pendientesConciliar: async (): Promise<TransaccionPago[]> =>
    (await http.get<ApiResponse<TransaccionPago[]>>('/ordenes-pago/conciliacion/pendientes')).data.data,
  conciliar: async (transaccionId: number): Promise<TransaccionPago> =>
    (await http.post<ApiResponse<TransaccionPago>>(`/ordenes-pago/conciliacion/${transaccionId}`)).data.data,
  confirmarManual: async (transaccionId: number): Promise<TransaccionPago> =>
    (await http.post<ApiResponse<TransaccionPago>>(
      `/ordenes-pago/conciliacion/${transaccionId}/confirmar-manual`)).data.data,
};

export const webhooksApi = {
  listar: async (estado?: string, proveedor?: string,
                   page = 0, size = 20): Promise<Page<WebhookPago>> =>
    (await http.get<ApiResponse<Page<WebhookPago>>>('/webhooks', {
      params: { estado, proveedor, page, size },
    })).data.data,
  reintentar: async (id: number): Promise<WebhookPago> =>
    (await http.post<ApiResponse<WebhookPago>>(`/webhooks/${id}/reintentar`)).data.data,
};

// API publica (sin auth) para la pagina de pago del cliente
export const pagoPublicoApi = {
  info: async (token: string): Promise<InfoPagoPublica> =>
    (await http.get<ApiResponse<InfoPagoPublica>>(`/publico/pagos/${token}`)).data.data,
  iniciar: async (token: string, pasarelaId: number): Promise<{ urlRedireccion: string; paymentId: string; transaccionId: number }> =>
    (await http.post<ApiResponse<any>>(`/publico/pagos/${token}/iniciar`, { pasarelaId })).data.data,
  reportarManual: async (token: string, referencia: string, observacion?: string): Promise<TransaccionPago> =>
    (await http.post<ApiResponse<TransaccionPago>>(`/publico/pagos/${token}/manual`,
      { referencia, observacion })).data.data,
};
