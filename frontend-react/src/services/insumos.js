import { api } from './api';
import { csrfHeaders } from './csrf';

// Preserva DECIMAL(19,3) antes de JSON.parse, inclusive acima da precisão de Number.
// O scanner consome strings JSON inteiras; não altera números dentro de descrições.
export function lerInsumos(data) {
  if (typeof data !== 'string' || !data) return data;
  const decimal = /^"(estoqueMinimo|quantidadeDisponivel|quantidadeNecessaria|quantidade|quantidadeNecessariaSnapshot)"\s*:\s*(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)$/;
  return JSON.parse(data.replace(/"(?:\\.|[^"\\])*"(?:\s*:\s*-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)?/g, token => {
    const match = decimal.exec(token);
    return match ? `"${match[1]}":"${match[2]}"` : token;
  }));
}
async function get(path, { signal } = {}) {
  return (await api.get(path, { signal, transformResponse: [lerInsumos] })).data;
}
async function write(method, path, payload) {
  return (await api[method](path, payload, { headers: await csrfHeaders(method.toUpperCase()), transformResponse: [lerInsumos] })).data;
}
export const listarMaterias = options => get('/materias-primas', options);
export const criarMateria = payload => write('post', '/materias-primas', payload);
export const atualizarMateria = (id, payload) => write('put', `/materias-primas/${id}`, payload);
export const listarProdutosFicha = options => get('/produtos', options);
export const listarFichas = options => get('/fichas-tecnicas', options);
export const buscarFicha = (id, options) => get(`/fichas-tecnicas/${id}`, options);
export const criarFicha = payload => write('post', '/fichas-tecnicas', payload);
export const atualizarFicha = (id, payload) => write('put', `/fichas-tecnicas/${id}`, payload);
export const listarComposicao = (id, options) => get(`/fichas-tecnicas-itens/ficha/${id}`, options);
export const criarComponente = payload => write('post', '/fichas-tecnicas-itens', payload);
export const atualizarComponente = (id, payload) => write('put', `/fichas-tecnicas-itens/${id}`, payload);
export async function removerComponente(id) {
  const result = await api.delete(`/fichas-tecnicas-itens/${id}`, { headers: await csrfHeaders('DELETE') });
  if (result.status !== 204) throw new Error('Remoção não confirmada.');
}
export const listarEstoqueMaterias = options => get('/estoques-materias-primas', options);
export const listarMovimentosMaterias = options => get('/movimentacoes-materias-primas', options);
export const registrarMovimentoMateria = payload => write('post', '/movimentacoes-materias-primas', payload);
