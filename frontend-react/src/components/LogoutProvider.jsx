import { createContext, useContext, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from 'primereact/button';
import { useAuth } from '../auth/useAuth';

const LogoutContext = createContext(null);
export function useLogoutAction() { return useContext(LogoutContext); }

// Permanece montado fora das guardas, inclusive quando logout limpa o usuário.
export default function LogoutProvider({ children }) {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const busy = useRef(false);
  const [pending, setPending] = useState(false);
  const [failed, setFailed] = useState(false);
  async function signOut() {
    if (busy.current) return;
    busy.current = true; setPending(true); setFailed(false);
    try { await logout(); navigate('/login', { replace: true }); }
    catch { setFailed(true); }
    finally { busy.current = false; setPending(false); }
  }
  return <LogoutContext.Provider value={{ signOut, pending }}>
    {pending || failed ? <main className="session-screen"><section className="session-card">
      <span className="session-brand">ConfecControl</span>
      <h1>{pending ? 'Encerrando sessão' : 'Não foi possível confirmar a saída'}</h1>
      {failed && <p role="alert">O acesso local foi bloqueado, mas a saída no servidor não foi confirmada. Tente novamente.</p>}
      <Button label={failed ? 'Tentar novamente' : 'Sair'} loading={pending} disabled={pending} onClick={signOut} />
    </section></main> : children}
  </LogoutContext.Provider>;
}
