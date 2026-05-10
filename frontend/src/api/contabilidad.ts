import { http } from './http';
import type {
  ApiResponse, Page, CuentaContable, CuentaArbol, CuentaDefault, PeriodoContable, Asiento,
  FilaLibroDiario, LibroMayor, FilaBalanceComprobacion, EstadoResultados, BalanceGeneral,
} from '../types';

export const planCuentasApi = {
  listar: async (soloActivas?: boolean): Promise<CuentaContable[]> =>
    (await http.get<ApiResponse<CuentaContable[]>>('/plan-cuentas',
      { params: { soloActivas } })).data.data,
  arbol: async (): Promise<CuentaArbol[]> =>
    (await http.get<ApiResponse<CuentaArbol[]>>('/plan-cuentas/arbol')).data.data,
  cuentasMovimiento: async (): Promise<CuentaContable[]> =>
    (await http.get<ApiResponse<CuentaContable[]>>('/plan-cuentas/movimiento')).data.data,
  crear: async (req: any): Promise<CuentaContable> =>
    (await http.post<ApiResponse<CuentaContable>>('/plan-cuentas', req)).data.data,
  editar: async (id: number, req: any): Promise<CuentaContable> =>
    (await http.put<ApiResponse<CuentaContable>>(`/plan-cuentas/${id}`, req)).data.data,
  defaults: async (): Promise<CuentaDefault[]> =>
    (await http.get<ApiResponse<CuentaDefault[]>>('/plan-cuentas/defaults')).data.data,
  asignarDefault: async (concepto: string, cuentaId: number): Promise<CuentaDefault> =>
    (await http.post<ApiResponse<CuentaDefault>>('/plan-cuentas/defaults',
      { concepto, cuentaId })).data.data,
};

export const asientosApi = {
  buscar: async (tipo?: string, estado?: string, desde?: string, hasta?: string,
                   periodoId?: number, page = 0, size = 20): Promise<Page<Asiento>> =>
    (await http.get<ApiResponse<Page<Asiento>>>('/asientos', {
      params: { tipo, estado, desde, hasta, periodoId, page, size },
    })).data.data,
  obtener: async (id: number): Promise<Asiento> =>
    (await http.get<ApiResponse<Asiento>>(`/asientos/${id}`)).data.data,
  crearManual: async (req: any): Promise<Asiento> =>
    (await http.post<ApiResponse<Asiento>>('/asientos', req)).data.data,
  anular: async (id: number, motivo: string): Promise<Asiento> =>
    (await http.post<ApiResponse<Asiento>>(`/asientos/${id}/anular`, { motivo })).data.data,
};

export const periodosApi = {
  listar: async (): Promise<PeriodoContable[]> =>
    (await http.get<ApiResponse<PeriodoContable[]>>('/periodos-contables')).data.data,
  cerrar: async (id: number): Promise<PeriodoContable> =>
    (await http.post<ApiResponse<PeriodoContable>>(`/periodos-contables/${id}/cerrar`)).data.data,
  reabrir: async (id: number): Promise<PeriodoContable> =>
    (await http.post<ApiResponse<PeriodoContable>>(`/periodos-contables/${id}/reabrir`)).data.data,
};

export const reportesContablesApi = {
  libroDiario: async (desde: string, hasta: string): Promise<FilaLibroDiario[]> =>
    (await http.get<ApiResponse<FilaLibroDiario[]>>('/reportes-contables/libro-diario',
      { params: { desde, hasta } })).data.data,
  libroMayor: async (cuentaId: number, desde: string, hasta: string): Promise<LibroMayor> =>
    (await http.get<ApiResponse<LibroMayor>>('/reportes-contables/libro-mayor',
      { params: { cuentaId, desde, hasta } })).data.data,
  balanceComprobacion: async (desde?: string, hasta?: string): Promise<FilaBalanceComprobacion[]> =>
    (await http.get<ApiResponse<FilaBalanceComprobacion[]>>('/reportes-contables/balance-comprobacion',
      { params: { desde, hasta } })).data.data,
  estadoResultados: async (desde: string, hasta: string): Promise<EstadoResultados> =>
    (await http.get<ApiResponse<EstadoResultados>>('/reportes-contables/estado-resultados',
      { params: { desde, hasta } })).data.data,
  balanceGeneral: async (fechaCorte: string): Promise<BalanceGeneral> =>
    (await http.get<ApiResponse<BalanceGeneral>>('/reportes-contables/balance-general',
      { params: { fechaCorte } })).data.data,
};
