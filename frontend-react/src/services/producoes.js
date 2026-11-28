import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarProducoes({ signal } = {}) {
  return (await api.get('/producoes', { signal })).data;
}
export async function buscarProducao(id, { signal } = {}) {
  return (await api.get(`/producoes/${id}`, { signal })).data;
}
export async function listarItensPedido({ signal } = {}) {
  return (await api.get('/itens-pedido', { signal })).data;
}
export async function listarRoteiro(id, { signal } = {}) {
  return (await api.get(`/producao-servicos/producao/${id}`, { signal })).data;
}
export async function criarProducao(payload) {
  return (await api.post('/producoes', payload, { headers: await csrfHeaders('POST') })).data;
}
export async function iniciarProducao(id) {
  return (await api.post(`/producoes/${id}/iniciar`, undefined, { headers: await csrfHeaders('POST') })).data;
}

export async function listarProdutos({ signal } = {}) {
  return (await api.get('/produtos', { signal })).data;
}
