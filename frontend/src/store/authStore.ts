import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { UsuarioSesion } from '../types';

interface AuthState {
  accessToken: string | null;
  refreshToken: string | null;
  usuario: UsuarioSesion | null;
  isAuthenticated: boolean;

  setSession: (accessToken: string, refreshToken: string, usuario: UsuarioSesion) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  setUsuario: (usuario: UsuarioSesion) => void;
  logout: () => void;

  hasPermiso: (codigo: string) => boolean;
  hasAlgunPermiso: (codigos: string[]) => boolean;
  hasRol: (codigo: string) => boolean;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      accessToken: null,
      refreshToken: null,
      usuario: null,
      isAuthenticated: false,

      setSession: (accessToken, refreshToken, usuario) =>
        set({ accessToken, refreshToken, usuario, isAuthenticated: true }),
      setTokens: (accessToken, refreshToken) => set({ accessToken, refreshToken }),
      setUsuario: (usuario) => set({ usuario }),
      logout: () => set({ accessToken: null, refreshToken: null, usuario: null, isAuthenticated: false }),

      hasPermiso: (codigo) => {
        const u = get().usuario;
        return !!u?.permisos?.includes(codigo);
      },
      hasAlgunPermiso: (codigos) => {
        const u = get().usuario;
        if (!u?.permisos) return false;
        return codigos.some((c) => u.permisos.includes(c));
      },
      hasRol: (codigo) => {
        const u = get().usuario;
        return !!u?.roles?.includes(codigo);
      },
    }),
    {
      name: 'dayo-auth',
      partialize: (state) => ({
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        usuario: state.usuario,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);
