import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarFuncionarios({ signal } = {}) {
  return (await api.get('/funcionarios', { signal })).data;
}

export async function criarFuncionario(payload) {
  return (await api.post('/funcionarios', payload, { headers: await csrfHeaders('POST') })).data;
}

export async function atualizarFuncionario(id, payload) {
  return (await api.put(`/funcionarios/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
}
