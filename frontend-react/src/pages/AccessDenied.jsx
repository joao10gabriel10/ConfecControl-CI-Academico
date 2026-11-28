import { Link } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';
import { entryFor } from '../auth/destinations';

export default function AccessDenied() {
  const { user } = useAuth();
  return <main className="session-screen"><section className="session-card">
    <span className="session-brand">ConfecControl</span><span className="eyebrow">ACESSO RESTRITO</span>
    <h1>Acesso negado</h1><p>Você não possui permissão para acessar esta página.</p>
    <Link className="p-button" to={entryFor(user)}>Voltar à minha área</Link>
  </section></main>;
}
