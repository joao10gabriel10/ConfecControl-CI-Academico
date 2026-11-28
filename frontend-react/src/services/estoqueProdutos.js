import { api } from './api';

export async function listarEstoqueProdutos({ signal } = {}) {
  return (await api.get('/estoque-produtos', { signal })).data;
}
