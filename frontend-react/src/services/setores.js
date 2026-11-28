import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarSetores({ signal } = {}) {
  return (await api.get('/setores', { signal })).data;
}
export async function criarSetor(payload) {
  return (await api.post('/setores', payload, { headers: await csrfHeaders('POST') })).data;
}
export async function atualizarSetor(id, payload) {
  return (await api.put(`/setores/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
}
export async function excluirSetor(id) {
  const response = await api.delete(`/setores/${id}`, { headers: await csrfHeaders('DELETE') });
  if (response.status !== 204) throw new Error('Exclusão não confirmada.');
}
