import { useMemo, useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { InputText } from 'primereact/inputtext';
import { Password } from 'primereact/password';
import { Dropdown } from 'primereact/dropdown';
import { InputSwitch } from 'primereact/inputswitch';
import { Button } from 'primereact/button';

export const perfisUsuario = [
  { label: 'Administrador', value: 'ADMINISTRADOR' },
  { label: 'Encarregado', value: 'ENCARREGADO' },
];

export default function UsuarioFormDialog({ usuario, funcionarios, loadingFuncionarios, funcionariosError,
  saving, error, fieldErrors = {}, onSave, onHide, onReload }) {
  const [values, setValues] = useState(() => ({
    nome: usuario?.nome ?? '', login: usuario?.login ?? '', senha: '',
    tipo: usuario ? usuario.tipo : 'ADMINISTRADOR', ativo: usuario ? usuario.ativo : true,
    idFuncionario: usuario?.funcionario?.idFuncionario ?? null,
  }));
  const [errors, setErrors] = useState({});
  const encarregado = values.tipo === 'ENCARREGADO';
  const blocked = saving || (encarregado && (loadingFuncionarios || !!funcionariosError));
  const options = useMemo(() => {
    const result = funcionarios.filter((funcionario) => funcionario.idFuncionario === usuario?.funcionario?.idFuncionario
      || funcionario.idFuncionario === values.idFuncionario
      || (funcionario.tipo === 'ENCARREGADO' && (!values.ativo || (funcionario.ativo && funcionario.setor?.ativo))))
      .map((funcionario) => ({ value: funcionario.idFuncionario,
        label: `${funcionario.nome}${funcionario.setor ? ` — ${funcionario.setor.nome}${funcionario.setor.ativo ? '' : ' (setor inativo)'}` : ''}${funcionario.ativo ? '' : ' (funcionário inativo)'}` }));
    const current = usuario?.funcionario;
    if (current && !result.some((option) => option.value === current.idFuncionario)) result.push({ value: current.idFuncionario, label: current.nome });
    return result;
  }, [funcionarios, usuario, values.ativo, values.idFuncionario]);
  function change(field, value) {
    setValues((current) => ({ ...current, [field]: value,
      ...(field === 'tipo' && value === 'ADMINISTRADOR' ? { idFuncionario: null } : {}) }));
    setErrors((current) => ({ ...current, [field]: undefined }));
  }
  function submit(event) {
    event.preventDefault();
    if (blocked) return;
    const validation = {};
    if (!values.nome.trim()) validation.nome = 'O nome do usuário é obrigatório.';
    else if (values.nome.length > 100) validation.nome = 'O nome deve ter no máximo 100 caracteres.';
    if (!values.login.trim()) validation.login = 'O login é obrigatório.';
    else if (values.login.length > 50) validation.login = 'O login deve ter no máximo 50 caracteres.';
    if (!perfisUsuario.some((perfil) => perfil.value === values.tipo)) validation.tipo = 'O perfil é obrigatório.';
    if (typeof values.ativo !== 'boolean') validation.ativo = 'A situação ativa é obrigatória.';
    if (!usuario && !values.senha.trim()) validation.senha = 'A senha é obrigatória.';
    else if (values.senha !== '') {
      if (!values.senha.trim() || values.senha.length < 6) validation.senha = 'A senha deve ter pelo menos 6 caracteres.';
      else if (values.senha.length > 100) validation.senha = 'A senha deve ter no máximo 100 caracteres.';
      else if (new TextEncoder().encode(values.senha).byteLength > 72) validation.senha = 'A senha deve ter no máximo 72 bytes UTF-8.';
    }
    if (encarregado && (!Number.isSafeInteger(values.idFuncionario) || values.idFuncionario <= 0)) validation.idFuncionario = 'Selecione um funcionário válido.';
    if (values.tipo === 'ADMINISTRADOR' && values.idFuncionario !== null) validation.idFuncionario = 'Administrador deve permanecer sem funcionário.';
    setErrors(validation);
    if (Object.values(validation).some(Boolean)) return;
    // Não normaliza senha: espaços e bytes fazem parte da credencial informada.
    onSave({ nome: values.nome, login: values.login, senha: values.senha === '' ? null : values.senha,
      tipo: values.tipo, ativo: values.ativo, idFuncionario: values.idFuncionario });
  }
  const allErrors = { ...fieldErrors, ...Object.fromEntries(Object.entries(errors).filter(([, value]) => value)) };
  return <Dialog header={usuario ? 'Editar usuário' : 'Novo usuário'} visible modal onHide={onHide}
    closable={!saving} closeOnEscape={!saving} style={{ width: '580px', maxWidth: '95vw' }}>
    <form onSubmit={submit} aria-label="Formulário de usuário" className="user-form" noValidate aria-busy={saving}>
      {error && <p role="alert" className="form-error">{error}</p>}
      {encarregado && funcionariosError && <p role="alert" className="form-error">{funcionariosError}</p>}
      {(error || (encarregado && funcionariosError)) && <Button type="button" label="Recarregar dados e funcionários" outlined disabled={saving || loadingFuncionarios} onClick={onReload} />}
      {[{ field: 'nome', label: 'Nome', max: 100 }, { field: 'login', label: 'Login', max: 50 }].map(({ field, label, max }) => <div className="user-field" key={field}>
        <label htmlFor={`usuario-${field}`}>{label}</label>
        <InputText id={`usuario-${field}`} value={values[field]} maxLength={max} disabled={saving} autoComplete="off"
          aria-required="true" aria-invalid={!!allErrors[field]} aria-describedby={allErrors[field] ? `usuario-erro-${field}` : undefined}
          onChange={(event) => change(field, event.target.value)} />
        {allErrors[field] && <small id={`usuario-erro-${field}`} role="alert" className="field-error">{allErrors[field]}</small>}
      </div>)}
      <label htmlFor="usuario-senha">Senha</label>
      <Password inputId="usuario-senha" value={values.senha} onChange={(event) => change('senha', event.target.value)}
        feedback={false} disabled={saving} maxLength={100} autoComplete="new-password"
        aria-required={!usuario} aria-invalid={!!allErrors.senha} aria-describedby={allErrors.senha ? 'usuario-erro-senha' : usuario ? 'usuario-senha-ajuda' : undefined} />
      {usuario && <small id="usuario-senha-ajuda">Deixe em branco para manter a senha atual.</small>}
      {allErrors.senha && <small id="usuario-erro-senha" role="alert" className="field-error">{allErrors.senha}</small>}
      <label htmlFor="usuario-tipo">Perfil</label>
      <Dropdown inputId="usuario-tipo" value={values.tipo} options={perfisUsuario} disabled={saving} placeholder="Selecione o perfil"
        aria-required="true" aria-invalid={!!allErrors.tipo} onChange={(event) => change('tipo', event.value)} />
      {allErrors.tipo && <small role="alert" className="field-error">{allErrors.tipo}</small>}
      {encarregado && <>
        <label htmlFor="usuario-funcionario">Funcionário</label>
        <Dropdown inputId="usuario-funcionario" value={values.idFuncionario} options={options} disabled={saving || loadingFuncionarios || !!funcionariosError}
          placeholder="Selecione o funcionário" aria-required="true" aria-invalid={!!allErrors.idFuncionario}
          aria-describedby={allErrors.idFuncionario ? 'usuario-erro-idFuncionario' : undefined} onChange={(event) => change('idFuncionario', event.value)} />
        {loadingFuncionarios && <p role="status">Carregando funcionários…</p>}
        {!loadingFuncionarios && !funcionariosError && !options.length && <p>Nenhum funcionário compatível. Cadastre um funcionário do tipo Encarregado antes de continuar.</p>}
        <small>O setor é definido pelo funcionário. A disponibilidade do vínculo será validada ao salvar.</small>
      </>}
      {allErrors.idFuncionario && <small id="usuario-erro-idFuncionario" role="alert" className="field-error">{allErrors.idFuncionario}</small>}
      <div className="user-active"><InputSwitch inputId="usuario-ativo" checked={values.ativo === true} disabled={saving}
        onChange={(event) => change('ativo', event.value)} /><label htmlFor="usuario-ativo">Ativo</label></div>
      {allErrors.ativo && <small role="alert" className="field-error">{allErrors.ativo}</small>}
      <div className="dialog-actions"><Button type="button" label="Cancelar" outlined disabled={saving} onClick={onHide} />
        <Button type="submit" label="Salvar" loading={saving} disabled={blocked} /></div>
    </form>
  </Dialog>;
}
