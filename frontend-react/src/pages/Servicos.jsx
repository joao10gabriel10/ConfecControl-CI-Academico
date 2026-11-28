import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';

import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import { Dialog } from 'primereact/dialog';
import PageHeader from '../components/PageHeader';
import ServicoFormDialog from '../components/servicos/ServicoFormDialog';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/servicos';
import { listarSetores } from '../services/setores';
import './servicos.css';

function errorMessage(error) {
  const status = error.response?.status;
  if (status === 400) return error.response.data?.message || 'Confira os campos e as regras do serviço.';
  if (status === 401) return 'Sua sessão precisa ser verificada novamente.';
  if (status === 403) return 'Acesso não permitido ou falha na validação de segurança. A operação não foi repetida.';
  if (status === 404) return 'O serviço ou setor não existe mais. Recarregue os dados e setores.';
  if (status === 409) return error.response.data?.message || 'Existem vínculos ou conflitos que impedem a operação. Recarregue os dados e setores.';
  return 'Serviço indisponível. Tente novamente; a operação não foi confirmada.';
}

export default function Servicos() {
  const { refreshSession } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [changing, setChanging] = useState(false);
  const [situacaoFilter, setSituacaoFilter] = useState(null);
  const [notice, setNotice] = useState(null);
  const [form, setForm] = useState(null);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [confirmation, setConfirmation] = useState(null);
  const [search, setSearch] = useState('');
  const [setorFilter, setSetorFilter] = useState(null);
  const [setores, setSetores] = useState([]);
  const [loadingSetores, setLoadingSetores] = useState(true);
  const [setoresError, setSetoresError] = useState('');
  const setoresController = useRef(null);
  const [first, setFirst] = useState(0);
  const listController = useRef(null);
  const busy = useRef(false);
  const alive = useRef(true);
  const handleError = useCallback(async (error) => {
    if (error.response?.status === 401) await refreshSession();
  }, [refreshSession]);
  const reloadList = useCallback(async () => {
    listController.current?.abort();
    const controller = new AbortController(); listController.current = controller;
    setLoading(true); setNotice(null);
    try {
      const data = await service.listarServicos({ signal: controller.signal });
      if (!controller.signal.aborted) { setItems(data); setFirst(0); }
    } catch (error) {
      if (!controller.signal.aborted) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { if (!controller.signal.aborted) setLoading(false); }
  }, [handleError]);
  const reloadSetores = useCallback(async () => {
    setoresController.current?.abort();
    const controller = new AbortController(); setoresController.current = controller;
    setLoadingSetores(true); setSetoresError('');
    try {
      const data = await listarSetores({ signal: controller.signal });
      if (!controller.signal.aborted) setSetores(data);
    } catch (error) {
      if (!controller.signal.aborted) { setSetoresError(errorMessage(error)); await handleError(error); }
    } finally { if (!controller.signal.aborted) setLoadingSetores(false); }
  }, [handleError]);
  const reload = useCallback(() => Promise.all([reloadList(), reloadSetores()]), [reloadList, reloadSetores]);
  useEffect(() => {
    alive.current = true; reload();
    return () => { alive.current = false; listController.current?.abort(); setoresController.current?.abort(); };
  }, [reload]);
  function openForm(servico = null) {
    setForm({ servico }); setFormError(''); setFieldErrors({}); setNotice(null);
  }
  async function save(payload) {
    if (busy.current) return;
    busy.current = true; setSaving(true); setFormError(''); setFieldErrors({});
    // Uma leitura antiga da lista não pode sobrescrever a mutação confirmada.
    listController.current?.abort(); setLoading(false);
    try {
      const result = form.servico ? await service.atualizarServico(form.servico.idServico, payload) : await service.criarServico(payload);
      if (!alive.current) return;
      setItems((current) => form.servico ? current.map((item) => item.idServico === result.idServico ? result : item) : [...current, result]);
      setFirst(0);
      setForm(null); setNotice({ text: 'Serviço salvo.' });
    } catch (error) {
      if (alive.current) {
        setFormError(errorMessage(error));
        const fields = error.response?.data?.fieldErrors ?? {};
        setFieldErrors(Object.fromEntries(Object.entries(fields).filter(([key]) => ['nomeServico', 'descricao', 'ordem', 'idSetor'].includes(key))));
        await handleError(error);
      }
    } finally { busy.current = false; if (alive.current) { setSaving(false); setConfirmation(null); } }
  }
  async function remove(servico) {
    if (busy.current) return;
    busy.current = true; setDeleting(true); listController.current?.abort(); setLoading(false);
    try {
      await service.excluirServico(servico.idServico);
      if (alive.current) { setItems((current) => current.filter((item) => item.idServico !== servico.idServico)); setFirst(0); setNotice({ text: 'Serviço excluído.' }); }
    } catch (error) {
      if (alive.current) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { busy.current = false; if (alive.current) { setDeleting(false); setConfirmation(null); } }
  }
  async function changeSituation(servico) {
    if (busy.current) return;
    busy.current = true; setChanging(true); listController.current?.abort(); setLoading(false);
    try {
      const result = await service.alterarSituacaoServico(servico.idServico, !servico.ativo);
      if (alive.current) {
        setItems(current => current.map(item => item.idServico === result.idServico ? result : item));
        setFirst(0); setNotice({ text: result.ativo ? 'Serviço ativado.' : 'Serviço inativado. Roteiros congelados foram preservados.' });
      }
    } catch (error) {
      if (alive.current) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { busy.current = false; if (alive.current) { setChanging(false); setConfirmation(null); } }
  }
  const duplicateOrders = useMemo(() => {
    const counts = new Map();
    items.filter(item => item.ativo === true).forEach(item => counts.set(item.ordem, (counts.get(item.ordem) ?? 0) + 1));
    return new Set([...counts].filter(([, count]) => count > 1).map(([ordem]) => ordem));
  }, [items]);
  const filterOptions = useMemo(() => {
    const options = new Map(setores.map(setor => [setor.idSetor, setor.nome]));
    items.forEach(item => { if (item.setor && !options.has(item.setor.idSetor)) options.set(item.setor.idSetor, item.setor.nome); });
    return [{ label: 'Todos', value: null }, { label: 'Sem setor', value: 'sem-setor' }, ...[...options].map(([value, label]) => ({ value, label }))];
  }, [items, setores]);
  const filtered = useMemo(() => items.filter(item => {
    const query = search.trim().toLocaleLowerCase();
    return (setorFilter === null || (setorFilter === 'sem-setor' ? !item.setor : item.setor?.idSetor === setorFilter))
      && (situacaoFilter === null || item.ativo === situacaoFilter)
      && (item.nomeServico + ' ' + (item.descricao ?? '')).toLocaleLowerCase().includes(query);
  }).sort((a, b) => (a.ordem ?? Infinity) - (b.ordem ?? Infinity) || a.idServico - b.idServico), [items, search, setorFilter, situacaoFilter]);
  const mutation = saving || deleting || changing;
  return <>
    <PageHeader title="Serviços" description="Configure os serviços, os setores responsáveis e a ordem global de execução." />
    <div className="sector-toolbar"><Button label="Novo serviço" icon="pi pi-plus" disabled={mutation || loading} onClick={() => openForm()} />
      <Button label="Recarregar dados e setores" icon="pi pi-refresh" outlined disabled={mutation || loading} onClick={reload} /></div>
    {notice && <p role={notice.error ? 'alert' : 'status'} className={notice.error ? 'form-error' : 'sector-success'}>{notice.text}</p>}
    {setoresError && !form && <p role="alert" className="form-error">Falha ao carregar setores: {setoresError}</p>}
    <p>A ordem é global e não precisa ser consecutiva. Alterações configuram os próximos roteiros; roteiros congelados são preservados.</p>
    {duplicateOrders.size > 0 && <p role="status" className="service-warning">Há ordens duplicadas. Isso impede iniciar novas produções. A conferência local é preventiva e pode ficar desatualizada.</p>}
    <section className="sector-table-card" aria-label="Listagem de serviços" aria-busy={loading}>
      <div className="sector-filters"><label>Buscar por nome ou descrição<InputText value={search} onChange={(event) => { setSearch(event.target.value); setFirst(0); }} /></label>
        <label htmlFor="servico-filtro-setor">Setor</label><Dropdown inputId="servico-filtro-setor" optionValue="value" placeholder="Todos" value={setorFilter}
          onChange={event => { setSetorFilter(event.value); setFirst(0); }} options={filterOptions} />
        <label htmlFor="servico-filtro-situacao">Situação</label><Dropdown inputId="servico-filtro-situacao" optionValue="value" value={situacaoFilter}
          onChange={event => { setSituacaoFilter(event.value); setFirst(0); }} options={[{ label: 'Todos', value: null }, { label: 'Ativos', value: true }, { label: 'Inativos', value: false }]} /></div>
      {loading && <p role="status">Carregando serviços…</p>}
      <DataTable value={filtered} dataKey="idServico" loading={loading} paginator rows={10} first={first} onPage={(event) => setFirst(event.first)}
        emptyMessage={loading ? 'Carregando…' : items.length ? 'Nenhum serviço corresponde aos filtros.' : 'Nenhum serviço cadastrado.'}
        tableStyle={{ minWidth: '650px' }}>
        <Column header="Ordem" body={item => <>{item.ordem ?? '—'}{item.ativo === true && duplicateOrders.has(item.ordem) && <span className="service-warning"> Ordem duplicada</span>}</>} />
        <Column header="Situação" body={item => item.ativo ? 'Ativo' : 'Inativo'} />
        <Column field="nomeServico" header="Nome" /><Column field="descricao" header="Descrição" body={item => item.descricao || '—'} />
        <Column header="Setor" body={item => item.setor ? item.setor.nome + (item.setor.ativo ? '' : ' (inativo)') : 'Sem setor — regularize o cadastro'} />
        <Column header="Ações" body={item => <div className="sector-actions">
          <Button icon="pi pi-pencil" text aria-label={`Editar ${item.nomeServico}`} disabled={mutation} onClick={() => openForm(item)} />
          <Button label={item.ativo ? 'Inativar' : 'Ativar'} text disabled={mutation} aria-label={`${item.ativo ? 'Inativar' : 'Ativar'} ${item.nomeServico}`}
            onClick={() => { setNotice(null); if (item.ativo) setConfirmation({ servico: item, situacao: true }); else changeSituation(item); }} />
          <Button icon="pi pi-trash" text severity="danger" aria-label={`Excluir ${item.nomeServico}`} disabled={mutation} onClick={() => { setNotice(null); setConfirmation({ servico: item }); }} />
        </div>} />
      </DataTable>
    </section>
    {form && <ServicoFormDialog key={form.servico?.idServico ?? 'new'} servico={form.servico} setores={setores} loadingSetores={loadingSetores} setoresError={setoresError} items={items} saving={saving} error={formError} fieldErrors={fieldErrors} onSave={save} onReload={reload} onHide={() => { if (!busy.current) setForm(null); }} />}
    <Dialog header={confirmation?.situacao ? 'Inativar serviço' : 'Excluir serviço'} visible={!!confirmation} modal style={{ width: '460px', maxWidth: '95vw' }}
      closable={!mutation} closeOnEscape={!mutation} onHide={() => { if (!busy.current) setConfirmation(null); }}>
      {confirmation?.situacao ? <p>Inativar {confirmation.servico.nomeServico}? O serviço deixará de participar dos novos roteiros. Os roteiros já congelados serão preservados.</p>
        : <p>Excluir {confirmation?.servico.nomeServico}? A exclusão poderá ser recusada se houver registros vinculados.</p>}
      <div className="dialog-actions"><Button label="Cancelar" outlined disabled={mutation} onClick={() => setConfirmation(null)} />
        <Button label="Confirmar" loading={mutation} disabled={mutation} onClick={() => confirmation.situacao ? changeSituation(confirmation.servico) : remove(confirmation.servico)} /></div>
    </Dialog>
  </>;
}
