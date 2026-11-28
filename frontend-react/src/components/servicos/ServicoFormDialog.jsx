import { useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { InputText } from 'primereact/inputtext';
import { InputTextarea } from 'primereact/inputtextarea';
import { Dropdown } from 'primereact/dropdown';
import { Button } from 'primereact/button';

export default function ServicoFormDialog({ servico, setores, loadingSetores, setoresError, items, saving, error, fieldErrors = {}, onSave, onHide, onReload }) {
  const [values, setValues] = useState(() => ({ nomeServico: servico?.nomeServico ?? '', descricao: servico?.descricao ?? '', ordem: servico?.ordem == null ? '' : String(servico.ordem), idSetor: servico?.setor?.idSetor ?? null }));
  const [errors, setErrors] = useState({});
  const current = servico?.setor;
  const available = current && !setores.some(setor => setor.idSetor === current.idSetor) ? [...setores, current] : setores;
  const options = available.filter(setor => setor.ativo || setor.idSetor === current?.idSetor);
  const selected = available.find(setor => setor.idSetor === values.idSetor);
  const duplicate = servico?.ativo !== false && values.ordem !== '' && items.some(item => item.ativo === true && item.idServico !== servico?.idServico && item.ordem === Number(values.ordem));
  const blocked = saving || loadingSetores || !!setoresError;
  function change(field, value) {
    setValues(previous => ({ ...previous, [field]: value }));
    setErrors(previous => ({ ...previous, [field]: undefined }));
  }
  function submit(event) {
    event.preventDefault(); if (blocked) return;
    const validation = {};
    if (!values.nomeServico.trim()) validation.nomeServico = 'O nome do serviço é obrigatório.';
    else if (values.nomeServico.length > 100) validation.nomeServico = 'O nome deve ter no máximo 100 caracteres.';
    if (values.descricao.length > 255) validation.descricao = 'A descrição deve ter no máximo 255 caracteres.';
    const ordem = Number(values.ordem);
    if (!/^\d+$/.test(values.ordem) || !Number.isInteger(ordem) || ordem <= 0 || ordem > 2147483647) validation.ordem = 'Informe uma ordem inteira entre 1 e 2147483647.';
    if (!Number.isInteger(values.idSetor) || values.idSetor <= 0 || values.idSetor > 2147483647 || !selected) validation.idSetor = 'Selecione um setor válido.';
    setErrors(validation); if (Object.keys(validation).length) return;
    onSave({ nomeServico: values.nomeServico.trim(), descricao: values.descricao.trim() || null, ordem, idSetor: values.idSetor });
  }
  const allErrors = { ...fieldErrors, ...Object.fromEntries(Object.entries(errors).filter(([, value]) => value)) };
  return <Dialog header={servico ? 'Editar serviço' : 'Novo serviço'} visible modal onHide={onHide} closable={!saving} closeOnEscape={!saving} style={{ width: '560px', maxWidth: '95vw' }}>
    <form className="sector-form" aria-label="Formulário de serviço" aria-busy={saving} noValidate onSubmit={submit}>
      {error && <p role="alert" className="form-error">{error}</p>}
      {setoresError && <p role="alert" className="form-error">Falha ao carregar setores: {setoresError}</p>}
      {(error || setoresError) && <Button type="button" label="Recarregar dados e setores" outlined disabled={saving || loadingSetores} onClick={onReload} />}
      <label htmlFor="servico-nome">Nome</label>
      <InputText id="servico-nome" value={values.nomeServico} maxLength={100} disabled={saving} aria-required="true" aria-invalid={!!allErrors.nomeServico} aria-describedby="servico-erro-nomeServico" onChange={event => change('nomeServico', event.target.value)} />
      {allErrors.nomeServico && <small id="servico-erro-nomeServico" role="alert" className="field-error">{allErrors.nomeServico}</small>}
      <label htmlFor="servico-descricao">Descrição</label>
      <InputTextarea id="servico-descricao" value={values.descricao} maxLength={255} rows={4} disabled={saving} aria-invalid={!!allErrors.descricao} aria-describedby="servico-erro-descricao" onChange={event => change('descricao', event.target.value)} />
      {allErrors.descricao && <small id="servico-erro-descricao" role="alert" className="field-error">{allErrors.descricao}</small>}
      <label htmlFor="servico-ordem">Ordem de execução</label>
      <InputText id="servico-ordem" inputMode="numeric" value={values.ordem} disabled={saving} aria-required="true" aria-invalid={!!allErrors.ordem} aria-describedby="servico-erro-ordem servico-ajuda-ordem" onChange={event => change('ordem', event.target.value)} />
      {allErrors.ordem && <small id="servico-erro-ordem" role="alert" className="field-error">{allErrors.ordem}</small>}
      <small id="servico-ajuda-ordem">A ordem é global. Não é necessário usar números consecutivos.</small>
      {duplicate && <p role="status" className="service-warning">Ordem duplicada: pode impedir o início de novas produções. Esta conferência local é apenas preventiva.</p>}
      <label htmlFor="servico-setor">Setor responsável</label>
      <Dropdown inputId="servico-setor" value={values.idSetor} options={options.map(setor => ({ label: setor.nome + (setor.ativo ? '' : ' (inativo)'), value: setor.idSetor }))} placeholder="Selecione o setor" disabled={blocked} aria-required="true" aria-invalid={!!allErrors.idSetor} aria-describedby="servico-erro-idSetor" onChange={event => change('idSetor', event.value)} />
      {allErrors.idSetor && <small id="servico-erro-idSetor" role="alert" className="field-error">{allErrors.idSetor}</small>}
      {loadingSetores && <p role="status">Carregando setores…</p>}
      {!loadingSetores && !setoresError && !options.length && <p>Nenhum setor disponível. Cadastre um setor ativo antes de continuar.</p>}
      {selected && !selected.ativo && <p role="status" className="service-warning">O setor selecionado está inativo e impedirá o início de novas produções. O cadastro pode ser salvo.</p>}
      {servico && !current && <p>Serviço legado sem setor. Selecione o responsável para regularizar o cadastro.</p>}
      <div className="dialog-actions"><Button type="button" label="Cancelar" outlined disabled={saving} onClick={onHide} /><Button type="submit" label="Salvar" disabled={blocked} loading={saving} /></div>
    </form>
  </Dialog>;
}
