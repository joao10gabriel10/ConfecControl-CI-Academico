import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from './useAuth';
import SessionStatus from '../components/SessionStatus';

export default function RequireAuth() {
  const { status, sessionError, refreshSession } = useAuth();
  const location = useLocation();
  if (status === 'loading') return <SessionStatus />;
  if (sessionError) return <SessionStatus error={sessionError} onRetry={refreshSession} />;
  if (status !== 'authenticated') return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  return <Outlet />;
}
