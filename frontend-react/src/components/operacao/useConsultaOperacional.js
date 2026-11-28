import { useCallback, useEffect, useRef, useState } from 'react';
import { useAuth } from '../../auth/useAuth';
import { mensagemOperacional } from '../../services/operacao';

/** Leituras antigas ou canceladas nao podem publicar dados de outro recurso. */
export default function useConsultaOperacional(load) {
  const { refreshSession } = useAuth();
  const [state, setState] = useState({ data: null, loading: true, error: '' });
  const controller = useRef(null);
  const reload = useCallback(async ({ keepData = false, commandConfirmed = false } = {}) => {
    controller.current?.abort();
    const request = new AbortController(); controller.current = request;
    setState((current) => ({ data: keepData ? current.data : null, loading: true, error: '' }));
    try {
      const data = await load({ signal: request.signal });
      if (!request.signal.aborted) setState({ data, loading: false, error: '' });
    } catch (error) {
      if (request.signal.aborted) return;
      setState((current) => ({ data: keepData && ![401,403,404].includes(error.response?.status) ? current.data : null,
        loading: false, error: commandConfirmed
          ? `A operação foi confirmada pelo servidor, mas não foi possível atualizar os detalhes. ${mensagemOperacional(error)}`
          : mensagemOperacional(error) }));
      if (error.response?.status === 401) await refreshSession();
    }
  }, [load, refreshSession]);
  useEffect(() => { reload(); return () => controller.current?.abort(); }, [reload]);
  function confirm(data) {
    controller.current?.abort();
    setState({ data, loading: false, error: '' });
  }
  return { ...state, reload, confirm };
}
