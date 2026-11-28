import { useState } from 'react';
import { formasPagamento, normalizarPagamento } from './pagamento';
import { Dialog } from 'primereact/dialog';
import { InputText } from 'primereact/inputtext';
import { Button } from 'primereact/button';
import { exibirPrecoDecimal, mascaraCentavos, precoColado } from '../cadastros/valores';
import { moeda, moedaCentavos, subtotal, totalItens, validarPedido } from './regras';

export default function PedidoFormDialog({ original, draft, clientes, produtos, saving, error, fieldErrors = {}, progress, onSave, onHide }) {
  const edit = !!original;
  const [values, setValues] = useState({ idCliente: original?.pedido.cliente?.idCliente ?? draft?.idCliente ?? '', dataPedido: original?.pedido.dataPedido ?? draft?.dataPedido ?? '',
    formaPagamento: original ? (normalizarPagamento(original.pedido.formaPagamento) || original.pedido.formaPagamento) : draft?.formaPagamento ?? '', parcelas: String(original?.pedido.parcelas ?? draft?.parcelas ?? 1), condicaoPagamento: original ? (original.pedido.condicaoPagamento ?? '') : (draft?.condicaoPagamento ?? 'A_VISTA'), vencimentoAcordado: original?.pedido.vencimentoAcordado ?? draft?.vencimentoAcordado ?? '' });
  const [itens, setItens] = useState(draft?.itens?.map(i => ({ ...i, quantidade: String(i.quantidade), precoUnitario: exibirPrecoDecimal(i.precoUnitario) })) ?? [{ idProduto: '', quantidade: '1', precoUnitario: '' }]);
  const [errors, setErrors] = useState({});
  const frozen = saving || !!progress;
  const allErrors = { ...fieldErrors, ...errors };
  function change(key, value) {
    setValues(current => {
      const next = { ...current, [key]: value };
      if (key === 'condicaoPagamento' || (key === 'dataPedido' && current.condicaoPagamento === 'A_VISTA')) {
        if (next.condicaoPagamento === 'A_VISTA') next.vencimentoAcordado = next.dataPedido;
        else if (next.dataPedido) { const date = new Date(`${next.dataPedido}T12:00:00Z`); if (Number.isFinite(date.getTime())) { date.setUTCDate(date.getUTCDate() + 30); next.vencimentoAcordado = date.toISOString().slice(0,10); } }
      }
      return next;
    });
    setErrors({});
  }
  function changeItem(index, key, value) {
    setItens(current => current.map((item, i) => {
      if (i !== index) return item;
      return key === 'idProduto' ? { ...item, idProduto: value,
        precoUnitario: exibirPrecoDecimal(produtos.find(p => p.idProduto === Number(value))?.preco) } : { ...item, [key]: value };
    }));
    setErrors({});
  }
  function submit(event) {
    event.preventDefault();
    if (saving || progress?.uncertain || progress?.blocked) return;
    if (progress?.recoverable) { onSave({ values, itens }); return; }
    const validation = validarPedido(values, itens, clientes, produtos, edit);
    setErrors(validation);
    if (!Object.keys(validation).length) onSave({ values: edit && values.formaPagamento === (normalizarPagamento(original.pedido.formaPagamento) || original.pedido.formaPagamento) ? { ...values, formaPagamento: original.pedido.formaPagamento } : values, itens });
  }
  function message(key) {
    return allErrors[key] && <small id={`pedido-erro-${key}`} role="alert" className="field-error">{allErrors[key]}</small>;
  }
  function attrs(key) {
    return { 'aria-invalid': !!allErrors[key], 'aria-describedby': allErrors[key] ? `pedido-erro-${key}` : undefined };
  }
  const title = edit ? `Editar dados do pedido #${original.pedido.idPedido}` : 'Novo pedido';
  return <Dialog header={title} visible modal onHide={onHide} closable={!saving} closeOnEscape={!saving}
    style={{ width: '900px', maxWidth: '95vw' }}>
    <form className="cadastro-form pedido-form" aria-label={title} onSubmit={submit} noValidate aria-busy={saving}>
      <p className="cadastro-policy">{edit ? 'Altere apenas data, forma de pagamento e parcelas. Cliente, situação, total e itens registrados serão preservados.'
        : 'O pedido será cadastrado como ABERTO. Revise os itens e o pagamento antes de salvar.'}</p>
      {error && <p role="alert" className="form-error">{error}</p>}
      {edit && progress?.uncertain && <p role="alert" className="pedido-warning">Resultado da atualização não confirmado. Feche e atualize o pedido antes de repetir qualquer operação.</p>}
      {!edit && progress && <div className="pedido-warning" role="status">A resposta do cadastro não foi confirmada.
        {' '}Repita com segurança: os mesmos dados e a mesma chave serão usados para recuperar o resultado, sem duplicar pedido ou itens.
      </div>}
      {!edit && (!clientes.length || !produtos.length) && <p role="alert" className="form-error">Cadastre clientes e produtos antes de criar pedidos.</p>}
      <div className="pedido-grid">
        <div className="cadastro-field"><label htmlFor="pedido-cliente">Cliente</label>
          <select className="p-inputtext" id="pedido-cliente" value={values.idCliente} disabled={frozen || edit} aria-required="true" {...attrs('idCliente')}
            onChange={e => change('idCliente', e.target.value)}>
            <option value="">Selecione um cliente</option>
            {edit ? <option value={values.idCliente}>{original.pedido.cliente?.nome}</option> : clientes.map(c => <option key={c.idCliente} value={c.idCliente}>{c.nome} (#{c.idCliente})</option>)}
          </select>{message('idCliente')}</div>
        <div className="cadastro-field"><label htmlFor="pedido-data">Data do pedido</label>
          <InputText id="pedido-data" type="date" value={values.dataPedido} disabled={frozen} aria-required="true" {...attrs('dataPedido')}
            onChange={e => change('dataPedido', e.target.value)} />{message('dataPedido')}</div>
        <div className="cadastro-field"><label htmlFor="pedido-pagamento">Forma de pagamento</label>
          <select className="p-inputtext" id="pedido-pagamento" value={values.formaPagamento} disabled={frozen} aria-required="true" {...attrs('formaPagamento')}
            onChange={e => change('formaPagamento', e.target.value)}>
            <option value="" disabled>Selecione uma forma de pagamento</option>
            {edit && !normalizarPagamento(original.pedido.formaPagamento) && <option value={original.pedido.formaPagamento}>{original.pedido.formaPagamento} (histórico)</option>}
            {formasPagamento.map(opcao => <option key={opcao.value} value={opcao.value}>{opcao.label}</option>)}
          </select>{message('formaPagamento')}</div>
        <div className="cadastro-field"><label htmlFor="pedido-parcelas">Parcelas</label>
          <InputText id="pedido-parcelas" inputMode="numeric" value={values.parcelas} disabled={frozen} aria-required="true" {...attrs('parcelas')}
            onChange={e => change('parcelas', e.target.value)} />{message('parcelas')}</div>
        <div className="cadastro-field"><label htmlFor="pedido-condicao">Condição de pagamento</label><select className="p-inputtext" id="pedido-condicao" value={values.condicaoPagamento} disabled={frozen} onChange={e => change('condicaoPagamento',e.target.value)}><option value="">Não informada</option><option value="A_VISTA">À vista</option><option value="A_PRAZO">A prazo</option></select>{message('condicaoPagamento')}</div>
        <div className="cadastro-field"><label htmlFor="pedido-vencimento">Vencimento acordado</label><InputText id="pedido-vencimento" type="date" value={values.vencimentoAcordado} disabled={frozen || values.condicaoPagamento === 'A_VISTA'} onChange={e => change('vencimentoAcordado',e.target.value)} />{message('vencimentoAcordado')}</div>
      </div>
      {!edit && <>
        {itens.map((item, index) => <fieldset className="pedido-item" key={index} disabled={frozen}>
          <legend>Item {index + 1}</legend>
          <div className="pedido-item-grid">
            <div className="cadastro-field"><label htmlFor={`pedido-produto-${index}`}>Produto do item {index + 1}</label>
              <select id={`pedido-produto-${index}`} className="p-inputtext" value={item.idProduto} {...attrs(`produto-${index}`)} aria-required="true"
                onChange={e => changeItem(index, 'idProduto', e.target.value)}><option value="">Selecione um produto</option>
                {produtos.map(p => <option key={p.idProduto} value={p.idProduto}>{p.nome} (#{p.idProduto})</option>)}
              </select>{message(`produto-${index}`)}</div>
            <div className="cadastro-field"><label htmlFor={`pedido-quantidade-${index}`}>Quantidade do item {index + 1}</label>
              <InputText id={`pedido-quantidade-${index}`} inputMode="numeric" value={item.quantidade} {...attrs(`quantidade-${index}`)} aria-required="true"
                onChange={e => changeItem(index, 'quantidade', e.target.value)} />{message(`quantidade-${index}`)}</div>
            <div className="cadastro-field"><label htmlFor={`pedido-preco-${index}`}>Preço unitário (R$) do item {index + 1}</label>
              <InputText id={`pedido-preco-${index}`} inputMode="numeric" placeholder="0,00" value={item.precoUnitario} {...attrs(`preco-${index}`)} aria-required="true"
                onChange={e => changeItem(index, 'precoUnitario', mascaraCentavos(e.target.value))}
                onPaste={e => { e.preventDefault(); changeItem(index, 'precoUnitario', precoColado(e.clipboardData.getData('text'))); }} />{message(`preco-${index}`)}</div>
          </div>
          <div className="pedido-item-footer"><output aria-label={`Subtotal do item ${index + 1}`}>{moedaCentavos(subtotal(item))}</output>
            <Button label={`Remover item ${index + 1}`} type="button" text severity="danger" disabled={frozen} onClick={() => { setItens(current => current.filter((_,i) => i !== index)); setErrors({}); }} /></div>
        </fieldset>)}
        {message('itens')}{message('total')}
        <Button label="Adicionar produto" type="button" icon="pi pi-plus" outlined disabled={frozen || !produtos.length}
          onClick={() => { setItens(current => [...current, { idProduto: '', quantidade: '1', precoUnitario: '' }]); setErrors({}); }} />
        <p className="pedido-total">Total do pedido: <output aria-label="Total do pedido" aria-live="polite">{moedaCentavos(totalItens(itens))}</output></p>
      </>}
      {edit && <p>Total registrado: {moeda(original.pedido.valorTotal)}. Os preços dos itens permanecem registrados.</p>}
      <div className="dialog-actions"><Button label={progress ? edit ? 'Fechar e conferir pedido' : 'Fechar e conferir listagem' : 'Cancelar'} type="button" outlined disabled={saving} onClick={onHide} />
        <Button label={!edit && progress ? 'Recuperar cadastro' : 'Salvar pedido'} type="submit" loading={saving}
          disabled={saving || progress?.uncertain || progress?.blocked || (!edit && (!clientes.length || !produtos.length))} /></div>
    </form>
  </Dialog>;
}
