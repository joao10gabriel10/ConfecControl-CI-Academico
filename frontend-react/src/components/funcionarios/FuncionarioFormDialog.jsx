import { useMemo, useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import { Checkbox } from 'primereact/checkbox';
import { Button } from 'primereact/button';

export const tiposFuncionario = [
  { label: 'Funcionário', value: 'FUNCIONARIO' },
  { label: 'Encarregado', value: 'ENCARREGADO' },
];

export default function FuncionarioFormDialog({ funcionario, setores, loadingSetores, setoresError,
  saving, error, fieldErrors = {}, onSave, onHide, onReload }) {
  const [values, setValues] = useState(() => ({
    nome: funcionario?.nome ?? '', telefone: funcionario?.telefone ?? '', email: funcionario?.email ?? '',
    tipo: funcionario ? funcionario.tipo : 'FUNCIONARIO', ativo: funcionario ? funcionario.ativo : true,
    idSetor: funcionario?.setor?.idSetor ?? null,
  }));
  const [errors, setErrors] = useState({});
  const options = useMemo(() => {
    // Preserva o vínculo histórico, mesmo se a leitura atual não trouxer o setor.
    const current = funcionario?.setor;
    const available = current && !setores.some((setor) => setor.idSetor === current.idSetor)
      ? [...setores, current] : setores;
    return available.filter((setor) => !values.ativo || setor.ativo || setor.idSetor === current?.idSetor || setor.idSetor === values.idSetor)
      .map((setor) => ({ label: `${setor.nome}${setor.ativo ? '' : ' (inativo)'}`, value: setor.idSetor }));
  }, [setores, funcionario, values.ativo, values.idSetor]);
  function change(field, value) {
    setValues((current) => ({ ...current, [field]: value }));
    setErrors((current) => ({ ...current, [field]: undefined }));
  }
  function submit(event) {
    event.preventDefault();
    if (saving || loadingSetores || setoresError) return;
    const validation = {};
    if (!values.nome.trim()) validation.nome = 'O nome do funcionário é obrigatório.';
    else if (values.nome.length > 100) validation.nome = 'O nome deve ter no máximo 100 caracteres.';
    if (values.telefone.length > 30) validation.telefone = 'O telefone deve ter no máximo 30 caracteres.';
    if (values.email.length > 150) validation.email = 'O e-mail deve ter no máximo 150 caracteres.';
    else if (values.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.email.trim())) validation.email = 'Informe um e-mail válido.';
    if (!tiposFuncionario.some((tipo) => tipo.value === values.tipo)) validation.tipo = 'O tipo do funcionário é obrigatório.';
    if (!Number.isInteger(values.idSetor) || values.idSetor <= 0 || values.idSetor > 2147483647) validation.idSetor = 'Selecione um setor válido.';
    if (typeof values.ativo !== 'boolean') validation.ativo = 'A situação ativa é obrigatória.';
    setErrors(validation);
    if (Object.values(validation).some(Boolean)) return;
    onSave({ ...values, nome: values.nome.trim(), telefone: values.telefone.trim() || null, email: values.email.trim() || null });
  }
  const allErrors = { ...fieldErrors, ...Object.fromEntries(Object.entries(errors).filter(([, value]) => value)) };
  const textFields = [{ field: 'nome', label: 'Nome', max: 100 }, { field: 'telefone', label: 'Telefone', max: 30 }, { field: 'email', label: 'E-mail', max: 150 }];
  return <Dialog header={funcionario ? 'Editar funcionário' : 'Novo funcionário'} visible modal onHide={onHide}
    closable={!saving} closeOnEscape={!saving} style={{ width: '560px', maxWidth: '95vw' }}>
    <form onSubmit={submit} aria-label="Formulário de funcionário" className="employee-form" noValidate aria-busy={saving}>
      {error && <p role="alert" className="form-error">{error}</p>}
      {setoresError && <p role="alert" className="form-error">{setoresError}</p>}
      {(error || setoresError) && <Button type="button" label="Recarregar dados e setores" outlined disabled={saving || loadingSetores} onClick={onReload} />}
      {textFields.map(({ field, label, max }) => <div className="employee-field" key={field}>
        <label htmlFor={`funcionario-${field}`}>{label}</label>
        <InputText id={`funcionario-${field}`} value={values[field]} maxLength={max} disabled={saving}
          type={field === 'email' ? 'email' : field === 'telefone' ? 'tel' : 'text'} aria-required={field === 'nome'}
          aria-invalid={!!allErrors[field]} aria-describedby={allErrors[field] ? `funcionario-erro-${field}` : undefined}
          onChange={(event) => change(field, event.target.value)} />
        {allErrors[field] && <small id={`funcionario-erro-${field}`} role="alert" className="field-error">{allErrors[field]}</small>}
      </div>)}
      <label htmlFor="funcionario-tipo">Tipo</label>
      <Dropdown inputId="funcionario-tipo" value={values.tipo} options={tiposFuncionario} disabled={saving} placeholder="Selecione o tipo"
        aria-required="true" aria-invalid={!!allErrors.tipo} aria-describedby={allErrors.tipo ? 'funcionario-erro-tipo' : undefined}
        onChange={(event) => change('tipo', event.value)} />
      {allErrors.tipo && <small id="funcionario-erro-tipo" role="alert" className="field-error">{allErrors.tipo}</small>}
      <label htmlFor="funcionario-setor">Setor</label>
      <Dropdown inputId="funcionario-setor" value={values.idSetor} options={options} disabled={saving || loadingSetores || !!setoresError}
        placeholder="Selecione o setor" aria-required="true" aria-invalid={!!allErrors.idSetor}
        aria-describedby={allErrors.idSetor ? 'funcionario-erro-idSetor' : undefined} onChange={(event) => change('idSetor', event.value)} />
      {loadingSetores && <p role="status">Carregando setores…</p>}
      {!loadingSetores && !setoresError && !options.length && <p>Nenhum setor disponível. Cadastre um setor antes de continuar.</p>}
      {allErrors.idSetor && <small id="funcionario-erro-idSetor" role="alert" className="field-error">{allErrors.idSetor}</small>}
      <div className="employee-active"><Checkbox inputId="funcionario-ativo" checked={values.ativo === true} disabled={saving}
        onChange={(event) => change('ativo', event.checked)} /><label htmlFor="funcionario-ativo">Ativo</label></div>
      {allErrors.ativo && <small role="alert" className="field-error">{allErrors.ativo}</small>}
      <div className="dialog-actions"><Button type="button" label="Cancelar" outlined disabled={saving} onClick={onHide} />
        <Button type="submit" label="Salvar" loading={saving} disabled={saving || loadingSetores || !!setoresError} /></div>
    </form>
  </Dialog>;
}
