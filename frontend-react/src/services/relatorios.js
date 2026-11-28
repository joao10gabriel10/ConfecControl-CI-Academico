import { escalado } from '../components/insumos/valores';

export function resumoProduzido(producoes) {
  let total = 0n, ausentes = 0;
  for (const p of producoes) {
    if (p.quantidadeProduzida == null || !Number.isSafeInteger(p.quantidadeProduzida) || p.quantidadeProduzida < 0) ausentes++;
    else total += BigInt(p.quantidadeProduzida);
  }
  return { total, ausentes };
}
export function situacaoMinimo(item) {
  const saldo = escalado(item.quantidadeDisponivel), minimo = escalado(item.materiaPrima?.estoqueMinimo);
  if (saldo == null || minimo == null) return 'Não calculável';
  return saldo < minimo ? 'Abaixo do mínimo' : 'No mínimo ou acima';
}
export function resumirMaterias(itens) {
  return itens.reduce((acc, item) => { const situacao = situacaoMinimo(item); if (situacao === 'Abaixo do mínimo') acc.abaixo++; if (situacao === 'Não calculável') acc.indisponivel++; return acc; }, { abaixo: 0, indisponivel: 0 });
}
export function filtrarRegistros(registros, { busca = '', status = '', inicio = '', fim = '' }, { campoData, produto } = {}) {
  const termo = busca.trim().toLocaleLowerCase('pt-BR');
  return registros.filter(r => {
    const nome = produto ? produto(r) : '';
    const data = campoData ? r[campoData] : null;
    return (!termo || String(nome ?? '').toLocaleLowerCase('pt-BR').includes(termo))
      && (!status || r.status === status)
      && (!inicio || (data && data >= inicio)) && (!fim || (data && data <= fim));
  });
}
export function csvSeguro(cabecalhos, linhas) {
  function celula(valor) {
    let texto = valor == null ? '' : String(valor);
    // Planilhas não devem interpretar texto fornecido pelo usuário como fórmula.
    if (/^[\s\u0000-\u001f]*[=+\-@]/.test(texto)) texto = `'${texto}`;
    return `"${texto.replace(/"/g, '""')}"`;
  }
  return '\ufeff' + [cabecalhos, ...linhas].map(linha => linha.map(celula).join(';')).join('\r\n');
}
export function baixarCsv(nome, cabecalhos, linhas) {
  const url = URL.createObjectURL(new Blob([csvSeguro(cabecalhos, linhas)], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a'); link.href = url; link.download = nome; document.body.appendChild(link); link.click(); link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 0);
}
