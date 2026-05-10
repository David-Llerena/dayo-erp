import { http } from './http';
import type {
  ApiResponse, ResumenVentas, VentasPorVendedor, VentasPorCliente, VentasPorProducto,
  VentasPorDia, ResumenCompras, ComprasPorProveedor, InventarioValorizado,
  RotacionProducto, ProductoSinMovimiento, StockBajo, AntiguedadCartera,
  DashboardCompleto,
} from '../types';

export const reportesApi = {
  resumenVentas: async (desde: string, hasta: string): Promise<ResumenVentas> =>
    (await http.get<ApiResponse<ResumenVentas>>('/reportes/ventas/resumen',
      { params: { desde, hasta } })).data.data,
  ventasPorDia: async (desde: string, hasta: string): Promise<VentasPorDia[]> =>
    (await http.get<ApiResponse<VentasPorDia[]>>('/reportes/ventas/por-dia',
      { params: { desde, hasta } })).data.data,
  ventasPorVendedor: async (desde: string, hasta: string): Promise<VentasPorVendedor[]> =>
    (await http.get<ApiResponse<VentasPorVendedor[]>>('/reportes/ventas/por-vendedor',
      { params: { desde, hasta } })).data.data,
  ventasPorCliente: async (desde: string, hasta: string, limit = 50): Promise<VentasPorCliente[]> =>
    (await http.get<ApiResponse<VentasPorCliente[]>>('/reportes/ventas/por-cliente',
      { params: { desde, hasta, limit } })).data.data,
  ventasPorProducto: async (desde: string, hasta: string, limit = 50): Promise<VentasPorProducto[]> =>
    (await http.get<ApiResponse<VentasPorProducto[]>>('/reportes/ventas/por-producto',
      { params: { desde, hasta, limit } })).data.data,
  resumenCompras: async (desde: string, hasta: string): Promise<ResumenCompras> =>
    (await http.get<ApiResponse<ResumenCompras>>('/reportes/compras/resumen',
      { params: { desde, hasta } })).data.data,
  comprasPorProveedor: async (desde: string, hasta: string, limit = 50): Promise<ComprasPorProveedor[]> =>
    (await http.get<ApiResponse<ComprasPorProveedor[]>>('/reportes/compras/por-proveedor',
      { params: { desde, hasta, limit } })).data.data,
  inventarioValorizado: async (): Promise<InventarioValorizado[]> =>
    (await http.get<ApiResponse<InventarioValorizado[]>>('/reportes/inventario/valorizado')).data.data,
  rotacion: async (desde: string, hasta: string, limit = 100): Promise<RotacionProducto[]> =>
    (await http.get<ApiResponse<RotacionProducto[]>>('/reportes/inventario/rotacion',
      { params: { desde, hasta, limit } })).data.data,
  sinMovimiento: async (diasMin = 60): Promise<ProductoSinMovimiento[]> =>
    (await http.get<ApiResponse<ProductoSinMovimiento[]>>('/reportes/inventario/sin-movimiento',
      { params: { diasMin } })).data.data,
  stockBajo: async (): Promise<StockBajo[]> =>
    (await http.get<ApiResponse<StockBajo[]>>('/reportes/inventario/stock-bajo')).data.data,
  antiguedadCxC: async (): Promise<AntiguedadCartera[]> =>
    (await http.get<ApiResponse<AntiguedadCartera[]>>('/reportes/financiero/antiguedad-cxc')).data.data,
  antiguedadCxP: async (): Promise<AntiguedadCartera[]> =>
    (await http.get<ApiResponse<AntiguedadCartera[]>>('/reportes/financiero/antiguedad-cxp')).data.data,
};

export const dashboardApi = {
  obtener: async (): Promise<DashboardCompleto> =>
    (await http.get<ApiResponse<DashboardCompleto>>('/dashboard')).data.data,
};
