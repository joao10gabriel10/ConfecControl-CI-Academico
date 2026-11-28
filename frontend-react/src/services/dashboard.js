import { escalado } from '../components/insumos/valores';

export const pedidosAbertos = pedidos => pedidos.filter(p => ['ABERTO', 'PENDENTE'].includes((p.status ?? '').trim().toUpperCase())).length;
export const producoesComStatus = (producoes, status) => producoes.filter(p => p.status === status).length;
export const producoesRecentes = producoes => [...producoes].sort((a, b) => b.idProducao - a.idProducao).slice(0, 5);
export function estoquesBaixos(estoques) {
  return estoques.filter(e => {
    const saldo = escalado(e.quantidadeDisponivel), minimo = escalado(e.materiaPrima?.estoqueMinimo);
    return saldo !== null && minimo !== null && saldo < minimo;
  });
}
// Uma ordem em andamento aparece na primeira etapa operacional ainda não concluída.
export function situacaoPorEtapa(producoes, etapas) {
  const grupos = new Map(); let semEtapa = 0;
  for (const producao of producoes.filter(p => p.status === 'EM_ANDAMENTO')) {
    const roteiro = etapas.filter(e => e.producao?.idProducao === producao.idProducao && e.statusOperacional)
      .sort((a, b) => (a.ordemExecucao ?? Infinity) - (b.ordemExecucao ?? Infinity));
    const etapa = producao.roteiroCongelado && roteiro.find(e => e.statusOperacional !== 'CONCLUIDA');
    if (!etapa || !etapa.nomeServicoSnapshot) { semEtapa++; continue; }
    const nome = etapa.nomeServicoSnapshot;
    grupos.set(nome, (grupos.get(nome) ?? 0) + 1);
  }
  return { grupos: [...grupos].sort((a, b) => a[0].localeCompare(b[0], 'pt-BR')), semEtapa };
}
