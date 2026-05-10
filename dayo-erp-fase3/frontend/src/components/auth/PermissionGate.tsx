import { ReactNode } from 'react';
import { useAuth } from '../../hooks/useAuth';

interface Props {
  permiso?: string;
  permisos?: string[];
  children: ReactNode;
  fallback?: ReactNode;
}

export const PermissionGate = ({ permiso, permisos, children, fallback = null }: Props) => {
  const { hasPermiso, hasAlgunPermiso } = useAuth();
  if (permiso && !hasPermiso(permiso)) return <>{fallback}</>;
  if (permisos && permisos.length > 0 && !hasAlgunPermiso(permisos)) return <>{fallback}</>;
  return <>{children}</>;
};
