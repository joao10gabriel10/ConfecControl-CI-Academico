import { Outlet } from 'react-router-dom';
import { useAuth } from './useAuth';
import AccessDenied from '../pages/AccessDenied';

// Usada dentro de RequireAuth; o backend continua autorizando cada requisição.
export default function RequireRole({ role = 'ADMINISTRADOR', roles = [role] }) {
  const { user } = useAuth();
  return roles.includes(user?.tipo) ? <Outlet /> : <AccessDenied />;
}
