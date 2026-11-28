export const unidades = ['UNIDADE', 'METRO', 'QUILO', 'LITRO'];
export function decimalInsumo(value, positivo = false) {
  const text = String(value ?? '').trim();
  if (!/^\d{1,16}(?:[.,]\d{1,3})?$/.test(text))
    throw new Error('Informe até 16 dígitos inteiros e 3 casas decimais, sem separador de milhar.');
  const [inteiro, fracao = ''] = text.replace(',', '.').split('.');
  const result = `${inteiro.replace(/^0+(?=\d)/, '')}.${fracao.padEnd(3, '0')}`;
  if (positivo && BigInt(result.replace('.', '')) === 0n) throw new Error('A quantidade deve ser maior que zero.');
  return result;
}
export function escalado(value) {
  if (value == null || value === '') return null;
  try { return BigInt(decimalInsumo(value).replace('.', '')); } catch { return null; }
}
export function quantidadeInsumo(value) {
  if (value == null || value === '') return 'Não informada';
  try {
    const [inteiro, fracao] = decimalInsumo(value).split('.');
    return `${BigInt(inteiro).toLocaleString('pt-BR')},${fracao}`;
  } catch { return String(value); }
}
export function inteiroPositivo(value) {
  if (!/^\d+$/.test(String(value)) || !Number.isInteger(Number(value)) || Number(value) <= 0 || Number(value) > 2147483647)
    throw new Error('Informe um número inteiro entre 1 e 2147483647.');
  return Number(value);
}
export function dataValida(value) {
  const data = new Date(`${value}T12:00:00Z`);
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value) || value.startsWith('0000') || !Number.isFinite(data.getTime()) || data.toISOString().slice(0,10) !== value)
    throw new Error('Informe uma data válida.');
  return value;
}
export function nomeObrigatorio(value) {
  if (!value?.trim() || value.length > 255) throw new Error('Informe um nome com até 255 caracteres.');
  return value.trim();
}
export function descricaoValida(value) {
  if ((value?.length ?? 0) > 255) throw new Error('O texto deve ter no máximo 255 caracteres.');
  return value?.trim() || null;
}
