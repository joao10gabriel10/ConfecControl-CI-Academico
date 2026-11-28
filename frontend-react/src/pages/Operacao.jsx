import { Link, useSearchParams } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import PageHeader from '../components/PageHeader';
import EmptyState from '../components/EmptyState';
import EtapaStatus from '../components/operacao/EtapaStatus';
import useConsultaOperacional from '../components/operacao/useConsultaOperacional';
import { useAuth } from '../auth/useAuth';
import { listarEtapas } from '../services/operacao';
import './operacao.css';

export default function Operacao() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const producao = params.get('producao');
  const { data, loading, error, reload } = useConsultaOperacional(listarEtapas);
  const items = (data ?? []).filter(e => !producao || String(e.idProducao) === producao);
  return <section className="operacao-page">
    <PageHeader title="Painel operacional" eyebrow="PRODUÇÃO EM ETAPAS"
      description={user.tipo === 'ADMINISTRADOR' ? 'Acompanhe as etapas de todos os setores.' : 'Acompanhe e execute as etapas do seu setor.'} />
    <div className="operacao-toolbar"><span className="operacao-scope"><i className="pi pi-building" aria-hidden="true" />
      {user.tipo === 'ADMINISTRADOR' ? 'Acesso global' : user.setor?.nome ?? 'Setor não informado'}</span>
      <Button label="Atualizar etapas" icon="pi pi-refresh" outlined loading={loading} disabled={loading} onClick={reload} /></div>
    {producao && <p className="operacao-hint">Filtro: produção #{producao}. <Link to="/operacao" className="operacao-detail-link">Ver todas as etapas</Link></p>}
    {error && <p className="operacao-error" role="alert">{error}</p>}
    <section className="operacao-card" aria-label="Etapas operacionais" aria-busy={loading}>
      <div className="operacao-card-heading"><h2>Etapas de produção</h2>{data && <span>{items.length} etapa(s)</span>}</div>
      {loading && <p role="status">Carregando etapas…</p>}
      {!loading && !error && !items.length && <EmptyState title="Nenhuma etapa disponível" description="Não há etapas operacionais para o seu alcance de acesso." />}
      {!!items.length && <div className="operacao-table"><DataTable value={items} dataKey="idEtapa" paginator rows={10} rowsPerPageOptions={[10,25,50]} tableStyle={{ minWidth: '1080px' }}>
        <Column header="Produção" body={(e) => user.tipo === 'ADMINISTRADOR' ? <Link className="operacao-detail-link" to={`/producoes/${e.idProducao}`}>#{e.idProducao}</Link> : `#${e.idProducao}`} />
        <Column field="nomeProduto" header="Produto" body={(e) => e.nomeProduto ?? 'Não informado'} />
        <Column field="nomeServico" header="Serviço" /><Column field="nomeSetor" header="Setor" />
        <Column field="ordemExecucao" header="Ordem" />
        <Column header="Status" body={(e) => <EtapaStatus status={e.statusOperacional} />} />
        {['Recebida','Processada','Perdida','Aprovada'].map((label) => <Column key={label} header={label}
          body={(e) => e[`quantidade${label}`] ?? '—'} />)}
        <Column header="Ações" body={(e) => <Link className="operacao-detail-link" to={`/operacao/etapas/${e.idEtapa}`} aria-label={`Detalhes da etapa ${e.idEtapa}`}>
          <i className="pi pi-arrow-right" aria-hidden="true" /> Detalhes</Link>} />
      </DataTable></div>}
    </section>
  </section>;
}
