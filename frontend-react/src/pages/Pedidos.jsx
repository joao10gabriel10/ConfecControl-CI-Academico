import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { InputText } from 'primereact/inputtext';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { dataCivil } from '../components/producao/ProducaoStatus';
import PedidoFormDialog from '../components/pedidos/PedidoFormDialog';
import { decimalCentavos, moeda, totalItens } from '../components/pedidos/regras';
import { precoDecimal } from '../components/cadastros/valores';
import { clientes, produtos } from '../services/cadastros';
import * as service from '../services/pedidos';
import { mensagemAdministrativa } from '../services/mensagemAdministrativa';
import { useAuth } from '../auth/useAuth';
import '../components/cadastros/cadastros.css';
import './pedidos.css';

async function carregarCadastros(options) {
  const results = await Promise.allSettled([clientes.listar(options), produtos.listar(options)]);
  for (const result of results) if (result.status === 'rejected') throw result.reason;
  return { clientes: results[0].value, produtos: results[1].value };
}
const recusaConfirmada = failure => [400, 401, 403, 404, 409, 422].includes(failure.response?.status);

export default function Pedidos() {
  const { refreshSession, user } = useAuth();
  const storageKey = 'confeccontrol:pedido-criacao:' + (user?.idUsuario ?? 'sessao');
  function stored() { try { return JSON.parse(sessionStorage.getItem(storageKey)) ?? null; } catch { return null; } }
  const [recovery, setRecovery] = useState(stored);
  const consulta = useConsultaAdministrativa(service.listarPedidos);
  const [form, setForm] = useState(false);
  const cadastros = useConsultaAdministrativa(carregarCadastros, form);
  const [search, setSearch] = useState(''), [status, setStatus] = useState('');
  const [inicio, setInicio] = useState(''), [fim, setFim] = useState(''), [first, setFirst] = useState(0);
  const [saving, setSaving] = useState(false), [error, setError] = useState(''), [fields, setFields] = useState({});
  const [notice, setNotice] = useState(''), [progress, setProgress] = useState(null);
  const pending = useRef(false), alive = useRef(true), journal = useRef(recovery);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  useEffect(() => {
    if (!saving && !progress) return;
    const warn = e => { e.preventDefault(); e.returnValue = ''; };
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [saving, progress]);

  function remember(value) {
    journal.current = value; setRecovery(value);
    try { if (value) sessionStorage.setItem(storageKey, JSON.stringify(value)); else sessionStorage.removeItem(storageKey); } catch { /* A trava em memória continua ativa se o armazenamento da aba estiver indisponível. */ }
  }
  async function save({ values, itens }) {
    if (pending.current) return;
    const recovering = !!journal.current;
    pending.current = true; setSaving(true); setError(''); setFields({});
    try {
      if (!journal.current) remember({ chave: crypto.randomUUID(), payload: {
        idCliente: Number(values.idCliente), dataPedido: values.dataPedido, status: 'ABERTO', formaPagamento: values.formaPagamento.trim(),
        parcelas: Number(values.parcelas), condicaoPagamento: values.condicaoPagamento, vencimentoAcordado: values.vencimentoAcordado, valorTotal: Number(decimalCentavos(totalItens(itens))),
        itens: itens.map(i => ({ idProduto: Number(i.idProduto), quantidade: Number(i.quantidade), precoUnitario: precoDecimal(i.precoUnitario) })),
      } });
      const result = await service.criarPedido(journal.current.payload, journal.current.chave);
      if (!Number.isInteger(result?.idPedido) || result.idPedido <= 0) throw new Error('Resposta sem identificador do pedido.');
      // Limpa a intenção mesmo se a navegação desmontou o formulário enquanto aguardava a resposta.
      try { sessionStorage.removeItem(storageKey); } catch { /* sem armazenamento */ }
      if (!alive.current) return;
      remember(null); setForm(false); setProgress(null);
      setNotice(`Pedido #${result.idPedido} e todos os itens cadastrados com sucesso.`);
      await consulta.reload();
    } catch (failure) {
      if (!alive.current) return;
      if (!recovering && recusaConfirmada(failure) && failure.response?.status !== 409) { remember(null); setProgress(null); }
      else setProgress({ recoverable: true });
      const mapped = Object.fromEntries(Object.entries(failure.response?.data?.fieldErrors ?? {}).map(([key, message]) => {
        const match = key.match(/^itens\[(\d+)\]\.(idProduto|quantidade|precoUnitario)$/);
        return [match ? ({ idProduto: 'produto', quantidade: 'quantidade', precoUnitario: 'preco' })[match[2]] + '-' + match[1] : key, message];
      }));
      setFields(mapped); setError(mensagemAdministrativa(failure));
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current = false; if (alive.current) setSaving(false); }
  }
  function close() {
    if (pending.current) return;
    if (journal.current) setNotice('Existe um cadastro aguardando confirmação. Use Recuperar envio pendente para conferir com a mesma chave.');
    setForm(false); setProgress(null); consulta.reload();
  }
  const statuses = [...new Set((consulta.data ?? []).map(p => p.status).filter(Boolean))].sort();
  const filtered = (consulta.data ?? []).filter(p => `${p.idPedido} ${p.cliente?.nome ?? ''}`.toLocaleLowerCase('pt-BR').includes(search.trim().toLocaleLowerCase('pt-BR'))
    && (!status || p.status === status) && (!inicio || p.dataPedido >= inicio) && (!fim || p.dataPedido <= fim)).sort((a,b) => b.idPedido - a.idPedido);
  return <section className="pedidos-page">
    <PageHeader title="Pedidos" description="Cadastre pedidos, consulte os itens e acompanhe a produção vinculada." />
    <div className="sector-toolbar"><Button label="Novo pedido" icon="pi pi-plus" disabled={saving || consulta.loading || form || !!recovery} onClick={() => { setForm(true); setError(''); setFields({}); setNotice(''); }} />
      <Button label="Atualizar pedidos" outlined icon="pi pi-refresh" disabled={saving || consulta.loading} onClick={consulta.reload} /></div>
    {recovery && !form && <div className="pedido-warning" role="status">Há um envio pendente nesta aba. Recupere-o antes de iniciar outro pedido.
      <Button label="Recuperar envio pendente" disabled={saving} onClick={() => { setForm(true); setProgress({ recoverable: true }); setError(''); }} /></div>}
    {notice && <p role="status" className="sector-success">{notice}</p>}
    {consulta.error && <p role="alert" className="form-error">{consulta.error}</p>}
    <section className="sector-table-card" aria-label="Listagem de pedidos" aria-busy={consulta.loading}>
      <div className="pedido-filters">
        <label>Buscar pedido ou cliente<InputText value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></label>
        <label>Situação<select className="p-inputtext" value={status} onChange={e => { setStatus(e.target.value); setFirst(0); }}><option value="">Todas</option>
          {statuses.map(s => <option key={s}>{s}</option>)}</select></label>
        <label>Data inicial<InputText type="date" value={inicio} onChange={e => { setInicio(e.target.value); setFirst(0); }} /></label>
        <label>Data final<InputText type="date" value={fim} onChange={e => { setFim(e.target.value); setFirst(0); }} /></label>
      </div>
      {inicio && fim && inicio > fim && <p role="alert" className="field-error">A data final deve ser igual ou posterior à inicial.</p>}
      {consulta.loading && <p role="status">Carregando pedidos…</p>}
      <div className="pedido-table"><DataTable value={filtered} dataKey="idPedido" paginator rows={10} first={first} onPage={e => setFirst(e.first)}
        emptyMessage="Nenhum pedido encontrado." tableStyle={{ minWidth: '48rem' }}>
        <Column field="idPedido" header="Pedido" sortable body={p => `#${p.idPedido}`} />
        <Column header="Cliente" body={p => p.cliente?.nome ?? 'Não informado'} />
        <Column field="dataPedido" header="Data" sortable body={p => dataCivil(p.dataPedido)} />
        <Column field="status" header="Situação" body={p => p.status ?? 'Não informada'} />
        <Column field="valorTotal" header="Valor registrado" body={p => moeda(p.valorTotal)} />
        <Column header="Ações" body={p => <Link className="operacao-detail-link" to={`/pedidos/${p.idPedido}`} aria-label={`Consultar pedido ${p.idPedido}`}>Consultar</Link>} />
      </DataTable></div>
    </section>
    {form && (cadastros.loading || cadastros.error ? <div className="pedido-warning" role={cadastros.error ? 'alert' : 'status'}>
      {cadastros.loading ? 'Carregando clientes e produtos…' : cadastros.error}
      <Button label="Recarregar cadastros" outlined disabled={cadastros.loading} onClick={cadastros.reload} /><Button label="Fechar cadastro" text onClick={close} />
    </div> : <PedidoFormDialog draft={recovery?.payload} clientes={cadastros.data?.clientes ?? []} produtos={cadastros.data?.produtos ?? []}
      saving={saving} error={error} fieldErrors={fields} progress={progress} onSave={save} onHide={close} />)}
  </section>;
}
