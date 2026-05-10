import { http } from './http';
import type { ApiResponse, Page, ComprobanteElectronico, RespuestaSri, CertificadoInfo } from '../types';

export const comprobantesApi = {
  buscar: async (estado?: string, tipo?: string, ambiente?: string,
                   page = 0, size = 20): Promise<Page<ComprobanteElectronico>> =>
    (await http.get<ApiResponse<Page<ComprobanteElectronico>>>('/comprobantes', {
      params: { estado, tipo, ambiente, page, size },
    })).data.data,
  obtener: async (id: number): Promise<ComprobanteElectronico> =>
    (await http.get<ApiResponse<ComprobanteElectronico>>(`/comprobantes/${id}`)).data.data,
  respuestas: async (id: number): Promise<RespuestaSri[]> =>
    (await http.get<ApiResponse<RespuestaSri[]>>(`/comprobantes/${id}/respuestas`)).data.data,
  emitir: async (req: any): Promise<ComprobanteElectronico> =>
    (await http.post<ApiResponse<ComprobanteElectronico>>('/comprobantes', req)).data.data,
  reenviar: async (id: number): Promise<ComprobanteElectronico> =>
    (await http.post<ApiResponse<ComprobanteElectronico>>(`/comprobantes/${id}/reenviar`)).data.data,
  urlXml: (id: number) => `/api/comprobantes/${id}/xml`,
  urlRide: (id: number) => `/api/comprobantes/${id}/ride.html`,
};

export const certificadoApi = {
  obtener: async (): Promise<CertificadoInfo | null> =>
    (await http.get<ApiResponse<CertificadoInfo | null>>('/certificado')).data.data,
  cargar: async (archivo: File, password: string): Promise<CertificadoInfo> => {
    const fd = new FormData();
    fd.append('archivo', archivo);
    fd.append('password', password);
    return (await http.post<ApiResponse<CertificadoInfo>>('/certificado', fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })).data.data;
  },
  eliminar: async (): Promise<void> => {
    await http.delete('/certificado');
  },
};
