import { useAuthStore } from '../store/authStore';

export const useAuth = () => {
  const usuario = useAuthStore((s) => s.usuario);
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const hasPermiso = useAuthStore((s) => s.hasPermiso);
  const hasAlgunPermiso = useAuthStore((s) => s.hasAlgunPermiso);
  const hasRol = useAuthStore((s) => s.hasRol);
  const logout = useAuthStore((s) => s.logout);
  return { usuario, isAuthenticated, hasPermiso, hasAlgunPermiso, hasRol, logout };
};
