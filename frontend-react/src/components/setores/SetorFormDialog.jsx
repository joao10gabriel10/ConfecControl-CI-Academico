import { useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { InputText } from 'primereact/inputtext';
import { InputTextarea } from 'primereact/inputtextarea';
import { Checkbox } from 'primereact/checkbox';
import { Button } from 'primereact/button';

export default function SetorFormDialog({ setor, saving, error, fieldErrors = {}, onSave, onHide, onReload }) {
  const [nome, setNome] = useState(setor?.nome ?? '');
  const [descricao, setDescricao] = useState(setor?.descricao ?? '');
  const [ativo, setAtivo] = useState(setor ? setor.ativo : true);
  const [errors, setErrors] = useState({});
  function submit(event) {
    event.preventDefault();
    if (saving) return;
    const validation = {};
    if (!nome.trim()) validation.nome = 'O nome do setor é obrigatório.';
    else if (nome.length > 100) validation.nome = 'O nome deve ter no máximo 100 caracteres.';
    if (descricao.length > 255) validation.descricao = 'A descrição deve ter no máximo 255 caracteres.';
    if (typeof ativo !== 'boolean') validation.ativo = 'Informe a situação ativa do setor.';
    setErrors(validation);
    if (Object.keys(validation).length) return;
    onSave({ nome: nome.trim(), descricao: descricao.trim() || null, ativo });
  }
  const allErrors = { ...fieldErrors, ...errors };
  return <Dialog header={setor ? 'Editar setor' : 'Novo setor'} visible modal onHide={onHide}
    closable={!saving} closeOnEscape={!saving} style={{ width: '500px', maxWidth: '95vw' }}>
    <form onSubmit={submit} aria-label="Formulário de setor" className="sector-form" noValidate aria-busy={saving}>
      {error && <p role="alert" className="form-error">{error}</p>}
      {error && onReload && <Button type="button" label="Recarregar listagem" outlined disabled={saving} onClick={onReload} />}
      <label htmlFor="setor-nome">Nome</label>
      <InputText id="setor-nome" value={nome} maxLength={100} disabled={saving}
        aria-required="true" aria-invalid={!!allErrors.nome} aria-describedby={allErrors.nome ? 'erro-nome' : undefined}
        onChange={(event) => { setNome(event.target.value); setErrors({}); }} />
      {allErrors.nome && <small id="erro-nome" role="alert" className="field-error">{allErrors.nome}</small>}
      <label htmlFor="setor-descricao">Descrição</label>
      <InputTextarea id="setor-descricao" value={descricao} maxLength={255} rows={4} disabled={saving}
        aria-invalid={!!allErrors.descricao} aria-describedby={allErrors.descricao ? 'erro-descricao' : undefined}
        onChange={(event) => { setDescricao(event.target.value); setErrors({}); }} />
      {allErrors.descricao && <small id="erro-descricao" role="alert" className="field-error">{allErrors.descricao}</small>}
      <div className="sector-active"><Checkbox inputId="setor-ativo" checked={ativo === true} disabled={saving}
        onChange={(event) => setAtivo(event.checked)} /><label htmlFor="setor-ativo">Ativo</label></div>
      {allErrors.ativo && <small role="alert" className="field-error">{allErrors.ativo}</small>}
      <div className="dialog-actions"><Button type="button" label="Cancelar" outlined disabled={saving} onClick={onHide} />
        <Button type="submit" label="Salvar" loading={saving} disabled={saving} /></div>
    </form>
  </Dialog>;
}
