import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { Tag } from 'primereact/tag';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import { Dialog } from 'primereact/dialog';
import PageHeader from '../components/PageHeader';
import SetorFormDialog from '../components/setores/SetorFormDialog';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/setores';

function errorMessage(error) {
  const status = error.response?.status;
  if (status === 400) return error.response.data?.message || 'Confira os campos e as regras do setor.';
  if (status === 401) return 'Sua sessão precisa ser verificada novamente.';
  if (status === 403) return 'Acesso não permitido ou falha na validação de segurança. A operação não foi repetida.';
  if (status === 404) return 'O setor não existe mais. Recarregue a listagem.';
  if (status === 409) return error.response.data?.message || 'Conflito de nome ou vínculos que impedem a operação. Recarregue a listagem.';
  return 'Serviço indisponível. Tente novamente; a operação não foi confirmada.';
}

export default function Setores() {
  const { refreshSession } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [notice, setNotice] = useState(null);
  const [form, setForm] = useState(null);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [confirmation, setConfirmation] = useState(null);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState(null);
  const [first, setFirst] = useState(0);
  const listController = useRef(null);
  const busy = useRef(false);
  const alive = useRef(true);
  const handleError = useCallback(async (error) => {
    if (error.response?.status === 401) await refreshSession();
  }, [refreshSession]);
  const reload = useCallback(async () => {
    listController.current?.abort();
    const controller = new AbortController(); listController.current = controller;
    setLoading(true); setNotice(null);
    try {
      const data = await service.listarSetores({ signal: controller.signal });
      if (!controller.signal.aborted) { setItems(data); setFirst(0); }
    } catch (error) {
      if (!controller.signal.aborted) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { if (!controller.signal.aborted) setLoading(false); }
  }, [handleError]);
  useEffect(() => {
    alive.current = true; reload();
    return () => { alive.current = false; listController.current?.abort(); };
  }, [reload]);
  function openForm(setor = null) {
    setForm({ setor }); setFormError(''); setFieldErrors({}); setNotice(null);
  }
  async function save(payload) {
    if (busy.current) return;
    busy.current = true; setSaving(true); setFormError(''); setFieldErrors({});
    // Uma leitura antiga da lista não pode sobrescrever a mutação confirmada.
    listController.current?.abort(); setLoading(false);
    try {
      const result = form.setor ? await service.atualizarSetor(form.setor.idSetor, payload) : await service.criarSetor(payload);
      if (!alive.current) return;
      setItems((current) => form.setor ? current.map((item) => item.idSetor === result.idSetor ? result : item) : [...current, result]);
      setFirst(0);
      setForm(null); setNotice({ text: 'Setor salvo.' });
    } catch (error) {
      if (alive.current) {
        setFormError(errorMessage(error));
        const fields = error.response?.data?.fieldErrors ?? {};
        setFieldErrors(Object.fromEntries(Object.entries(fields).filter(([key]) => ['nome', 'descricao', 'ativo'].includes(key))));
        await handleError(error);
      }
    } finally { busy.current = false; if (alive.current) { setSaving(false); setConfirmation(null); } }
  }
  function requestSave(payload) {
    if (form.setor?.ativo === true && payload.ativo === false) setConfirmation({ type: 'inactive', payload });
    else save(payload);
  }
  async function remove(setor) {
    if (busy.current) return;
    busy.current = true; setDeleting(true); listController.current?.abort(); setLoading(false);
    try {
      await service.excluirSetor(setor.idSetor);
      if (alive.current) { setItems((current) => current.filter((item) => item.idSetor !== setor.idSetor)); setFirst(0); setNotice({ text: 'Setor excluído.' }); }
    } catch (error) {
      if (alive.current) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { busy.current = false; if (alive.current) { setDeleting(false); setConfirmation(null); } }
  }
  const filtered = useMemo(() => items.filter((item) => {
    const query = search.trim().toLocaleLowerCase();
    return (status === null || item.ativo === status) && `${item.nome} ${item.descricao ?? ''}`.toLocaleLowerCase().includes(query);
  }), [items, search, status]);
  const mutation = saving || deleting;
  return <>
    <PageHeader title="Setores" description="Organize os setores que compõem a operação da confecção." />
    <div className="sector-toolbar"><Button label="Novo setor" icon="pi pi-plus" disabled={mutation || loading} onClick={() => openForm()} />
      <Button label="Recarregar listagem" icon="pi pi-refresh" outlined disabled={mutation || loading} onClick={reload} /></div>
    {notice && <p role={notice.error ? 'alert' : 'status'} className={notice.error ? 'form-error' : 'sector-success'}>{notice.text}</p>}
    <section className="sector-table-card" aria-label="Listagem de setores" aria-busy={loading}>
      <div className="sector-filters"><label>Buscar por nome ou descrição<InputText value={search} onChange={(event) => { setSearch(event.target.value); setFirst(0); }} /></label>
        <label htmlFor="setor-status">Status</label><Dropdown inputId="setor-status" placeholder="Todos" value={status} onChange={(event) => { setStatus(event.value); setFirst(0); }}
          options={[{ label: 'Todos', value: null }, { label: 'Ativo', value: true }, { label: 'Inativo', value: false }]} /></div>
      {loading && <p role="status">Carregando setores…</p>}
      <DataTable value={filtered} dataKey="idSetor" loading={loading} paginator rows={10} first={first} onPage={(event) => setFirst(event.first)}
        emptyMessage={loading ? 'Carregando…' : items.length ? 'Nenhum setor corresponde aos filtros.' : 'Nenhum setor cadastrado.'}
        tableStyle={{ minWidth: '650px' }}>
        <Column field="nome" header="Nome" /><Column field="descricao" header="Descrição" body={(item) => item.descricao || '—'} />
        <Column header="Status" body={(item) => <Tag value={item.ativo ? 'Ativo' : 'Inativo'} severity={item.ativo ? 'success' : 'secondary'} />} />
        <Column header="Ações" body={(item) => <div className="sector-actions">
          <Button icon="pi pi-pencil" text aria-label={`Editar ${item.nome}`} disabled={mutation} onClick={() => openForm(item)} />
          <Button icon="pi pi-trash" text severity="danger" aria-label={`Excluir ${item.nome}`} disabled={mutation}
            onClick={() => { setNotice(null); setConfirmation({ type: 'delete', setor: item }); }} /></div>} />
      </DataTable>
    </section>
    {form && <SetorFormDialog key={form.setor?.idSetor ?? 'new'} setor={form.setor} saving={saving} error={formError} fieldErrors={fieldErrors}
      onSave={requestSave} onReload={reload} onHide={() => { if (!busy.current) setForm(null); }} />}
    <Dialog header={confirmation?.type === 'delete' ? 'Excluir setor' : 'Inativar setor'} visible={!!confirmation} modal
      style={{ width: '460px', maxWidth: '95vw' }} closable={!mutation} closeOnEscape={!mutation} onHide={() => { if (!busy.current) setConfirmation(null); }}>
      <p>{confirmation?.type === 'delete'
        ? `Excluir ${confirmation.setor.nome}? A exclusão poderá ser recusada se o setor possuir vínculos com serviços ou funcionários.`
        : 'A inativação poderá ser recusada caso exista um encarregado ativo. Deseja continuar?'}</p>
      <div className="dialog-actions"><Button label="Cancelar" outlined disabled={mutation} onClick={() => setConfirmation(null)} />
        <Button label="Confirmar" loading={mutation} disabled={mutation} onClick={() => confirmation.type === 'delete' ? remove(confirmation.setor) : save(confirmation.payload)} /></div>
    </Dialog>
  </>;
}
