import { precoDecimal } from '../cadastros/valores';
import { formasPagamento } from './pagamento';

const maximoCentavos = 999999999999n;
export const normalizarStatus = value => String(value ?? '').trim().toUpperCase();
export const inteiroPositivo = value => /^\d+$/.test(String(value)) && Number(value) > 0 && Number(value) <= 2147483647;
export function dataValida(value) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value) || value.startsWith('0000')) return false;
  const date = new Date(`${value}T12:00:00Z`);
  return Number.isFinite(date.getTime()) && date.toISOString().slice(0, 10) === value;
}
export function centavos(value) {
  const decimal = precoDecimal(value);
  return decimal === null ? null : BigInt(decimal.replace('.', ''));
}
export function decimalCentavos(value) {
  return `${value / 100n}.${String(value % 100n).padStart(2, '0')}`;
}
export function subtotal(item) {
  const price = centavos(item.precoUnitario);
  return price === null || !inteiroPositivo(item.quantidade) ? null : price * BigInt(item.quantidade);
}
export function totalItens(itens) {
  let total = 0n;
  for (const item of itens) {
    const value = subtotal(item);
    if (value === null) return null;
    total += value;
  }
  return total > 0n && total <= maximoCentavos ? total : null;
}
const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
export function moeda(value) {
  return value == null || !Number.isFinite(Number(value)) ? 'Não informado' : currency.format(Number(value));
}
export const moedaCentavos = value => value === null ? '—' : moeda(decimalCentavos(value));

export function validarPedido(values, itens, clientes, produtos, edit = false) {
  const errors = {};
  if (!edit && !clientes.some(c => c.idCliente === Number(values.idCliente))) errors.idCliente = 'Selecione um cliente existente.';
  if (!dataValida(values.dataPedido)) errors.dataPedido = 'Informe uma data válida.';
  if (!edit || values.condicaoPagamento || values.vencimentoAcordado) {
    if (!['A_VISTA','A_PRAZO'].includes(values.condicaoPagamento)) errors.condicaoPagamento = 'Informe a condição de pagamento.';
    if (!dataValida(values.vencimentoAcordado) || values.vencimentoAcordado < values.dataPedido || (values.condicaoPagamento === 'A_VISTA' && values.vencimentoAcordado !== values.dataPedido)) errors.vencimentoAcordado = 'Informe um vencimento válido para a condição escolhida.';
  }
  if (!values.formaPagamento?.trim() || (!edit && !formasPagamento.some(opcao => opcao.value === values.formaPagamento))) errors.formaPagamento = 'Selecione uma forma de pagamento válida.';
  if (!inteiroPositivo(values.parcelas)) errors.parcelas = 'Informe parcelas inteiras entre 1 e 2147483647.';
  if (!edit) {
    if (!itens.length) errors.itens = 'Inclua pelo menos um produto.';
    itens.forEach((item, index) => {
      if (!produtos.some(p => p.idProduto === Number(item.idProduto))) errors[`produto-${index}`] = 'Selecione um produto existente.';
      if (!inteiroPositivo(item.quantidade)) errors[`quantidade-${index}`] = 'Informe uma quantidade inteira positiva, até 2147483647.';
      if (centavos(item.precoUnitario) === null) errors[`preco-${index}`] = 'Informe um preço positivo com até 10 dígitos inteiros e 2 casas decimais.';
    });
    if (itens.length && totalItens(itens) === null) errors.total = 'Confira os itens. O total deve ser positivo e não superar R$ 9.999.999.999,99.';
  }
  return errors;
}

export function producoesDoItem(itens, producoes) {
  const ids = new Set(itens.map(i => i.idItemPedido));
  // O vínculo histórico é a autoridade, mesmo em respostas legadas sem origem.
  return producoes.filter(p => ids.has(p.idItemPedido));
}
export function saldoPlanejamento(item, producoes) {
  if (!inteiroPositivo(item.quantidade)) return null;
  const vinculadas = producoes.filter(p => p.idItemPedido === item.idItemPedido && normalizarStatus(p.status) !== 'CANCELADA');
  if (vinculadas.some(p => !inteiroPositivo(p.quantidadePlanejada))) return null;
  const saldo = Number(item.quantidade) - vinculadas.reduce((sum, p) => sum + Number(p.quantidadePlanejada), 0);
  return Number.isSafeInteger(saldo) && saldo >= 0 ? saldo : null;
}
export function motivoBloqueioEdicao({ pedido, itens, producoes, contas }) {
  if (!['ABERTO', 'PENDENTE'].includes(normalizarStatus(pedido.status))) return 'A situação atual permite apenas consulta nesta interface.';
  if (producoesDoItem(itens, producoes).length) return 'Pedido com produção vinculada: dados históricos preservados.';
  if (contas.some(c => c.pedido?.idPedido === pedido.idPedido)) return 'Pedido com conta a receber vinculada: dados financeiros preservados.';
  if (!pedido.cliente?.idCliente || !dataValida(pedido.dataPedido) || !inteiroPositivo(pedido.parcelas)
      || !pedido.formaPagamento?.trim() || centavos(pedido.valorTotal) === null) return 'Dados legados incompletos ou fora do formato suportado. Apenas consulta.';
  return '';
}
export function assinatura(detalhe) {
  const { pedido: p, itens } = detalhe;
  return JSON.stringify([p.idPedido, p.cliente?.idCliente, p.dataPedido, p.status, p.formaPagamento, p.parcelas, p.valorTotal, p.condicaoPagamento, p.vencimentoAcordado,
    [...itens].sort((a,b) => a.idItemPedido - b.idItemPedido).map(i => [i.idItemPedido, i.produto?.idProduto, i.quantidade, String(i.precoUnitario)])]);
}
