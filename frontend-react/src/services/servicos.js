import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarServicos({ signal } = {}) {
  return (await api.get('/servicos', { signal })).data;
}
export async function criarServico(payload) {
  return (await api.post('/servicos', payload, { headers: await csrfHeaders('POST') })).data;
}
export async function atualizarServico(id, payload) {
  return (await api.put(`/servicos/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
}
export async function alterarSituacaoServico(id, ativo) {
  return (await api.patch(`/servicos/${id}/situacao`, { ativo }, { headers: await csrfHeaders('PATCH') })).data;
}
export async function excluirServico(id) {
  const response = await api.delete(`/servicos/${id}`, { headers: await csrfHeaders('DELETE') });
  if (response.status !== 204) throw new Error('Exclusão não confirmada.');
}
