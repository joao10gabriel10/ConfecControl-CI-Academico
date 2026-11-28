import { Link } from 'react-router-dom';
import PageHeader from '../components/PageHeader';
import { useAuth } from '../auth/useAuth';
import { entryFor } from '../auth/destinations';

export default function NotFound() {
  const { user } = useAuth();
  return <section className="session-card"><PageHeader eyebrow="404" title="Página não encontrada" description="O endereço informado não corresponde a um módulo do sistema." /><Link className="p-button" to={entryFor(user)}>Voltar à minha área</Link></section>;
}
