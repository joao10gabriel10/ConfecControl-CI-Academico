import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button } from 'primereact/button';
import { Dialog } from 'primereact/dialog';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import PageHeader from '../components/PageHeader';
import EtapaStatus from '../components/operacao/EtapaStatus';
import ProducaoStatus, { dataCivil, pedidoDoItem, origemProducao } from '../components/producao/ProducaoStatus';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/producoes';
import { mensagemAdministrativa } from '../services/mensagemAdministrativa';
import './producao-estoque.css';

export default function ProducaoDetalhe() {
  const { id } = useParams();
  return <Detalhe key={id} id={id} />;
}
function Detalhe({ id }) {
  const valid = /^[1-9]\d*$/.test(id) && Number(id) <= 2147483647;
  const load = useCallback(options => valid ? service.buscarProducao(id, options) : Promise.reject({ response: { status: 404 } }), [id,valid]);
  const loadEtapas = useCallback(options => valid ? service.listarRoteiro(id, options) : Promise.reject({ response: { status: 404 } }), [id,valid]);
  const consulta = useConsultaAdministrativa(load); const roteiro = useConsultaAdministrativa(loadEtapas);
  const pedidos = useConsultaAdministrativa(service.listarItensPedido, consulta.data?.origem === 'PEDIDO' || consulta.data?.idItemPedido != null);
  const { refreshSession } = useAuth();
  const [confirmation, setConfirmation] = useState(false); const [saving, setSaving] = useState(false);
  const [error, setError] = useState(''); const [notice, setNotice] = useState('');
  const pending = useRef(false); const alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  const p = consulta.data; const busy = saving || consulta.loading;
  const item = (pedidos.data ?? []).find(i => i.idItemPedido === p?.idItemPedido);
  const etapas = [...(roteiro.data ?? [])].sort((a,b) => (a.ordemExecucao ?? Infinity) - (b.ordemExecucao ?? Infinity));
  async function iniciar() {
    if (pending.current || p?.status !== 'PLANEJADA') return;
    pending.current = true; setSaving(true); setError(''); setNotice('');
    try {
      const result = await service.iniciarProducao(id);
      if (!alive.current) return;
      consulta.confirm(result); setNotice('Produção iniciada. O consumo e o roteiro foram confirmados pelo servidor.'); setConfirmation(false);
      await roteiro.reload();
    } catch (failure) {
      if (!alive.current) return;
      setError(`O início não foi confirmado. ${mensagemAdministrativa(failure)}`);
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current = false; if (alive.current) { setSaving(false); setConfirmation(false); } }
  }
  return <section className="producao-page operacao-page">
    <PageHeader title={`Produção #${id}`} eyebrow="ACOMPANHAMENTO" description="Consulte o planejamento e as etapas registradas para esta produção." />
    <div className="operacao-toolbar"><Link className="operacao-detail-link" to="/producoes">Voltar às produções</Link>
      <Button label="Atualizar produção e roteiro" outlined icon="pi pi-refresh" disabled={busy || roteiro.loading} onClick={() => { setError(''); setNotice(''); consulta.reload(); roteiro.reload(); pedidos.reload(); }} /></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {(error || consulta.error) && <p role="alert" className="operacao-error">{error || consulta.error}</p>}
    {consulta.loading && <p role="status">Carregando produção…</p>}
    {p && <>
      <section className="operacao-card" aria-label="Dados da produção">
        <div className="operacao-card-heading"><h2>Planejamento e resultado</h2><ProducaoStatus status={p.status} /></div>
        <dl className="operacao-info">
          <div><dt>Produto</dt><dd>{p.produto?.nome ?? 'Não informado'}</dd></div>
          <div><dt>Pedido / item</dt><dd>{p.origem === 'ESTOQUE' ? 'Produção interna, sem pedido vinculado' : pedidoDoItem(item,p.idItemPedido)}</dd></div>
          <div><dt>Cliente</dt><dd>{p.origem === 'ESTOQUE' ? 'Não se aplica' : item?.pedido?.cliente?.nome ?? 'Não informado'}</dd></div>
          <div><dt>Origem</dt><dd>{origemProducao(p.origem)}</dd></div>
          <div><dt>Quantidade planejada</dt><dd>{p.quantidadePlanejada ?? '—'}</dd></div>
          <div><dt>Quantidade produzida</dt><dd>{p.quantidadeProduzida ?? '—'}</dd></div>
          <div><dt>Data de início</dt><dd>{dataCivil(p.dataInicio)}</dd></div>
          <div><dt>Data de fim</dt><dd>{dataCivil(p.dataFim)}</dd></div>
          <div><dt>Ficha técnica utilizada</dt><dd>{p.idFichaTecnicaUtilizada == null ? 'Não informada' : `#${p.idFichaTecnicaUtilizada} · versão ${p.versaoFichaTecnicaUtilizada ?? 'não informada'}`}</dd></div>
        </dl>
        {pedidos.error && <p role="alert" className="operacao-error">Não foi possível consultar o pedido vinculado. {pedidos.error}</p>}
        {p.status === 'PLANEJADA' && <div className="producao-actions producao-space"><Button label="Iniciar produção" icon="pi pi-play" disabled={busy} onClick={() => setConfirmation(true)} /></div>}
        {p.status === 'EM_ANDAMENTO' && p.roteiroCongelado && <p className="operacao-hint">A conclusão da última etapa com quantidade aprovada positiva finaliza a produção automaticamente. Execute as etapas pelo Painel operacional.</p>}
        {p.status === 'FINALIZADA' && <p role="status" className="operacao-success producao-space">Produção finalizada. Quantidade produzida e data de fim confirmadas pelo servidor.</p>}
        {p.status === 'PERDA_TOTAL' && <p className="operacao-hint">Produção encerrada por perda total, sem entrada de produtos acabados.</p>}
        <div className="producao-actions producao-space"><Link className="operacao-detail-link" to={`/operacao?producao=${p.idProducao}`}>Acompanhar no Painel operacional</Link>
          <Link className="operacao-detail-link" to="/estoque-produtos">Consultar estoque de produtos</Link></div>
      </section>
      <section className="operacao-card" aria-label="Roteiro da produção" aria-busy={roteiro.loading}>
        <div className="operacao-card-heading"><h2>{p.roteiroCongelado ? 'Roteiro congelado' : 'Etapas registradas'}</h2>
          {roteiro.data && <span>{etapas.filter(e => e.statusOperacional === 'CONCLUIDA').length} de {etapas.length} etapa(s) concluída(s)</span>}</div>
        <p className="operacao-hint">{p.roteiroCongelado ? 'Esta sequência pertence à produção e preserva os serviços históricos, inclusive Estoque quando registrado.' : 'Não há roteiro congelado. Etapas legadas são exibidas sem conversão para o fluxo operacional.'}</p>
        {roteiro.error && <p role="alert" className="operacao-error">Não foi possível atualizar o roteiro. {roteiro.error}</p>}
        {roteiro.loading && <p role="status">Carregando roteiro…</p>}
        {roteiro.data && <div className="operacao-table"><DataTable value={etapas} dataKey="idProducaoServico" emptyMessage="Nenhuma etapa registrada para esta produção." tableStyle={{ minWidth: '850px' }}>
          <Column field="ordemExecucao" header="Ordem" body={e => e.ordemExecucao ?? '—'} />
          <Column header="Serviço" body={e => p.roteiroCongelado ? e.nomeServicoSnapshot ?? 'Snapshot não informado' : e.servico?.nomeServico ?? 'Não informado'} />
          <Column header="Setor" body={e => p.roteiroCongelado ? e.nomeSetorSnapshot ?? 'Snapshot não informado' : e.setor?.nome ?? 'Não informado'} />
          <Column header="Situação" body={e => e.statusOperacional ? <EtapaStatus status={e.statusOperacional} /> : e.status ?? 'Não informado'} />
          {['Recebida','Processada','Perdida','Aprovada'].map(label => <Column key={label} header={label} body={e => e[`quantidade${label}`] ?? '—'} />)}
          <Column header="Ações" body={e => p.roteiroCongelado && e.statusOperacional ? <Link className="operacao-detail-link" to={`/operacao/etapas/${e.idProducaoServico}`} aria-label={`Consultar etapa ${e.idProducaoServico}`}>Abrir etapa</Link> : 'Etapa legada'} />
        </DataTable></div>}
      </section>
    </>}
    <Dialog header="Iniciar produção" visible={confirmation} modal closable={!saving} closeOnEscape={!saving} onHide={() => { if (!pending.current) setConfirmation(false); }} style={{ width: '500px', maxWidth: '95vw' }}>
      <p>Iniciar a produção #{id}? O servidor validará os serviços ativos, congelará o roteiro e consumirá a matéria-prima necessária.</p>
      <div className="producao-actions"><Button label="Cancelar" outlined disabled={saving} onClick={() => setConfirmation(false)} />
        <Button label="Confirmar início" loading={saving} disabled={saving} onClick={iniciar} /></div>
    </Dialog>
  </section>;
}
