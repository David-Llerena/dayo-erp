import { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { Result } from 'antd';
import { useAuth } from '../../hooks/useAuth';

interface Props {
  children: ReactNode;
  permiso?: string;
  permisos?: string[];
}

export const AuthGuard = ({ children, permiso, permisos }: Props) => {
  const location = useLocation();
  const { isAuthenticated, usuario, hasPermiso, hasAlgunPermiso } = useAuth();

  if (!isAuthenticated || !usuario) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (usuario.debeCambiarPassword && location.pathname !== '/cambiar-password') {
    return <Navigate to="/cambiar-password" replace />;
  }

  if (permiso && !hasPermiso(permiso)) {
    return <Result status="403" title="403" subTitle="No tiene permisos para acceder a esta seccion." />;
  }

  if (permisos && permisos.length > 0 && !hasAlgunPermiso(permisos)) {
    return <Result status="403" title="403" subTitle="No tiene permisos para acceder a esta seccion." />;
  }

  return <>{children}</>;
};
