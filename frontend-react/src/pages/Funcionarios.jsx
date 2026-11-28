import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { Tag } from 'primereact/tag';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import { Dialog } from 'primereact/dialog';
import PageHeader from '../components/PageHeader';
import FuncionarioFormDialog, { tiposFuncionario } from '../components/funcionarios/FuncionarioFormDialog';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/funcionarios';
import { listarSetores } from '../services/setores';

function errorMessage(error) {
  const status = error.response?.status;
  if (status === 400) return error.response.data?.message || 'Confira os campos e as regras do funcionário e do setor.';
  if (status === 401) return 'Sua sessão precisa ser verificada novamente.';
  if (status === 403) return 'Acesso não permitido ou falha na validação de segurança. A operação não foi repetida.';
  if (status === 404) return 'O funcionário ou o setor não existe mais. Recarregue os dados e setores.';
  if (status === 409) return error.response.data?.message || 'Conflito de concorrência ou integridade. Recarregue os dados e setores.';
  return 'Serviço indisponível. Tente novamente; a operação não foi confirmada.';
}

export default function Funcionarios() {
  const { refreshSession } = useAuth();
  const [items, setItems] = useState([]);
  const [setores, setSetores] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadingSetores, setLoadingSetores] = useState(true);
  const [setoresError, setSetoresError] = useState('');
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState(null);
  const [form, setForm] = useState(null);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [confirmation, setConfirmation] = useState(null);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState(null);
  const [tipo, setTipo] = useState(null);
  const [setorFilter, setSetorFilter] = useState(null);
  const [first, setFirst] = useState(0);
  const listController = useRef(null);
  const setoresController = useRef(null);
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
      const data = await service.listarFuncionarios({ signal: controller.signal });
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
  function openForm(funcionario = null) {
    setForm({ funcionario }); setFormError(''); setFieldErrors({}); setNotice(null);
  }
  async function save(payload) {
    if (busy.current) return;
    busy.current = true; setSaving(true); setFormError(''); setFieldErrors({});
    // Evita que uma leitura anterior sobrescreva o resultado da mutação.
    listController.current?.abort(); setLoading(false);
    try {
      const result = form.funcionario
        ? await service.atualizarFuncionario(form.funcionario.idFuncionario, payload)
        : await service.criarFuncionario(payload);
      if (!alive.current) return;
      setItems((current) => form.funcionario
        ? current.map((item) => item.idFuncionario === result.idFuncionario ? result : item) : [...current, result]);
      setFirst(0); setForm(null); setNotice({ text: 'Funcionário salvo.' });
    } catch (error) {
      if (alive.current) {
        setFormError(errorMessage(error));
        const fields = error.response?.data?.fieldErrors ?? {};
        setFieldErrors(Object.fromEntries(Object.entries(fields).filter(([key]) => ['nome', 'telefone', 'email', 'tipo', 'ativo', 'idSetor'].includes(key))));
        await handleError(error);
      }
    } finally { busy.current = false; if (alive.current) { setSaving(false); setConfirmation(null); } }
  }
  function requestSave(payload) {
    const original = form.funcionario;
    if (original && ((original.ativo === true && payload.ativo === false)
      || (original.tipo === 'ENCARREGADO' && payload.tipo === 'FUNCIONARIO')
      || original.setor.idSetor !== payload.idSetor)) setConfirmation(payload);
    else save(payload);
  }
  const filtered = useMemo(() => items.filter((item) => {
    const query = search.trim().toLocaleLowerCase();
    return (status === null || item.ativo === status) && (tipo === null || item.tipo === tipo)
      && (setorFilter === null || item.setor.idSetor === setorFilter)
      && `${item.nome} ${item.email ?? ''} ${item.telefone ?? ''} ${item.setor.nome}`.toLocaleLowerCase().includes(query);
  }), [items, search, status, tipo, setorFilter]);
  const filterSetores = useMemo(() => {
    const map = new Map(setores.map((setor) => [setor.idSetor, setor]));
    items.forEach((item) => { if (!map.has(item.setor.idSetor)) map.set(item.setor.idSetor, item.setor); });
    return [{ label: 'Todos', value: null }, ...Array.from(map.values(), (setor) => ({ label: setor.nome, value: setor.idSetor }))];
  }, [items, setores]);
  return <>
    <PageHeader title="Funcionários" description="Gerencie os colaboradores e responsáveis pelos setores da confecção." />
    <div className="employee-toolbar"><Button label="Novo funcionário" icon="pi pi-plus" disabled={saving || loading} onClick={() => openForm()} />
      <Button label="Recarregar dados e setores" icon="pi pi-refresh" outlined disabled={saving || loading || loadingSetores} onClick={reload} /></div>
    {notice && <p role={notice.error ? 'alert' : 'status'} className={notice.error ? 'form-error' : 'employee-success'}>{notice.text}</p>}
    {!form && setoresError && <p role="alert" className="form-error">Não foi possível carregar as opções de setores. {setoresError}</p>}
    <section className="employee-table-card" aria-label="Listagem de funcionários" aria-busy={loading}>
      <div className="employee-filters">
        <label>Buscar por nome, contato ou setor<InputText value={search} onChange={(event) => { setSearch(event.target.value); setFirst(0); }} /></label>
        <div><label htmlFor="funcionarios-status">Status</label><Dropdown inputId="funcionarios-status" placeholder="Todos" value={status}
          options={[{ label: 'Todos', value: null }, { label: 'Ativo', value: true }, { label: 'Inativo', value: false }]}
          onChange={(event) => { setStatus(event.value); setFirst(0); }} /></div>
        <div><label htmlFor="funcionarios-tipo">Tipo</label><Dropdown inputId="funcionarios-tipo" placeholder="Todos" value={tipo}
          options={[{ label: 'Todos', value: null }, ...tiposFuncionario]} onChange={(event) => { setTipo(event.value); setFirst(0); }} /></div>
        <div><label htmlFor="funcionarios-setor">Setor</label><Dropdown inputId="funcionarios-setor" placeholder="Todos" value={setorFilter}
          options={filterSetores} onChange={(event) => { setSetorFilter(event.value); setFirst(0); }} /></div>
      </div>
      {loading && <p role="status">Carregando funcionários…</p>}
      <DataTable value={filtered} dataKey="idFuncionario" loading={loading} paginator rows={10} first={first} onPage={(event) => setFirst(event.first)}
        emptyMessage={loading ? 'Carregando…' : items.length ? 'Nenhum funcionário corresponde aos filtros.' : 'Nenhum funcionário cadastrado.'}
        tableStyle={{ minWidth: '800px' }}>
        <Column field="nome" header="Nome" />
        <Column header="Contato" body={(item) => <div className="employee-contact">{item.telefone && <span>{item.telefone}</span>}{item.email && <span>{item.email}</span>}{!item.telefone && !item.email && <span>—</span>}</div>} />
        <Column header="Tipo" body={(item) => tiposFuncionario.find((option) => option.value === item.tipo)?.label ?? item.tipo} />
        <Column field="setor.nome" header="Setor" />
        <Column header="Status" body={(item) => <Tag value={item.ativo ? 'Ativo' : 'Inativo'} severity={item.ativo ? 'success' : 'secondary'} />} />
        <Column header="Ações" body={(item) => <Button icon="pi pi-pencil" text aria-label={`Editar ${item.nome}`} disabled={saving} onClick={() => openForm(item)} />} />
      </DataTable>
    </section>
    {form && <FuncionarioFormDialog key={form.funcionario?.idFuncionario ?? 'new'} funcionario={form.funcionario} setores={setores}
      loadingSetores={loadingSetores} setoresError={setoresError} saving={saving} error={formError} fieldErrors={fieldErrors}
      onSave={requestSave} onReload={reload} onHide={() => { if (!busy.current) setForm(null); }} />}
    <Dialog header="Confirmar alteração" visible={!!confirmation} modal style={{ width: '480px', maxWidth: '95vw' }}
      closable={!saving} closeOnEscape={!saving} onHide={() => { if (!busy.current) setConfirmation(null); }}>
      <p>Esta alteração poderá afetar o acesso de um usuário vinculado a este funcionário, inclusive inativar o acesso ou revogar sua sessão. Deseja continuar?</p>
      <div className="dialog-actions"><Button label="Cancelar" outlined disabled={saving} onClick={() => setConfirmation(null)} />
        <Button label="Confirmar" loading={saving} disabled={saving} onClick={() => save(confirmation)} /></div>
    </Dialog>
  </>;
}
