import axios from 'axios';
import { api } from './api';

let token = null;
let pending = null;
let generation = 0;
let controller = null;

export function discardCsrf() {
  generation += 1;
  token = null;
  controller?.abort();
  controller = null;
  pending = null;
}

export function getCsrf() {
  if (token) return Promise.resolve(token);
  if (pending) return pending;
  const current = generation;
  controller = new AbortController();
  pending = api.get('/csrf', { signal: controller.signal }).then(({ data }) => {
    if (current !== generation) throw new axios.CanceledError('CSRF descartado.');
    if (!data?.headerName || !data?.token || !data?.parameterName) {
      throw new Error('Resposta CSRF inválida.');
    }
    token = Object.freeze({ headerName: data.headerName, parameterName: data.parameterName, token: data.token });
    return token;
  }).finally(() => {
    if (current === generation) { pending = null; controller = null; }
  });
  return pending;
}

// Aplicação explícita, sem interceptor ou repetição automática de mutações.
export async function csrfHeaders(method) {
  if (!['POST', 'PUT', 'PATCH', 'DELETE'].includes(method.toUpperCase())) return {};
  const csrf = await getCsrf();
  return { [csrf.headerName]: csrf.token };
}
