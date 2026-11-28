import { useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { Dropdown } from 'primereact/dropdown';
import { InputText } from 'primereact/inputtext';
import { Button } from 'primereact/button';
import useConsultaAdministrativa from './useConsultaAdministrativa';
import { listarProdutos } from '../../services/producoes';
import { pedidoDoItem } from './ProducaoStatus';

export default function ProducaoFormDialog({ itens, loading, itensError, onReload, saving, error, fieldErrors, onSave, onHide, itemInicial = null, limiteQuantidade = null, commandBlocked = false }) {
  const [origem, setOrigem] = useState('PEDIDO');
  const [idProduto, setIdProduto] = useState(null);
  const estoque = origem === 'ESTOQUE';
  const produtos = useConsultaAdministrativa(listarProdutos, estoque);
  const [idItem, setIdItem] = useState(itemInicial?.idItemPedido ?? null);
  const [quantidade, setQuantidade] = useState('');
  const [data, setData] = useState('');
  const [validation, setValidation] = useState('');
  const item = itens.find(i => i.idItemPedido === idItem);
  const blocked = saving || (estoque ? produtos.loading || !!produtos.error : loading || !!itensError);
  function submit(event) {
    event.preventDefault(); if (blocked || commandBlocked) return;
    if (estoque && !(produtos.data ?? []).some(p => p.idProduto === idProduto)) { setValidation('Selecione um produto cadastrado.'); return; }
    if (!estoque && !item?.produto?.idProduto) { setValidation('Selecione um item de pedido com produto cadastrado.'); return; }
    const n = Number(quantidade);
    if (!/^\d+$/.test(quantidade) || !Number.isInteger(n) || n <= 0 || n > 2147483647) {
      setValidation('Informe uma quantidade inteira entre 1 e 2147483647.'); return;
    }
    if (!estoque && limiteQuantidade !== null && n > limiteQuantidade) {
      setValidation(`A quantidade planejada não pode superar o saldo de ${limiteQuantidade} unidades do item.`); return;
    }
    const parsed = new Date(`${data}T12:00:00Z`);
    if (!/^\d{4}-\d{2}-\d{2}$/.test(data) || !Number.isFinite(parsed.getTime()) || parsed.toISOString().slice(0,10) !== data || data.startsWith('0000')) {
      setValidation('Informe uma data de início válida.'); return;
    }
    setValidation('');
    onSave({ idProduto: estoque ? idProduto : item.produto.idProduto, idItemPedido: estoque ? null : item.idItemPedido, origem, status: 'PLANEJADA',
      quantidadePlanejada: n, quantidadeProduzida: 0, dataInicio: data, dataFim: null });
  }
  return <Dialog header={estoque ? 'Nova produção para estoque' : 'Nova produção por pedido'} visible modal onHide={onHide} closable={!saving} closeOnEscape={!saving} style={{ width: '580px', maxWidth: '95vw' }}>
    <form className="producao-form" aria-label={estoque ? 'Nova produção para estoque' : 'Nova produção por pedido'} onSubmit={submit} noValidate aria-busy={blocked}>
      <p>A produção será criada como planejada. O início valida os serviços ativos, congela o roteiro e consome a matéria-prima.</p>
      {(validation || error) && <p role="alert" className="operacao-error">{validation || error}</p>}
      {Object.entries(fieldErrors ?? {}).map(([field,message]) => <p key={field} role="alert" className="operacao-error">{({ quantidadePlanejada: 'Quantidade planejada', dataInicio: 'Data de início', idItemPedido: 'Item do pedido', idProduto: 'Produto' })[field] ?? 'Dados da produção'}: {message}</p>)}
      <label htmlFor="producao-origem">Tipo de produção</label>
      <Dropdown inputId="producao-origem" value={origem} disabled={saving || !!itemInicial} options={[{ label: 'Por pedido', value: 'PEDIDO' }, { label: 'Para estoque', value: 'ESTOQUE' }]}
        onChange={e => { setOrigem(e.value); setIdItem(null); setIdProduto(null); setValidation(''); }} />
      {estoque ? <>
        <p>Produção interna para abastecer o estoque, sem cliente ou pedido vinculado.</p>
        <label htmlFor="producao-produto">Produto</label>
        <Dropdown inputId="producao-produto" value={idProduto} optionValue="idProduto" optionLabel="nome" filter options={produtos.data ?? []}
          placeholder="Selecione um produto" disabled={blocked} onChange={e => { setIdProduto(e.value); setValidation(''); }} />
        {produtos.loading && <p role="status">Carregando produtos…</p>}
        {produtos.error && <p role="alert" className="operacao-error">{produtos.error}</p>}
        {!produtos.loading && !produtos.error && !produtos.data?.length && <p>Nenhum produto cadastrado disponível.</p>}
        <Button label="Atualizar produtos" type="button" outlined disabled={saving || produtos.loading} onClick={produtos.reload} />
      </> : <>
      <label htmlFor="producao-item">Item do pedido</label>
      <Dropdown inputId="producao-item" value={idItem} optionValue="value" filter options={itens.map(i => ({ value: i.idItemPedido,
        label: `${pedidoDoItem(i,i.idItemPedido)} · ${i.produto?.nome ?? 'Produto não informado'}`, disabled: !i.produto?.idProduto }))}
        placeholder="Selecione o pedido e o item" disabled={blocked || !!itemInicial} onChange={e => { setIdItem(e.value); setValidation(''); }} />
      {loading && <p role="status">Carregando itens dos pedidos…</p>}
      {itensError && <p role="alert" className="operacao-error">{itensError}</p>}
      {!loading && !itensError && !itens.length && <p>Nenhum item de pedido disponível. Cadastre o pedido e seus itens antes de criar a produção.</p>}
      <Button label="Atualizar itens dos pedidos" type="button" outlined disabled={saving || loading} onClick={onReload} />
      {item && <p>Produto: {item.produto?.nome ?? 'Não informado'}. Quantidade do item: {item.quantidade ?? 'Não informada'}. O saldo ainda disponível para planejamento será validado pelo servidor.</p>}
      </>}
      <label htmlFor="producao-quantidade">Quantidade planejada</label>
      <InputText id="producao-quantidade" inputMode="numeric" value={quantidade} disabled={saving} onChange={e => { setQuantidade(e.target.value); setValidation(''); }} aria-required="true" />
      <label htmlFor="producao-data">Data de início</label>
      <InputText id="producao-data" type="date" value={data} disabled={saving} onChange={e => { setData(e.target.value); setValidation(''); }} aria-required="true" />
      <div className="producao-actions"><Button label="Cancelar" type="button" outlined disabled={saving} onClick={onHide} />
        <Button label="Criar produção" type="submit" loading={saving} disabled={blocked || commandBlocked || (estoque ? !produtos.data?.length : !itens.length)} /></div>
    </form>
  </Dialog>;
}
