import { useCallback, useEffect, useRef, useState } from 'react';
import { useAuth } from '../../auth/useAuth';
import { mensagemAdministrativa } from '../../services/mensagemAdministrativa';

// Cancela leituras anteriores tanto em navegação quanto após comandos confirmados.
export default function useConsultaAdministrativa(load, enabled = true) {
  const { refreshSession } = useAuth();
  const [state, setState] = useState({ data: null, loading: true, error: '' });
  const controller = useRef(null);
  const reload = useCallback(async () => {
    controller.current?.abort();
    if (!enabled) { setState({ data: null, loading: false, error: '' }); return; }
    const request = new AbortController(); controller.current = request;
    setState({ data: null, loading: true, error: '' });
    try {
      const data = await load({ signal: request.signal });
      if (!request.signal.aborted) setState({ data, loading: false, error: '' });
    } catch (error) {
      if (request.signal.aborted) return;
      setState({ data: null, loading: false, error: mensagemAdministrativa(error) });
      if (error.response?.status === 401) await refreshSession();
    }
  }, [load, refreshSession, enabled]);
  useEffect(() => { reload(); return () => controller.current?.abort(); }, [reload]);
  function confirm(data) {
    controller.current?.abort();
    setState({ data, loading: false, error: '' });
  }
  return { ...state, reload, confirm };
}
