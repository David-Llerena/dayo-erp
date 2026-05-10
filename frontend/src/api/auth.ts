import { http } from './http';
import type { ApiResponse, LoginResponse, UsuarioSesion } from '../types';

export const authApi = {
  login: async (username: string, password: string) => {
    const { data } = await http.post<ApiResponse<LoginResponse>>('/auth/login', { username, password });
    return data.data;
  },
  me: async () => {
    const { data } = await http.get<ApiResponse<UsuarioSesion>>('/auth/me');
    return data.data;
  },
  logout: async () => { await http.post('/auth/logout'); },
  cambiarPassword: async (passwordActual: string, passwordNuevo: string) => {
    await http.post('/password/cambiar', { passwordActual, passwordNuevo });
  },
  solicitarRecuperacion: async (email: string) => {
    await http.post('/password/recuperar', { email });
  },
  resetearConToken: async (token: string, passwordNuevo: string) => {
    await http.post('/password/reset', { token, passwordNuevo });
  },
};
