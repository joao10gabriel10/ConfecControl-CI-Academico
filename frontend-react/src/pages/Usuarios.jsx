import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { Tag } from 'primereact/tag';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import { Dialog } from 'primereact/dialog';
import PageHeader from '../components/PageHeader';
import UsuarioFormDialog, { perfisUsuario } from '../components/usuarios/UsuarioFormDialog';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/usuarios';
import { listarFuncionarios } from '../services/funcionarios';

function errorMessage(error) {
  const status = error.response?.status;
  if (status === 400) return error.response.data?.message || 'Confira os campos, a senha e as regras do perfil e vínculo.';
  if (status === 401) return 'Sua sessão precisa ser verificada novamente.';
  if (status === 403) return 'Acesso não permitido ou falha na validação de segurança. A operação não foi repetida.';
  if (status === 404) return 'O usuário ou o funcionário não existe mais. Recarregue os dados e funcionários.';
  if (status === 409) return error.response.data?.message || 'Conflito de login, vínculo, concorrência ou integridade. Recarregue os dados e funcionários.';
  return 'Serviço indisponível. Tente novamente; a operação não foi confirmada.';
}

export default function Usuarios() {
  const { user, refreshSession } = useAuth();
  const [items, setItems] = useState([]);
  const [funcionarios, setFuncionarios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadingFuncionarios, setLoadingFuncionarios] = useState(true);
  const [funcionariosError, setFuncionariosError] = useState('');
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState(null);
  const [form, setForm] = useState(null);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [confirmation, setConfirmation] = useState(null);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState(null);
  const [tipo, setTipo] = useState(null);
  const [first, setFirst] = useState(0);
  const listController = useRef(null);
  const optionsController = useRef(null);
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
      const data = await service.listarUsuarios({ signal: controller.signal });
      if (!controller.signal.aborted) { setItems(data); setFirst(0); }
    } catch (error) {
      if (!controller.signal.aborted) { setNotice({ error: true, text: errorMessage(error) }); await handleError(error); }
    } finally { if (!controller.signal.aborted) setLoading(false); }
  }, [handleError]);
  const reloadFuncionarios = useCallback(async () => {
    optionsController.current?.abort();
    const controller = new AbortController(); optionsController.current = controller;
    setLoadingFuncionarios(true); setFuncionariosError('');
    try {
      const data = await listarFuncionarios({ signal: controller.signal });
      if (!controller.signal.aborted) setFuncionarios(data);
    } catch (error) {
      if (!controller.signal.aborted) { setFuncionariosError(errorMessage(error)); await handleError(error); }
    } finally { if (!controller.signal.aborted) setLoadingFuncionarios(false); }
  }, [handleError]);
  const reload = useCallback(() => Promise.all([reloadList(), reloadFuncionarios()]), [reloadList, reloadFuncionarios]);
  useEffect(() => {
    alive.current = true; reload();
    return () => { alive.current = false; listController.current?.abort(); optionsController.current?.abort(); };
  }, [reload]);
  function openForm(usuario = null) {
    setForm({ usuario }); setFormError(''); setFieldErrors({}); setNotice(null);
  }
  function changesSecurity(payload) {
    const original = form.usuario;
    return original && (original.login !== payload.login || payload.senha !== null || original.tipo !== payload.tipo
      || original.ativo !== payload.ativo || (original.funcionario?.idFuncionario ?? null) !== payload.idFuncionario);
  }
  async function save(payload) {
    if (busy.current) return;
    busy.current = true; setSaving(true); setFormError(''); setFieldErrors({});
    listController.current?.abort(); setLoading(false);
    try {
      const result = form.usuario ? await service.atualizarUsuario(form.usuario.idUsuario, payload) : await service.criarUsuario(payload);
      if (!alive.current) return;
      setItems((current) => form.usuario
        ? current.map((item) => item.idUsuario === result.idUsuario ? result : item) : [...current, result]);
      setFirst(0); setForm(null); setNotice({ text: 'Usuário salvo.' });
      // Reconciliar a própria conta também atualiza a identidade e detecta revogação.
      if (form.usuario && form.usuario.idUsuario === user?.idUsuario) await refreshSession();
    } catch (error) {
      if (alive.current) {
        setFormError(errorMessage(error));
        const fields = error.response?.data?.fieldErrors ?? {};
        setFieldErrors(Object.fromEntries(Object.entries(fields).filter(([key]) => ['nome', 'login', 'senha', 'tipo', 'ativo', 'idFuncionario'].includes(key))));
        await handleError(error);
      }
    } finally { busy.current = false; if (alive.current) { setSaving(false); setConfirmation(null); } }
  }
  function requestSave(payload) {
    if (changesSecurity(payload)) setConfirmation(payload);
    else save(payload);
  }
  const filtered = useMemo(() => items.filter((item) => {
    const query = search.trim().toLocaleLowerCase();
    return (status === null || item.ativo === status) && (tipo === null || item.tipo === tipo)
      && `${item.nome} ${item.login} ${item.funcionario?.nome ?? ''}`.toLocaleLowerCase().includes(query);
  }), [items, search, status, tipo]);
  return <>
    <PageHeader title="Usuários" description="Gerencie as contas de acesso e os perfis do sistema." />
    <div className="user-toolbar"><Button label="Novo usuário" icon="pi pi-plus" disabled={saving || loading} onClick={() => openForm()} />
      <Button label="Recarregar dados e funcionários" icon="pi pi-refresh" outlined disabled={saving || loading || loadingFuncionarios} onClick={reload} /></div>
    {notice && <p role={notice.error ? 'alert' : 'status'} className={notice.error ? 'form-error' : 'user-success'}>{notice.text}</p>}
    {!form && funcionariosError && <p role="alert" className="form-error">Não foi possível carregar as opções de funcionários. {funcionariosError}</p>}
    <section className="user-table-card" aria-label="Listagem de usuários" aria-busy={loading}>
      <div className="user-filters"><label>Buscar por nome, login ou funcionário<InputText value={search} onChange={(event) => { setSearch(event.target.value); setFirst(0); }} /></label>
        <div><label htmlFor="usuarios-perfil">Perfil</label><Dropdown inputId="usuarios-perfil" placeholder="Todos" value={tipo}
          options={[{ label: 'Todos', value: null }, ...perfisUsuario]} onChange={(event) => { setTipo(event.value); setFirst(0); }} /></div>
        <div><label htmlFor="usuarios-status">Status</label><Dropdown inputId="usuarios-status" placeholder="Todos" value={status}
          options={[{ label: 'Todos', value: null }, { label: 'Ativo', value: true }, { label: 'Inativo', value: false }]}
          onChange={(event) => { setStatus(event.value); setFirst(0); }} /></div>
      </div>
      {loading && <p role="status">Carregando usuários…</p>}
      <DataTable value={filtered} dataKey="idUsuario" loading={loading} paginator rows={10} first={first} onPage={(event) => setFirst(event.first)}
        emptyMessage={loading ? 'Carregando…' : items.length ? 'Nenhum usuário corresponde aos filtros.' : 'Nenhum usuário cadastrado.'}
        tableStyle={{ minWidth: '750px' }}>
        <Column field="nome" header="Nome" /><Column field="login" header="Login" />
        <Column header="Perfil" body={(item) => perfisUsuario.find((option) => option.value === item.tipo)?.label ?? item.tipo} />
        <Column header="Funcionário" body={(item) => item.funcionario?.nome ?? 'Não vinculado'} />
        <Column header="Status" body={(item) => <Tag value={item.ativo ? 'Ativo' : 'Inativo'} severity={item.ativo ? 'success' : 'secondary'} />} />
        <Column header="Ações" body={(item) => <Button icon="pi pi-pencil" text aria-label={`Editar ${item.nome}`} disabled={saving} onClick={() => openForm(item)} />} />
      </DataTable>
    </section>
    {form && <UsuarioFormDialog key={form.usuario?.idUsuario ?? 'new'} usuario={form.usuario} funcionarios={funcionarios}
      loadingFuncionarios={loadingFuncionarios} funcionariosError={funcionariosError} saving={saving} error={formError} fieldErrors={fieldErrors}
      onSave={requestSave} onReload={reload} onHide={() => { if (!busy.current) setForm(null); }} />}
    <Dialog header="Confirmar alteração de acesso" visible={!!confirmation} modal style={{ width: '480px', maxWidth: '95vw' }}
      closable={!saving} closeOnEscape={!saving} onHide={() => { if (!busy.current) setConfirmation(null); }}>
      <p>Esta alteração poderá encerrar sessões ativas deste usuário. Deseja continuar?</p>
      <div className="dialog-actions"><Button label="Cancelar" outlined disabled={saving} onClick={() => setConfirmation(null)} />
        <Button label="Confirmar" loading={saving} disabled={saving} onClick={() => save(confirmation)} /></div>
    </Dialog>
  </>;
}
