import { api } from './api';
import { csrfHeaders } from './csrf';

// Mantém os contratos dos consumidores de produtos em produção e fichas técnicas.
export function cadastroService(path) {
  return {
    async listar({ signal } = {}) { return (await api.get(path, { signal })).data; },
    async buscar(id, { signal } = {}) { return (await api.get(`${path}/${id}`, { signal })).data; },
    async pesquisar(termo, { signal } = {}) {
      return (await api.get(`${path}/buscar`, { params: { termo }, signal })).data;
    },
    async criar(payload) {
      return (await api.post(path, payload, { headers: await csrfHeaders('POST') })).data;
    },
    async atualizar(id, payload) {
      return (await api.put(`${path}/${id}`, payload, { headers: await csrfHeaders('PUT') })).data;
    },
    async excluir(id) {
      const response = await api.delete(`${path}/${id}`, { headers: await csrfHeaders('DELETE') });
      if (response.status !== 204) throw new Error('Exclusão não confirmada.');
    },
  };
}
export const clientes = cadastroService('/clientes');
export const categorias = cadastroService('/categorias');
export const produtos = cadastroService('/produtos');
