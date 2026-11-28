/** LocalDateTime e horario de calendario sem fuso: nao o converte para um instante. */
export function formatarHorario(value) {
  if (value == null || value === '') return '—';
  if (typeof value !== 'string') return 'Não informado';
  const match = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2})(?:\.\d{1,9})?)?$/.exec(value);
  if (!match) return 'Não informado';
  const [, year, month, day, hour, minute, second = '00'] = match;
  const y = Number(year), m = Number(month), d = Number(day);
  const leap = y % 4 === 0 && (y % 100 !== 0 || y % 400 === 0);
  const days = [31, leap ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31];
  if (m < 1 || m > 12 || d < 1 || d > days[m - 1] || Number(hour) > 23 || Number(minute) > 59 || Number(second) > 59)
    return 'Não informado';
  return `${day}/${month}/${year} ${hour}:${minute}:${second}`;
}
