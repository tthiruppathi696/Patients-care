import { Navigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { ROLE_HOME } from '../../utils/roles';

export default function RoleRedirect() {
  const { user } = useAuth();
  return <Navigate to={ROLE_HOME[user?.role] ?? '/login'} replace />;
}