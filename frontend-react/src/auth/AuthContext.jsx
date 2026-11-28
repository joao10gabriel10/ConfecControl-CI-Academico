import { createContext, useCallback, useEffect, useMemo, useRef, useState } from 'react';
import * as session from '../services/session';
import { discardCsrf } from '../services/csrf';

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [state, setState] = useState({ status: 'loading', user: null, sessionError: null });
  const operation = useRef(0);
  const controller = useRef(null);

  const run = useCallback(async (action, kind) => {
    const id = ++operation.current;
    controller.current?.abort();
    const current = new AbortController();
    controller.current = current;
    setState({ status: 'loading', user: null, sessionError: null });
    try {
      const user = await action({ signal: current.signal });
      if (id !== operation.current || current.signal.aborted) return;
      setState({ status: kind === 'logout' ? 'unauthenticated' : 'authenticated',
        user: kind === 'logout' ? null : user, sessionError: null });
      return user;
    } catch (error) {
      if (id !== operation.current || current.signal.aborted) return;
      const unauthorized = error.response?.status === 401;
      discardCsrf();
      setState({ status: 'unauthenticated', user: null,
        sessionError: unauthorized ? null : error });
      // Restauração 401 é um resultado normal, demais falhas são recuperáveis.
      if (kind !== 'refresh') throw error;
    }
  }, []);

  const refreshSession = useCallback(() => run(session.getMe, 'refresh'), [run]);
  const login = useCallback((login, senha) => run((options) => session.login(login, senha, options), 'login'), [run]);
  const logout = useCallback(() => run(session.logout, 'logout'), [run]);

  useEffect(() => {
    refreshSession();
    return () => { operation.current += 1; controller.current?.abort(); };
  }, [refreshSession]);

  const value = useMemo(() => ({ ...state, login, logout, refreshSession }), [state, login, logout, refreshSession]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
