import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';

export default function SessionContextPage() {
  const { user } = useAuth();
  if (user.tipo === 'ADMINISTRADOR') return <Navigate to="/dashboard" replace />;
  return <section className="session-card session-context">
    <span className="session-brand">ConfecControl</span><h1>Contexto da sessão</h1>
    <dl><dt>Usuário</dt><dd>{user.nome}</dd>
      <dt>Funcionário</dt><dd>{user.funcionario?.nome}</dd>
      <dt>Setor</dt><dd>{user.setor?.nome}</dd>
      <dt>Perfil</dt><dd>{user.tipo}</dd>
      <dt>Alcance</dt><dd>{user.alcance}</dd></dl>
    <p><Link to="/operacao">Acessar o painel operacional do meu setor</Link></p>
  </section>;
}
