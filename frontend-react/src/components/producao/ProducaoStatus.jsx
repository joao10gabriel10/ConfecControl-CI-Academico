import { Tag } from 'primereact/tag';

const statusMap = {
  PLANEJADA: ['Planejada', 'warning'], EM_ANDAMENTO: ['Em andamento', 'info'],
  FINALIZADA: ['Finalizada', 'success'], CANCELADA: ['Cancelada', 'secondary'], PERDA_TOTAL: ['Perda total', 'danger'],
};
export default function ProducaoStatus({ status }) {
  const [label, severity] = statusMap[status] ?? [status || 'Não informado', 'secondary'];
  return <Tag value={label} severity={severity} />;
}
// Datas civis da API não devem sofrer deslocamento de fuso horário.
export function dataCivil(value) {
  if (!value) return 'Não informado';
  return /^\d{4}-\d{2}-\d{2}$/.test(value) ? value.split('-').reverse().join('/') : value;
}
export function pedidoDoItem(item, idItem) {
  if (item?.pedido?.idPedido != null) return `Pedido #${item.pedido.idPedido} · item #${idItem}`;
  return idItem != null ? `Item #${idItem} · pedido não disponível` : 'Sem pedido vinculado';
}

export function origemProducao(origem) {
  return ({ PEDIDO: 'Por pedido', ESTOQUE: 'Para estoque' })[origem] ?? origem ?? 'Não informada';
}
