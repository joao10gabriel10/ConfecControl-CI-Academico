import { dataValida } from '../pedidos/regras';

export function dataLocalHoje(agora = new Date()) {
  return `${agora.getFullYear()}-${String(agora.getMonth() + 1).padStart(2, '0')}-${String(agora.getDate()).padStart(2, '0')}`;
}
export function pendente(conta) {
  return typeof conta.status === 'string' && conta.status.trim().toUpperCase() === 'PENDENTE';
}
export function acompanhamento(conta, hoje = dataLocalHoje()) {
  if (!pendente(conta)) return 'Não classificada como pendente';
  if (!dataValida(conta.dataVencimento)) return 'Pendente · vencimento não informado ou inválido';
  return conta.dataVencimento < hoje ? 'Pendente · vencida' : 'Pendente · a vencer ou vence hoje';
}
function centavosConta(value) {
  if (value == null || !['number', 'string'].includes(typeof value)) return null;
  const s = String(value).trim();
  if (!/^\d+(?:\.\d{1,2})?$/.test(s)) return null;
  const [inteiro, fracao = ''] = s.split('.');
  const resultado = BigInt(inteiro) * 100n + BigInt(fracao.padEnd(2, '0'));
  // A API usa Double; respeita o mesmo limite monetário exato adotado no módulo de pedidos.
  return resultado > 0n && resultado <= 999999999999n ? resultado : null;
}
export function resumoPendentes(contas) {
  const lista = contas.filter(pendente);
  let total = 0n, invalidos = 0;
  for (const conta of lista) {
    const value = centavosConta(conta.valor);
    if (value == null) invalidos++; else total += value;
  }
  return { quantidade: lista.length, total: invalidos ? null : total, invalidos, outrasSituacoes: contas.length - lista.length };
}
export function moedaCentavosExata(value) {
  if (value == null) return 'Não calculável';
  return `R$ ${(value / 100n).toLocaleString('pt-BR')},${String(value % 100n).padStart(2, '0')}`;
}
