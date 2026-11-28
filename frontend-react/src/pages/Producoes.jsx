import { useMemo, useRef, useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import PageHeader from '../components/PageHeader';
import ProducaoStatus, { dataCivil, pedidoDoItem, origemProducao } from '../components/producao/ProducaoStatus';
import ProducaoFormDialog from '../components/producao/ProducaoFormDialog';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/producoes';
import { mensagemAdministrativa } from '../services/mensagemAdministrativa';
import './producao-estoque.css';

export default function Producoes() {
  const consulta = useConsultaAdministrativa(service.listarProducoes);
  const pedidos = useConsultaAdministrativa(service.listarItensPedido);
  const { refreshSession } = useAuth();
  const [origem, setOrigem] = useState(null);
  const [search, setSearch] = useState(''); const [status, setStatus] = useState(null); const [first, setFirst] = useState(0);
  const [form, setForm] = useState(false); const [saving, setSaving] = useState(false);
  const [error, setError] = useState(''); const [fields, setFields] = useState({}); const [notice, setNotice] = useState('');
  const busy = useRef(false); const alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  const itemMap = useMemo(() => new Map((pedidos.data ?? []).map(i => [i.idItemPedido,i])), [pedidos.data]);
  const filtered = useMemo(() => (consulta.data ?? []).filter(p => {
    const item = itemMap.get(p.idItemPedido);
    const text = `${p.idProducao} ${p.produto?.nome ?? ''} ${pedidoDoItem(item,p.idItemPedido)} ${item?.pedido?.cliente?.nome ?? ''}`.toLocaleLowerCase();
    return (origem === null || p.origem === origem) && (status === null || p.status === status) && text.includes(search.trim().toLocaleLowerCase());
  }).sort((a,b) => b.idProducao - a.idProducao), [consulta.data,itemMap,search,status,origem]);
  async function save(payload) {
    if (busy.current) return;
    busy.current = true; setSaving(true); setError(''); setFields({});
    try {
      const result = await service.criarProducao(payload);
      if (!alive.current) return;
      consulta.confirm([...(consulta.data ?? []).filter(p => p.idProducao !== result.idProducao),result]);
      setFirst(0); setOrigem(null); setStatus(null); setSearch(''); setForm(false); setNotice(`Produção #${result.idProducao} criada como planejada. Abra os detalhes para iniciar.`);
    } catch (failure) {
      if (!alive.current) return;
      setError(mensagemAdministrativa(failure)); setFields(failure.response?.data?.fieldErrors ?? {});
      if (failure.response?.status === 401) await refreshSession();
    } finally { busy.current = false; if (alive.current) setSaving(false); }
  }
  return <section className="producao-page operacao-page">
    <PageHeader title="Produções" eyebrow="PLANEJAMENTO E ACOMPANHAMENTO" description="Planeje por pedido ou para estoque, inicie a produção e acompanhe o roteiro congelado." />
    <div className="operacao-toolbar"><div className="producao-actions">
      <Button label="Nova produção" icon="pi pi-plus" disabled={saving || consulta.loading || !consulta.data} onClick={() => { setForm(true); setError(''); setFields({}); setNotice(''); }} />
      <Button label="Atualizar produções" outlined icon="pi pi-refresh" disabled={saving || consulta.loading} onClick={() => { setNotice(''); consulta.reload(); pedidos.reload(); }} /></div>
      <Link className="operacao-detail-link" to="/operacao">Painel operacional</Link></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {consulta.error && <p role="alert" className="operacao-error">{consulta.error}</p>}
    {pedidos.error && <p role="alert" className="operacao-error">Não foi possível consultar os pedidos vinculados. {pedidos.error}</p>}
    <section className="operacao-card" aria-label="Listagem de produções" aria-busy={consulta.loading}>
      <div className="producao-filters"><label htmlFor="producao-busca">Buscar produção, produto ou pedido<InputText id="producao-busca" value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></label>
        <div><label htmlFor="producao-situacao">Situação</label><Dropdown inputId="producao-situacao" value={status} optionValue="value" onChange={e => { setStatus(e.value); setFirst(0); }}
          options={[{ label: 'Todas', value: null },{ label: 'Planejada', value: 'PLANEJADA' },{ label: 'Em andamento', value: 'EM_ANDAMENTO' },{ label: 'Finalizada', value: 'FINALIZADA' },{ label: 'Cancelada', value: 'CANCELADA' },{ label: 'Perda total', value: 'PERDA_TOTAL' }]} /></div>
        <div><label htmlFor="producao-filtro-origem">Origem</label>
        <Dropdown inputId="producao-filtro-origem" value={origem} onChange={e => { setOrigem(e.value); setFirst(0); }}
          options={[{ label: 'Todas as origens', value: null }, { label: 'Por pedido', value: 'PEDIDO' }, { label: 'Para estoque', value: 'ESTOQUE' }]} /></div></div>
      {consulta.loading && <p role="status">Carregando produções…</p>}
      {consulta.data && <div className="operacao-table"><DataTable value={filtered} dataKey="idProducao" paginator rows={10} first={first} onPage={e => setFirst(e.first)}
        emptyMessage={consulta.data.length ? 'Nenhuma produção corresponde aos filtros.' : 'Nenhuma produção cadastrada.'} tableStyle={{ minWidth: '1000px' }}>
        <Column header="Produção" body={p => `#${p.idProducao}`} /><Column header="Produto" body={p => p.produto?.nome ?? 'Não informado'} />
        <Column header="Origem" body={p => origemProducao(p.origem)} />
        <Column header="Pedido / item" body={p => p.origem === 'ESTOQUE' ? 'Produção interna' : pedidoDoItem(itemMap.get(p.idItemPedido),p.idItemPedido)} />
        <Column header="Situação" body={p => <ProducaoStatus status={p.status} />} />
        <Column header="Planejada" body={p => p.quantidadePlanejada ?? '—'} /><Column header="Produzida" body={p => p.quantidadeProduzida ?? '—'} />
        <Column header="Início" body={p => dataCivil(p.dataInicio)} /><Column header="Fim" body={p => dataCivil(p.dataFim)} />
        <Column header="Ações" body={p => <Link className="operacao-detail-link" to={`/producoes/${p.idProducao}`} aria-label={`Consultar produção ${p.idProducao}`}>Consultar</Link>} />
      </DataTable></div>}
    </section>
    {form && <ProducaoFormDialog itens={pedidos.data ?? []} loading={pedidos.loading} itensError={pedidos.error} onReload={pedidos.reload}
      saving={saving} error={error} fieldErrors={fields} onSave={save} onHide={() => { if (!busy.current) setForm(false); }} />}
  </section>;
}
