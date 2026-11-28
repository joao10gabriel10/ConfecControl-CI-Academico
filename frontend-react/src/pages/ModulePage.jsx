import { Card } from 'primereact/card';
import { Tag } from 'primereact/tag';
import PageHeader from '../components/PageHeader';
import EmptyState from '../components/EmptyState';

export default function ModulePage({ module }) {
  return <><PageHeader title={module.label} description="Mais uma parte da sua operação no ConfecControl." />
    <Card className="module-placeholder"><Tag value="Próxima etapa" severity="secondary" /><EmptyState icon={module.icon} title="Este módulo será implementado posteriormente" description="A navegação está pronta. As funcionalidades e os dados deste módulo serão disponibilizados nas próximas etapas do projeto." /></Card>
  </>;
}
