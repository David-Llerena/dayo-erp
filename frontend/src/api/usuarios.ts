import { http } from './http';
import type { ApiResponse, CrearUsuarioRequest, EditarUsuarioRequest, Usuario } from '../types';

export const usuariosApi = {
  listar: async () => (await http.get<ApiResponse<Usuario[]>>('/usuarios')).data.data,
  obtener: async (id: number) => (await http.get<ApiResponse<Usuario>>(`/usuarios/${id}`)).data.data,
  crear: async (req: CrearUsuarioRequest) => (await http.post<ApiResponse<Usuario>>('/usuarios', req)).data.data,
  editar: async (id: number, req: EditarUsuarioRequest) => (await http.put<ApiResponse<Usuario>>(`/usuarios/${id}`, req)).data.data,
  eliminar: async (id: number) => { await http.delete(`/usuarios/${id}`); },
  desbloquear: async (id: number) => { await http.post(`/usuarios/${id}/desbloquear`); },
  resetPassword: async (id: number, nuevoPassword: string) => { await http.post(`/usuarios/${id}/reset-password`, { nuevoPassword }); },
};
