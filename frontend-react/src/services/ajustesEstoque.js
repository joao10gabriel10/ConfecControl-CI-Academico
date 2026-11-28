import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarAjustes({ signal } = {}) {
  return (await api.get('/ajustes-estoque', { signal })).data;
}
export async function registrarAjuste(payload) {
  return (await api.post('/ajustes-estoque', payload, { headers: await csrfHeaders('POST') })).data;
}
