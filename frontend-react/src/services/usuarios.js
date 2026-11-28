import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarUsuarios({ signal } = {}) {
  return (await api.get('/usuarios', { signal })).data;
}
export async function criarUsuario(payload) {
  return (await api.post('/usuarios', payload, { headers: await csrfHeaders('POST') })).data;
}
export async function atualizarUsuario(id, payload) {
  return (await api.put(`/usuarios/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
}
