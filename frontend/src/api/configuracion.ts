import { http } from './http';
import type {
  ApiResponse, Bodega, Caja, Empresa, Establecimiento, InfoFirma,
  Parametro, Secuencial, Sucursal, CatalogoItem,
} from '../types';

// EMPRESA
export const empresaApi = {
  obtener: async () => (await http.get<ApiResponse<Empresa>>('/empresa')).data.data,
  guardar: async (e: Empresa) => (await http.put<ApiResponse<Empresa>>('/empresa', e)).data.data,
};

// SUCURSALES
export const sucursalesApi = {
  listar: async () => (await http.get<ApiResponse<Sucursal[]>>('/sucursales')).data.data,
  crear: async (req: Partial<Sucursal>) =>
    (await http.post<ApiResponse<Sucursal>>('/sucursales', req)).data.data,
  editar: async (id: number, req: Partial<Sucursal>) =>
    (await http.put<ApiResponse<Sucursal>>(`/sucursales/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/sucursales/${id}`); },
};

// BODEGAS
export const bodegasApi = {
  listar: async (sucursalId?: number) => {
    const url = sucursalId ? `/bodegas?sucursalId=${sucursalId}` : '/bodegas';
    return (await http.get<ApiResponse<Bodega[]>>(url)).data.data;
  },
  crear: async (req: Partial<Bodega>) =>
    (await http.post<ApiResponse<Bodega>>('/bodegas', req)).data.data,
  editar: async (id: number, req: Partial<Bodega>) =>
    (await http.put<ApiResponse<Bodega>>(`/bodegas/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/bodegas/${id}`); },
};

// CAJAS
export const cajasApi = {
  listar: async (sucursalId?: number) => {
    const url = sucursalId ? `/cajas?sucursalId=${sucursalId}` : '/cajas';
    return (await http.get<ApiResponse<Caja[]>>(url)).data.data;
  },
  crear: async (req: Partial<Caja>) =>
    (await http.post<ApiResponse<Caja>>('/cajas', req)).data.data,
  editar: async (id: number, req: Partial<Caja>) =>
    (await http.put<ApiResponse<Caja>>(`/cajas/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/cajas/${id}`); },
};

// ESTABLECIMIENTOS
export const establecimientosApi = {
  listar: async () => (await http.get<ApiResponse<Establecimiento[]>>('/establecimientos')).data.data,
  crear: async (req: any) => (await http.post<ApiResponse<Establecimiento>>('/establecimientos', req)).data.data,
  editar: async (id: number, req: any) =>
    (await http.put<ApiResponse<Establecimiento>>(`/establecimientos/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/establecimientos/${id}`); },
  agregarPunto: async (id: number, req: any) =>
    (await http.post<ApiResponse<any>>(`/establecimientos/${id}/puntos-emision`, req)).data.data,
  editarPunto: async (puntoId: number, req: any) =>
    (await http.put<ApiResponse<any>>(`/establecimientos/puntos-emision/${puntoId}`, req)).data.data,
  eliminarPunto: async (puntoId: number) => { await http.delete(`/establecimientos/puntos-emision/${puntoId}`); },
};

// SECUENCIALES
export const secuencialesApi = {
  listar: async () => (await http.get<ApiResponse<Secuencial[]>>('/secuenciales')).data.data,
  crear: async (req: any) => (await http.post<ApiResponse<Secuencial>>('/secuenciales', req)).data.data,
  ajustar: async (id: number, req: { nuevaSecuencia: number; motivo: string }) =>
    (await http.put<ApiResponse<Secuencial>>(`/secuenciales/${id}/ajustar`, req)).data.data,
  siguiente: async (id: number) =>
    (await http.post<ApiResponse<{ secuencia: number; numeroFormateado: string }>>(
      `/secuenciales/${id}/siguiente`)).data.data,
  historial: async (id: number) => (await http.get<ApiResponse<any[]>>(`/secuenciales/${id}/historial`)).data.data,
};

// FIRMA ELECTRONICA
export const firmaApi = {
  obtenerInfo: async (): Promise<InfoFirma | null> => {
    try { return (await http.get<ApiResponse<InfoFirma>>('/firma/info')).data.data; }
    catch { return null; }
  },
  listar: async () => (await http.get<ApiResponse<InfoFirma[]>>('/firma')).data.data,
  subir: async (archivo: File, password: string) => {
    const fd = new FormData();
    fd.append('archivo', archivo);
    fd.append('password', password);
    const { data } = await http.post<ApiResponse<InfoFirma>>('/firma', fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return data.data;
  },
  eliminar: async (id: number) => { await http.delete(`/firma/${id}`); },
};

// CATALOGOS
export const catalogosApi = {
  tiposComprobante: async () => (await http.get<ApiResponse<CatalogoItem[]>>('/catalogos/tipos-comprobante')).data.data,
  tiposIdentificacion: async () => (await http.get<ApiResponse<CatalogoItem[]>>('/catalogos/tipos-identificacion')).data.data,
  tiposImpuesto: async () => (await http.get<ApiResponse<CatalogoItem[]>>('/catalogos/tipos-impuesto')).data.data,
  tarifasImpuesto: async (tipoImpuesto?: string) => {
    const url = tipoImpuesto ? `/catalogos/tarifas-impuesto?tipoImpuesto=${tipoImpuesto}` : '/catalogos/tarifas-impuesto';
    return (await http.get<ApiResponse<CatalogoItem[]>>(url)).data.data;
  },
  formasPago: async () => (await http.get<ApiResponse<CatalogoItem[]>>('/catalogos/formas-pago')).data.data,
};

// PARAMETROS
export const parametrosApi = {
  listar: async (grupo?: string) => {
    const url = grupo ? `/parametros?grupo=${grupo}` : '/parametros';
    return (await http.get<ApiResponse<Parametro[]>>(url)).data.data;
  },
  actualizar: async (id: number, valor: string) =>
    (await http.put<ApiResponse<Parametro>>(`/parametros/${id}`, { valor })).data.data,
};
