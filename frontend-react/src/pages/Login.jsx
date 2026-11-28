import { useRef, useState } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { InputText } from 'primereact/inputtext';
import { Password } from 'primereact/password';
import { Button } from 'primereact/button';
import { useAuth } from '../auth/useAuth';
import { loginDestination } from '../auth/destinations';
import SessionStatus from '../components/SessionStatus';

function loginError(error) {
  const status = error.response?.status;
  if (status === 401) return 'Login ou senha inválidos.';
  if (status === 400) return 'Confira os campos de login e senha e tente novamente.';
  if (status === 403) return 'Não foi possível validar a solicitação. Tente novamente.';
  return 'Serviço indisponível. Não foi possível entrar. Tente novamente.';
}

export default function Login() {
  const auth = useAuth();
  const location = useLocation();
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState('');
  const [attempted, setAttempted] = useState(false);
  const pending = useRef(false);

  async function submit(event) {
    event.preventDefault();
    if (pending.current) return;
    pending.current = true; setSubmitting(true); setAttempted(true); setMessage('');
    try { await auth.login(login, senha); }
    catch (error) { setMessage(loginError(error)); }
    finally { setSenha(''); pending.current = false; setSubmitting(false); }
  }

  if (auth.status === 'authenticated')
    return <Navigate to={loginDestination(auth.user, location.state?.from)} replace />;
  if (auth.status === 'loading' && !submitting) return <SessionStatus />;
  if (auth.sessionError && !attempted)
    return <SessionStatus error={auth.sessionError} onRetry={auth.refreshSession} />;

  return <main className="login-screen">
    <section className="login-intro"><span className="login-mark" aria-hidden="true">C</span>
      <h1>ConfecControl</h1><p>Gestão de Produção e Controle para Confecções</p>
      <span>Da matéria-prima ao produto final.</span></section>
    <section className="login-panel"><form onSubmit={submit} aria-label="Entrar no ConfecControl" aria-busy={submitting}>
      <span className="eyebrow">ACESSO AO SISTEMA</span><h2>Entrar</h2>
      <p>Informe suas credenciais para continuar.</p>
      <label htmlFor="login">Login</label>
      <InputText id="login" name="login" autoComplete="username" required value={login}
        disabled={submitting} onChange={(event) => setLogin(event.target.value)} />
      <label htmlFor="senha">Senha</label>
      <Password inputId="senha" name="senha" autoComplete="current-password" required feedback={false}
        value={senha} disabled={submitting} onChange={(event) => setSenha(event.target.value)} />
      {message && <p className="login-error" role="alert">{message}</p>}
      <Button type="submit" label="Entrar" loading={submitting} disabled={submitting} />
    </form></section>
  </main>;
}
