export function digitosTelefone(value) {
  const digits = String(value ?? '').replace(/[^0-9]/g, '');
  return (digits.length === 12 || digits.length === 13) && digits.startsWith('55') ? digits.slice(2) : digits;
}

export function telefoneValido(value) {
  const raw = String(value ?? '').trim();
  return /^\+?[0-9() .\s-]+$/.test(raw) && (!raw.startsWith('+') || raw.startsWith('+55'))
    && /^[1-9]{2}[0-9]{8,9}$/.test(digitosTelefone(raw));
}

export function mascaraTelefone(value) {
  const raw = String(value ?? '');
  if (raw && !/^\+?[0-9() .\s-]+$/.test(raw)) return raw;
  const digits = digitosTelefone(raw);
  if (digits.length > 11) return raw; // Não corta dígitos silenciosamente.
  if (!digits) return '';
  if (digits.length <= 2) return `(${digits}`;
  const local = digits.slice(2), split = local.length > 8 ? 5 : 4;
  return `(${digits.slice(0, 2)}) ${local.slice(0, split)}${local.length > split ? `-${local.slice(split)}` : ''}`;
}

// Parser de valores em REAIS, usado apenas após a máscara ou para carregar a API.
export function precoDecimal(value) {
  let text = String(value ?? '').trim();
  if (/^\d{1,3}(?:\.\d{3})+,\d{1,2}$/.test(text)) text = text.replaceAll('.', '');
  text = text.replace(',', '.');
  if (!/^\d{1,10}(?:\.\d{1,2})?$/.test(text) || !/[1-9]/.test(text)) return null;
  const [integer, fraction = ''] = text.split('.');
  return `${integer}.${fraction.padEnd(2, '0')}`;
}

export function exibirPrecoDecimal(value) {
  const decimal = precoDecimal(value);
  if (decimal === null) return value == null ? '' : String(value);
  const [integer, fraction] = decimal.split('.');
  return `${integer.replace(/^0+(?=\d)/, '').replace(/\B(?=(\d{3})+(?!\d))/g, '.')},${fraction}`;
}

// Digitação como calculadora: os dois últimos dígitos são sempre centavos.
export function mascaraCentavos(value) {
  const raw = String(value ?? '');
  if (!raw.trim()) return '';
  if (!/^[0-9.,\s]+$/.test(raw)) return raw;
  const digits = raw.replace(/[^0-9]/g, '').replace(/^0+(?=\d)/, '');
  if (!digits) return '';
  const padded = digits.padStart(3, '0');
  return `${padded.slice(0, -2).replace(/\B(?=(\d{3})+(?!\d))/g, '.')},${padded.slice(-2)}`;
}

export function precoColado(value) {
  const raw = String(value).trim().replace(/^R\$\s*/, '');
  // Com separador explícito, a colagem é decimal; sem separador, são centavos.
  if (/[.,]/.test(raw)) return precoDecimal(raw) === null ? raw : exibirPrecoDecimal(raw);
  return mascaraCentavos(raw);
}

export const normalizarNomeCategoria = value => String(value ?? '').replace(/\s+/g, ' ').trim();
