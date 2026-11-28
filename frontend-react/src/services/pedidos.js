import { api } from './api';
import { csrfHeaders } from './csrf';
import { listarProducoes } from './producoes';

export async function listarPedidos({ signal } = {}) {
  return (await api.get('/pedidos', { signal })).data;
}
export async function buscarPedido(id, { signal } = {}) {
  return (await api.get(`/pedidos/${id}`, { signal })).data;
}
export async function listarItens(id, { signal } = {}) {
  return (await api.get(`/itens-pedido/pedido/${id}`, { signal })).data;
}
export async function listarContas({ signal } = {}) {
  return (await api.get('/contas-receber', { signal })).data;
}
export async function criarPedido(payload, chave) {
  return (await api.post('/pedidos/com-itens', payload, { headers: { ...await csrfHeaders('POST'), 'Idempotency-Key': chave } })).data;
}
export async function criarItem(payload, chave) {
  return (await api.post('/itens-pedido', payload, { headers: { ...await csrfHeaders('POST'), 'Idempotency-Key': chave } })).data;
}
export async function atualizarPedido(id, payload) {
  return (await api.put(`/pedidos/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
}

export async function carregarDetalhe(id, options) {
  const results = await Promise.allSettled([buscarPedido(id, options), listarItens(id, options), listarProducoes(options), listarContas(options)]);
  for (const result of results.slice(0, 2)) if (result.status === 'rejected') throw result.reason;
  return { pedido: results[0].value, itens: results[1].value,
    producoes: results[2].status === 'fulfilled' ? results[2].value : null,
    contas: results[3].status === 'fulfilled' ? results[3].value : null,
    auxErrors: results.slice(2).flatMap((r, i) => r.status === 'rejected' ? [{ resource: i === 0 ? 'produções' : 'contas a receber', error: r.reason }] : []) };
}
