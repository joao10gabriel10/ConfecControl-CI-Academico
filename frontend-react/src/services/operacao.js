import { api } from './api';
import { csrfHeaders } from './csrf';

export async function listarEtapas({ signal } = {}) {
  return (await api.get('/meu-setor/producoes', { signal })).data;
}
export async function buscarEtapa(id, { signal } = {}) {
  return (await api.get(`/meu-setor/etapas/${id}`, { signal })).data;
}
export async function iniciarEtapa(id) {
  return (await api.post(`/producao-servicos/${id}/iniciar`, undefined,
    { headers: await csrfHeaders('POST') })).data;
}
export async function concluirEtapa(id, { quantidadeProcessada, quantidadePerdida }) {
  return (await api.post(`/producao-servicos/${id}/concluir`, { quantidadeProcessada, quantidadePerdida },
    { headers: await csrfHeaders('POST') })).data;
}

export function mensagemOperacional(error) {
  const status = error.response?.status;
  if (status === 401) return 'Sua sessão expirou. Verificando o acesso novamente.';
  if (status === 403) return 'Acesso não permitido ou solicitação de segurança inválida. A operação não foi repetida.';
  if (status === 404) return 'Etapa não encontrada ou indisponível para consulta operacional.';
  if (status === 400 || status === 409) return error.response.data?.message
    || (status === 400 ? 'Confira as quantidades e as regras de execução da etapa.' : 'Conflito na operação. Atualize os dados antes de tentar novamente.');
  return 'Serviço indisponível. Atualize os dados para conferir o resultado antes de tentar novamente.';
}
