import { http } from './http';
import type { ApiResponse, CrearRolRequest, EditarRolRequest, Permiso, Rol } from '../types';

export const rolesApi = {
  listar: async () => (await http.get<ApiResponse<Rol[]>>('/roles')).data.data,
  obtener: async (id: number) => (await http.get<ApiResponse<Rol>>(`/roles/${id}`)).data.data,
  crear: async (req: CrearRolRequest) => (await http.post<ApiResponse<Rol>>('/roles', req)).data.data,
  editar: async (id: number, req: EditarRolRequest) => (await http.put<ApiResponse<Rol>>(`/roles/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/roles/${id}`); },
};

export const permisosApi = {
  listar: async () => (await http.get<ApiResponse<Permiso[]>>('/permisos')).data.data,
};
