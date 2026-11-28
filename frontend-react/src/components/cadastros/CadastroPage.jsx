import { createContext, useContext, useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { InputText } from 'primereact/inputtext';
import { Dialog } from 'primereact/dialog';
import PageHeader from '../PageHeader';
import { useAuth } from '../../auth/useAuth';
import * as services from '../../services/cadastros';
import { mensagemAdministrativa } from '../../services/mensagemAdministrativa';
import CadastroFormDialog from './CadastroFormDialog';
import { configs } from './config';
import { digitosTelefone, mascaraTelefone, telefoneValido } from './valores';
import './cadastros.css';

const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const ActionsBusy = createContext(false);

// Context atualiza as ações mesmo quando o DataTable memoiza uma linha inalterada.
function CadastroActions({ item, onConsult, onDelete }) {
  const disabled = useContext(ActionsBusy);
  return <div className="sector-actions">
    <Button icon="pi pi-eye" text aria-label={`Consultar ${item.nome}`} disabled={disabled} onClick={() => onConsult(item)} />
    <Button icon="pi pi-pencil" text aria-label={`Editar ${item.nome}`} disabled={disabled} onClick={() => onConsult(item, true)} />
    <Button icon="pi pi-trash" text severity="danger" aria-label={`Excluir ${item.nome}`} disabled={disabled} onClick={() => onDelete(item)} />
  </div>;
}

export default function CadastroPage({ kind }) {
  const config = configs[kind];
  const service = services[kind];
  const { refreshSession } = useAuth();
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [categoryError, setCategoryError] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const [form, setForm] = useState(null);
  const [detail, setDetail] = useState(null);
  const [confirmation, setConfirmation] = useState(null);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [search, setSearch] = useState('');
  const [first, setFirst] = useState(0);
  const active = useRef(false);
  const pending = useRef(false);
  const listController = useRef(null);
  const detailController = useRef(null);

  const handleSession = useCallback(async error => {
    if (error.response?.status === 401) await refreshSession();
  }, [refreshSession]);
  const reload = useCallback(async () => {
    listController.current?.abort();
    const controller = new AbortController(); listController.current = controller;
    setLoading(true); setNotice(null);
    const options = { signal: controller.signal };
    const results = await Promise.allSettled([service.listar(options), ...(kind === 'produtos' ? [services.categorias.listar(options)] : [])]);
    if (!active.current || controller.signal.aborted) return;
    if (results[0].status === 'fulfilled') { setItems(results[0].value); setFirst(0); }
    else { setNotice({ error: true, text: mensagemAdministrativa(results[0].reason) }); await handleSession(results[0].reason); }
    if (results[1]) {
      setCategoryError(results[1].status === 'rejected');
      setCategories(results[1].status === 'fulfilled' ? results[1].value : []);
      if (results[1].status === 'rejected') {
        setNotice({ error: true, text: 'Falha ao carregar categorias. Recarregue a listagem antes de cadastrar ou editar produtos.' });
        await handleSession(results[1].reason);
      }
    }
    if (active.current && !controller.signal.aborted) setLoading(false);
  }, [kind, service, handleSession]);
  useEffect(() => {
    active.current = true; reload();
    return () => { active.current = false; listController.current?.abort(); detailController.current?.abort(); };
  }, [reload]);

  function openForm(original = null) {
    setForm({ original }); setFormError(''); setFieldErrors({}); setNotice(null);
  }
  async function consult(item, edit = false) {
    if (pending.current) return;
    pending.current = true; setBusy(true); setNotice(null);
    const controller = new AbortController(); detailController.current = controller;
    try {
      const record = await service.buscar(item[config.id], { signal: controller.signal });
      if (active.current && !controller.signal.aborted) { if (edit) openForm(record); else setDetail(record); }
    } catch (error) {
      if (active.current && !controller.signal.aborted) { setNotice({ error: true, text: mensagemAdministrativa(error) }); await handleSession(error); }
    } finally { pending.current = false; if (active.current) setBusy(false); }
  }
  async function mutate(action) {
    if (pending.current) return;
    pending.current = true; setBusy(true); setNotice(null);
    listController.current?.abort(); setLoading(false);
    try { await action(); }
    catch (error) {
      if (active.current) {
        if (form) {
          setFormError(mensagemAdministrativa(error));
          const allowed = ['nome', 'telefone', 'email', 'descricao', 'preco', 'idCategoria'];
          setFieldErrors(Object.fromEntries(Object.entries(error.response?.data?.fieldErrors ?? {}).filter(([key]) => allowed.includes(key))));
        } else setNotice({ error: true, text: mensagemAdministrativa(error) });
        await handleSession(error);
      }
    } finally { pending.current = false; if (active.current) { setBusy(false); setConfirmation(null); } }
  }
  function save(payload) {
    setFormError(''); setFieldErrors({});
    return mutate(async () => {
      const result = form.original ? await service.atualizar(form.original[config.id], payload) : await service.criar(payload);
      if (!active.current) return;
      setItems(current => form.original ? current.map(item => item[config.id] === result[config.id] ? result : item) : [...current, result]);
      setFirst(0); setForm(null); setNotice({ text: 'Cadastro salvo com sucesso.' });
    });
  }
  function remove() {
    return mutate(async () => {
      await service.excluir(confirmation[config.id]);
      if (!active.current) return;
      setItems(current => current.filter(item => item[config.id] !== confirmation[config.id]));
      setFirst(0); setNotice({ text: 'Cadastro excluído com sucesso.' });
    });
  }
  const filtered = useMemo(() => {
    const query = search.trim().toLocaleLowerCase('pt-BR');
    const phoneQuery = /^[0-9() .+\s-]+$/.test(query) ? digitosTelefone(query) : '';
    return items.filter(item => config.columns.map(([key]) => key === 'categoria' ? item.categoria?.nome : item[key]).join(' ').toLocaleLowerCase('pt-BR').includes(query)
      || (kind === 'clientes' && phoneQuery && digitosTelefone(item.telefone).includes(phoneQuery)));
  }, [items, config, search, kind]);
  function display(item, key) {
    if (key === 'categoria') return item.categoria?.nome || '—';
    if (key === 'preco') return item.preco == null ? '—' : currency.format(item.preco);
    if (key === 'telefone' && telefoneValido(item.telefone)) return mascaraTelefone(item.telefone);
    return item[key] || '—';
  }
  return <>
    <PageHeader title={config.title} description={config.description} />
    <div className="sector-toolbar"><Button label={config.create} icon="pi pi-plus" disabled={loading || busy} onClick={() => openForm()} />
      <Button label="Recarregar listagem" icon="pi pi-refresh" outlined disabled={loading || busy} onClick={reload} /></div>
    {notice && <p role={notice.error ? 'alert' : 'status'} className={notice.error ? 'form-error' : 'sector-success'}>{notice.text}</p>}
    <section className="sector-table-card" aria-label={`Listagem de ${kind}`} aria-busy={loading}>
      <div className="sector-filters"><label>{config.search}<InputText value={search} onChange={event => { setSearch(event.target.value); setFirst(0); }} /></label></div>
      {loading && <p role="status">Carregando cadastros…</p>}
      <ActionsBusy.Provider value={loading || busy}><DataTable value={filtered} dataKey={config.id} loading={loading} paginator rows={10} first={first}
        onPage={event => setFirst(event.first)} emptyMessage="Nenhum registro encontrado." tableStyle={{ minWidth: '38rem' }}>
        {config.columns.map(([key, label]) => <Column key={key} field={key === 'categoria' ? 'categoria.nome' : key} header={label} sortable body={item => display(item, key)} />)}
        <Column header="Ações" body={item => <CadastroActions item={item} onConsult={consult} onDelete={setConfirmation} />} />
      </DataTable></ActionsBusy.Provider>
    </section>
    {form && <CadastroFormDialog kind={kind} original={form.original} categories={kind === 'categorias' ? items : categories} categoryError={categoryError}
      saving={busy} error={formError} fieldErrors={fieldErrors} onSave={save} onHide={() => { if (!pending.current) setForm(null); }} />}
    <Dialog header="Confirmar exclusão" visible={!!confirmation} modal onHide={() => { if (!pending.current) setConfirmation(null); }}
      closable={!busy} closeOnEscape={!busy} style={{ width: '480px', maxWidth: '95vw' }}>
      <p>Deseja excluir {confirmation?.nome}? Registros vinculados impedem a exclusão.</p>
      <div className="dialog-actions"><Button label="Cancelar" outlined disabled={busy} onClick={() => setConfirmation(null)} />
        <Button label="Confirmar" severity="danger" loading={busy} disabled={busy} onClick={remove} /></div>
    </Dialog>
    <Dialog header={`Consultar ${config.singular}`} visible={!!detail} modal onHide={() => setDetail(null)} style={{ width: '540px', maxWidth: '95vw' }}>
      {detail && <dl className="cadastro-detail"><dt>ID</dt><dd>{detail[config.id]}</dd>
        {config.columns.map(([key, label]) => <div key={key}><dt>{label}</dt><dd>{display(detail, key)}</dd></div>)}
      </dl>}
      <p className="cadastro-policy">{config.policy}</p>
      <Button label="Fechar" outlined onClick={() => setDetail(null)} />
    </Dialog>
  </>;
}
