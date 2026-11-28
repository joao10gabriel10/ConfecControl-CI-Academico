import { useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { Button } from 'primereact/button';
import { InputText } from 'primereact/inputtext';
import { InputTextarea } from 'primereact/inputtextarea';
import { Dropdown } from 'primereact/dropdown';
import { configs, payloadCadastro, validarCadastro } from './config';
import { mascaraTelefone, telefoneValido, mascaraCentavos, exibirPrecoDecimal, precoColado, normalizarNomeCategoria } from './valores';

export default function CadastroFormDialog({ kind, original, categories, categoryError, saving, error, fieldErrors, onSave, onHide }) {
  const config = configs[kind];
  const [values, setValues] = useState({
    nome: original?.nome ?? '', telefone: telefoneValido(original?.telefone) ? mascaraTelefone(original.telefone) : original?.telefone ?? '', email: original?.email ?? '',
    descricao: original?.descricao ?? '', preco: exibirPrecoDecimal(original?.preco),
    idCategoria: original?.categoria?.idCategoria ?? null,
  });
  const [localErrors, setLocalErrors] = useState({});
  const errors = { ...fieldErrors, ...localErrors };
  function change(key, value) {
    setValues(current => ({ ...current, [key]: value }));
    setLocalErrors(current => ({ ...current, [key]: undefined }));
  }
  function submit(event) {
    event.preventDefault();
    if (saving) return;
    const validation = validarCadastro(kind, values, original);
    if (kind === 'categorias' && !validation.nome && (!original || values.nome !== original.nome)
      && categories.some(item => item.idCategoria !== original?.idCategoria
        && normalizarNomeCategoria(item.nome).toLocaleLowerCase('pt-BR') === normalizarNomeCategoria(values.nome).toLocaleLowerCase('pt-BR'))) {
      validation.nome = 'Já existe uma categoria com este nome.';
    }
    if (kind === 'produtos' && !categories.some(item => item.idCategoria === Number(values.idCategoria))) validation.idCategoria = 'Selecione uma categoria existente.';
    setLocalErrors(validation);
    if (!Object.keys(validation).length && !categoryError) onSave(payloadCadastro(kind, values, original));
  }
  function field(key, label, maxLength, extra = {}) {
    const Component = key === 'descricao' ? InputTextarea : InputText;
    return <div className="cadastro-field"><label htmlFor={`cadastro-${key}`}>{label}</label>
      <Component id={`cadastro-${key}`} value={values[key]} maxLength={maxLength} disabled={saving}
        onChange={event => change(key, key === 'telefone' ? mascaraTelefone(event.target.value) : key === 'preco' ? mascaraCentavos(event.target.value) : event.target.value)} aria-invalid={!!errors[key]}
        aria-describedby={[errors[key] ? `erro-${key}` : '', key === 'telefone' ? 'ajuda-telefone' : ''].filter(Boolean).join(' ') || undefined} {...extra} />
      {errors[key] && <small id={`erro-${key}`} role="alert" className="field-error">{errors[key]}</small>}
    </div>;
  }
  return <Dialog header={original ? `Editar ${config.singular}` : config.create} visible modal
    onHide={onHide} closable={!saving} closeOnEscape={!saving} style={{ width: '540px', maxWidth: '95vw' }}>
    <form className="cadastro-form" aria-label={`Formulário de ${config.singular}`} aria-busy={saving} onSubmit={submit} noValidate>
      <p className="cadastro-policy">{config.policy}</p>
      {error && <p role="alert" className="form-error">{error}</p>}
      {categoryError && <p role="alert" className="form-error">Não foi possível consultar as categorias. Feche o formulário e recarregue a listagem.</p>}
      {field('nome', 'Nome', 100, { 'aria-required': true })}
      {kind === 'clientes' && <>{field('telefone', 'Telefone', undefined, { type: 'tel', inputMode: 'tel', 'aria-required': true })}
        <small id="ajuda-telefone">Informe DDD e número: (11) 3333-4444 ou (11) 99999-0000. Contatos legados sem edição são preservados.</small>
        {field('email', 'E-mail', 100, { type: 'email' })}</>}
      {kind === 'produtos' && <>
        {field('descricao', 'Descrição', 255, { rows: 3 })}
        {field('preco', 'Preço (R$)', undefined, { inputMode: 'numeric', placeholder: '0,00', 'aria-required': true,
          onPaste: event => { event.preventDefault(); change('preco', precoColado(event.clipboardData.getData('text'))); } })}
        <div className="cadastro-field"><label htmlFor="cadastro-categoria">Categoria</label>
          <Dropdown inputId="cadastro-categoria" options={categories} optionLabel="nome" optionValue="idCategoria"
            value={values.idCategoria} onChange={event => change('idCategoria', event.value)} placeholder="Selecione uma categoria"
            disabled={saving || categoryError || categories.length === 0} aria-required="true" aria-invalid={!!errors.idCategoria}
            aria-describedby={errors.idCategoria ? 'erro-idCategoria' : undefined} filter />
          {!categoryError && categories.length === 0 && <small>Cadastre uma categoria em Categorias antes de salvar um produto.</small>}
          {errors.idCategoria && <small id="erro-idCategoria" role="alert" className="field-error">{errors.idCategoria}</small>}
        </div>
      </>}
      <div className="dialog-actions"><Button type="button" label="Cancelar" outlined disabled={saving} onClick={onHide} />
        <Button type="submit" label="Salvar" loading={saving} disabled={saving || categoryError || (kind === 'produtos' && categories.length === 0)} /></div>
    </form>
  </Dialog>;
}
