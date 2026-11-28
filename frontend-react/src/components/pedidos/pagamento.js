export const formasPagamento = [
  { value: 'PIX', label: 'PIX' },
  { value: 'CARTAO_CREDITO', label: 'Cartão de crédito' },
  { value: 'CARTAO_DEBITO', label: 'Cartão de débito' },
  { value: 'DINHEIRO', label: 'Dinheiro' },
];
export function normalizarPagamento(valor) {
  const chave = String(valor ?? '').trim().normalize('NFD').replace(/[\u0300-\u036f]/g, '').toUpperCase().replace(/[\s-]+/g, '_');
  return ({ PIX: 'PIX', CARTAO_CREDITO: 'CARTAO_CREDITO', CARTAO_DE_CREDITO: 'CARTAO_CREDITO', CARTAO_DEBITO: 'CARTAO_DEBITO', CARTAO_DE_DEBITO: 'CARTAO_DEBITO', DINHEIRO: 'DINHEIRO' })[chave] ?? '';
}
export const rotuloPagamento = valor => formasPagamento.find(opcao => opcao.value === normalizarPagamento(valor))?.label ?? (valor == null ? 'Não informada' : `${valor} (histórico)`);
