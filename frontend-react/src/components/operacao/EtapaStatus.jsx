import { Tag } from 'primereact/tag';

const statuses = {
  PENDENTE: { label: 'Pendente', severity: 'warning' },
  EM_ANDAMENTO: { label: 'Em andamento', severity: 'info' },
  CONCLUIDA: { label: 'Concluída', severity: 'success' },
};
export default function EtapaStatus({ status }) {
  const item = statuses[status] ?? { label: 'Não informado', severity: 'secondary' };
  return <Tag value={item.label} severity={item.severity} />;
}
