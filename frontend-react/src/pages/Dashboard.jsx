import { useState } from 'react';
import { Card } from 'primereact/card';
import { Link } from 'react-router-dom';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import ProducaoStatus from '../components/producao/ProducaoStatus';
import { listarPedidos } from '../services/pedidos';
import { listarProducoes } from '../services/producoes';
import { listarEstoqueMaterias } from '../services/insumos';
import { api } from '../services/api';
import { pedidosAbertos, producoesComStatus, producoesRecentes, estoquesBaixos, situacaoPorEtapa } from '../services/dashboard';
import './dashboard.css';

const listarEtapas = async ({ signal } = {}) => (await api.get('/producao-servicos', { signal })).data;
function Estado({ consulta, nome }) {
  if (consulta.loading) return <p role="status">Carregando {nome}…</p>;
  if (consulta.error) return <p role="alert">Não foi possível carregar {nome}. {consulta.error}</p>;
  return null;
}
function Metrica({ titulo, icone, consulta, valor, detalhe }) {
  return <Card className="metric-card"><div className="metric-heading"><h2>{titulo}</h2><i className={`pi ${icone}`} aria-hidden="true" /></div>
    <div className="metric-value">{consulta.data ? valor : '—'}</div>
    <p>{consulta.loading ? 'Carregando…' : consulta.error ? 'Não foi possível carregar' : detalhe}</p></Card>;
}
export default function Dashboard() {
  const pedidos = useConsultaAdministrativa(listarPedidos);
  const producoes = useConsultaAdministrativa(listarProducoes);
  const estoque = useConsultaAdministrativa(listarEstoqueMaterias);
  const etapas = useConsultaAdministrativa(listarEtapas);
  const [atualizando, setAtualizando] = useState(false);
  async function atualizar() {
    setAtualizando(true);
    try { await Promise.all([pedidos.reload(), producoes.reload(), estoque.reload(), etapas.reload()]); } finally { setAtualizando(false); }
  }
  const recentes = producoes.data && producoesRecentes(producoes.data);
  const baixos = estoque.data && estoquesBaixos(estoque.data);
  const situacao = producoes.data && etapas.data && situacaoPorEtapa(producoes.data, etapas.data);
  return <>
    <PageHeader title="Dashboard" eyebrow="VISÃO GERAL" description="Acompanhe os principais pontos da sua operação em um só lugar." />
    <div className="dashboard-actions"><button type="button" onClick={atualizar} disabled={atualizando}>Atualizar dados</button></div>
    <section className="metrics-grid" aria-label="Indicadores da operação">
      <Metrica titulo="Pedidos em aberto" icone="pi-shopping-bag" consulta={pedidos} valor={pedidos.data && pedidosAbertos(pedidos.data)} detalhe="Pedidos abertos ou pendentes" />
      <Metrica titulo="Produções planejadas" icone="pi-calendar" consulta={producoes} valor={producoes.data && producoesComStatus(producoes.data, 'PLANEJADA')} detalhe="Ordens planejadas" />
      <Metrica titulo="Produções em andamento" icone="pi-cog" consulta={producoes} valor={producoes.data && producoesComStatus(producoes.data, 'EM_ANDAMENTO')} detalhe="Ordens em andamento" />
      <Metrica titulo="Estoques abaixo do mínimo" icone="pi-box" consulta={estoque} valor={baixos?.length} detalhe="Matérias-primas com saldo registrado" />
    </section>
    <div className="dashboard-grid">
      <Card className="production-panel" title="Produção recente" subTitle="Últimas ordens cadastradas, por número da produção">
        <Estado consulta={producoes} nome="produções" />
        {recentes && (recentes.length ? <ul className="dashboard-list">{recentes.map(p => <li key={p.idProducao}><Link to={`/producoes/${p.idProducao}`}>#{p.idProducao} · {p.produto?.nome || 'Produto não informado'}</Link><ProducaoStatus status={p.status} /></li>)}</ul> : <p>Nenhuma produção cadastrada.</p>)}
      </Card>
      <Card title="Situação da produção" subTitle="Ordens em andamento por próxima etapa não concluída">
        <Estado consulta={producoes} nome="produções" /><Estado consulta={etapas} nome="etapas" />
        {situacao && <>{situacao.grupos.length ? <ul className="dashboard-list">{situacao.grupos.map(([nome, total]) => <li key={nome}><span>{nome}</span><strong>{total}</strong></li>)}</ul> : <p>Nenhuma ordem em andamento com etapa identificada.</p>}
          {situacao.semEtapa > 0 && <p>{situacao.semEtapa} ordem(ns) em andamento sem etapa atual identificável, incluindo roteiros legados ou concluídos.</p>}</>}
      </Card>
      <Card title="Alertas de estoque" subTitle="Matérias-primas com saldo registrado abaixo do mínimo">
        <Estado consulta={estoque} nome="saldos de matérias-primas" />
        {baixos && (baixos.length ? <ul className="dashboard-list">{baixos.map(e => <li key={e.idEstoqueMateriaPrima}><span>{e.materiaPrima?.nome || 'Matéria-prima não informada'}</span><Link to="/estoque-materias-primas">Consultar saldo</Link></li>)}</ul> : <p>Nenhum saldo registrado abaixo do mínimo.</p>)}
        <p className="dashboard-note">Materiais sem saldo registrado não são considerados zero. Produtos acabados não possuem mínimo cadastrado para este cálculo.</p>
      </Card>
      <Card title="Explore os módulos" subTitle="A estrutura da sua gestão já está organizada"><div className="quick-links">
        <Link to="/pedidos"><i className="pi pi-shopping-bag" aria-hidden="true" /><span>Comercial<small>Pedidos da confecção</small></span><i className="pi pi-arrow-up-right" aria-hidden="true" /></Link>
        <Link to="/producoes"><i className="pi pi-cog" aria-hidden="true" /><span>Produção<small>Ordens e acompanhamento</small></span><i className="pi pi-arrow-up-right" aria-hidden="true" /></Link>
        <Link to="/estoque-produtos"><i className="pi pi-box" aria-hidden="true" /><span>Estoque<small>Produtos acabados</small></span><i className="pi pi-arrow-up-right" aria-hidden="true" /></Link>
      </div></Card>
    </div>
  </>;
}
