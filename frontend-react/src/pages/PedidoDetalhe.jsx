import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button } from 'primereact/button';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import ProducaoFormDialog from '../components/producao/ProducaoFormDialog';
import { dataCivil } from '../components/producao/ProducaoStatus';
import PedidoFormDialog from '../components/pedidos/PedidoFormDialog';
import { rotuloPagamento } from '../components/pedidos/pagamento';
import { assinatura, centavos, moeda, moedaCentavos, motivoBloqueioEdicao, normalizarStatus, producoesDoItem, saldoPlanejamento, subtotal, totalItens } from '../components/pedidos/regras';
import * as service from '../services/pedidos';
import { criarProducao } from '../services/producoes';
import { mensagemAdministrativa } from '../services/mensagemAdministrativa';
import { useAuth } from '../auth/useAuth';
import '../components/cadastros/cadastros.css';
import './pedidos.css';

export default function PedidoDetalhe() {
  const { id } = useParams();
  // Remonta por ID na rota para que formulários nunca migrem entre pedidos.
  return <Detalhe key={id} id={id} />;
}
function Detalhe({ id }) {
  const load = useCallback(options => service.carregarDetalhe(id, options), [id]);
  const consulta = useConsultaAdministrativa(load);
  const { refreshSession } = useAuth();
  const [edit, setEdit] = useState(null), [planning, setPlanning] = useState(null);
  const [saving, setSaving] = useState(false), [error, setError] = useState(''), [fields, setFields] = useState({}), [notice, setNotice] = useState('');
  const [uncertain, setUncertain] = useState(false);
  const pending = useRef(false), alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  useEffect(() => {
    if (consulta.data?.auxErrors.some(e => e.error.response?.status === 401)) refreshSession();
  }, [consulta.data, refreshSession]);
  const detalhe = consulta.data;
  const unavailable = !detalhe || detalhe.auxErrors.length > 0;
  const blockEdit = unavailable ? 'Consulte todos os vínculos antes de editar.' : motivoBloqueioEdicao(detalhe);
  const total = detalhe ? totalItens(detalhe.itens) : null;
  const consistent = detalhe && total !== null && total === centavos(detalhe.pedido.valorTotal);
  const canPlan = detalhe && !unavailable && consistent && ['ABERTO', 'PENDENTE'].includes(normalizarStatus(detalhe.pedido.status));

  function open(action) { setError(''); setFields({}); setNotice(''); setUncertain(false); action(); }
  function close() {
    if (pending.current) return;
    setEdit(null); setPlanning(null); setError('');
    if (uncertain) { setNotice('Confira o resultado atualizado antes de repetir qualquer operação.'); consulta.reload(); }
    setUncertain(false);
  }
  async function execute(action, message) {
    if (pending.current || uncertain) return;
    pending.current = true; setSaving(true); setError(''); setFields({});
    let writing = false;
    try {
      const current = await load();
      if (!alive.current) return;
      if (current.auxErrors.length) throw new Error('Não foi possível conferir todos os vínculos. Atualize o pedido.');
      await action(current, () => { writing = true; });
      if (!alive.current) return;
      setEdit(null); setPlanning(null); setNotice(message);
      await consulta.reload();
    } catch (failure) {
      if (!alive.current) return;
      if (writing && ![400,401,403,404,409,422].includes(failure.response?.status)) setUncertain(true);
      setError(failure.response || writing ? mensagemAdministrativa(failure) : failure.message || mensagemAdministrativa(failure));
      setFields(failure.response?.data?.fieldErrors ?? {});
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current = false; if (alive.current) setSaving(false); }
  }
  function saveMetadata({ values }) {
    return execute(async (current, write) => {
      const reason = motivoBloqueioEdicao(current);
      if (reason) throw new Error(reason);
      if (assinatura(current) !== assinatura(edit)) throw new Error('O pedido foi alterado por outra operação. Feche o formulário e atualize os dados.');
      const p = current.pedido;
      write();
      await service.atualizarPedido(p.idPedido, { idCliente: p.cliente.idCliente, status: p.status, valorTotal: p.valorTotal,
        dataPedido: values.dataPedido, formaPagamento: values.formaPagamento, parcelas: Number(values.parcelas), ...(values.condicaoPagamento ? { condicaoPagamento: values.condicaoPagamento, vencimentoAcordado: values.vencimentoAcordado } : {}) });
    }, 'Dados do pedido atualizados com sucesso.');
  }
  function saveProduction(payload) {
    return execute(async (current, write) => {
      const item = current.itens.find(i => i.idItemPedido === payload.idItemPedido);
      if (!item || !['ABERTO', 'PENDENTE'].includes(normalizarStatus(current.pedido.status))
          || totalItens(current.itens) !== centavos(current.pedido.valorTotal) || totalItens(current.itens) === null)
        throw new Error('O pedido mudou ou está incompleto. Atualize os dados antes de planejar.');
      const saldo = saldoPlanejamento(item, current.producoes);
      if (saldo === null || payload.quantidadePlanejada > saldo || item.produto?.idProduto !== payload.idProduto)
        throw new Error('O saldo ou o produto do item mudou. Atualize o pedido antes de planejar.');
      write();
      await criarProducao(payload);
    }, 'Produção criada como planejada. Consulte o lote no módulo de Produções para iniciar.');
  }
  return <section className="pedidos-page">
    <PageHeader title={`Pedido #${id}`} description="Itens registrados, condições de pagamento e acompanhamento da produção." />
    <div className="sector-toolbar"><Link className="operacao-detail-link" to="/pedidos">Voltar aos pedidos</Link>
      <Button label="Atualizar pedido" outlined icon="pi pi-refresh" disabled={saving || consulta.loading || !!edit || !!planning} onClick={consulta.reload} /></div>
    {notice && <p role="status" className="sector-success">{notice}</p>}
    {consulta.loading && <p role="status">Carregando pedido…</p>}
    {consulta.error && <p role="alert" className="form-error">{consulta.error}</p>}
    {detalhe && <>
      {detalhe.auxErrors.map(e => <p key={e.resource} role="alert" className="form-error">Falha ao consultar {e.resource}. {mensagemAdministrativa(e.error)}</p>)}
      <section className="sector-table-card pedido-summary" aria-label="Dados do pedido">
        <dl className="cadastro-detail pedido-grid">
          <div><dt>Cliente</dt><dd>{detalhe.pedido.cliente?.nome ?? 'Não informado'}</dd></div>
          <div><dt>Data</dt><dd>{dataCivil(detalhe.pedido.dataPedido)}</dd></div>
          <div><dt>Situação</dt><dd>{detalhe.pedido.status ?? 'Não informada'}</dd></div>
          <div><dt>Forma de pagamento</dt><dd>{rotuloPagamento(detalhe.pedido.formaPagamento)}</dd></div>
          <div><dt>Condição</dt><dd>{({ A_VISTA: 'À vista', A_PRAZO: 'A prazo' })[detalhe.pedido.condicaoPagamento] ?? 'Não informada'}</dd></div>
          <div><dt>Vencimento acordado</dt><dd>{dataCivil(detalhe.pedido.vencimentoAcordado)}</dd></div>
          <div><dt>Parcelas</dt><dd>{detalhe.pedido.parcelas ?? 'Não informadas'}</dd></div>
          <div><dt>Total registrado</dt><dd>{moeda(detalhe.pedido.valorTotal)}</dd></div>
        </dl>
        <Button label="Editar dados do pedido" icon="pi pi-pencil" outlined disabled={saving || !!blockEdit} onClick={() => open(() => setEdit(detalhe))} />
        {blockEdit && <p className="cadastro-policy">{blockEdit}</p>}
        <p className="cadastro-policy">Cliente, situação e itens históricos são preservados. Finalização, cancelamento e exclusão não estão disponíveis nesta interface.</p>
      </section>
      <section className="sector-table-card pedido-summary" aria-label="Itens do pedido">
        <h2>Itens do pedido</h2>
        {!detalhe.itens.length && <p>Nenhum item registrado. O cadastro pode estar incompleto.</p>}
        <div className="pedido-table"><table className="pedido-detail-table"><thead><tr><th>Item / produto</th><th>Quantidade</th><th>Preço registrado</th><th>Subtotal</th><th>Saldo para planejar</th><th>Produção</th></tr></thead>
          <tbody>{detalhe.itens.map(item => {
            const saldo = detalhe.producoes ? saldoPlanejamento(item, detalhe.producoes) : null;
            return <tr key={item.idItemPedido}><td>#{item.idItemPedido} · {item.produto?.nome ?? 'Produto não informado'}</td><td>{item.quantidade ?? '—'}</td>
              <td>{moeda(item.precoUnitario)}</td><td>{moedaCentavos(subtotal(item))}</td><td>{saldo ?? 'Não disponível'}</td>
              <td><Button label={`Planejar item ${item.idItemPedido}`} text disabled={saving || !canPlan || !item.produto?.idProduto || saldo === null || saldo <= 0}
                onClick={() => open(() => setPlanning({ item, saldo }))} /></td></tr>;
          })}</tbody></table></div>
        <p className="pedido-total">Soma dos itens: {moedaCentavos(total)}</p>
        {!consistent && <p role="alert" className="pedido-warning">O total registrado difere dos itens ou há dados incompletos. O histórico foi preservado. Confira o pedido antes de planejar a produção.</p>}
        <p className="cadastro-policy">O saldo considera a quantidade planejada de todos os lotes não cancelados, inclusive os encerrados por perda total. O servidor valida novamente o limite ao criar a produção.</p>
      </section>
      <section className="sector-table-card pedido-summary" aria-label="Produções vinculadas">
        <h2>Produções vinculadas</h2>
        {detalhe.producoes && !producoesDoItem(detalhe.itens, detalhe.producoes).length && <p>Nenhuma produção vinculada.</p>}
        {detalhe.producoes && producoesDoItem(detalhe.itens, detalhe.producoes).map(p => <p key={p.idProducao}>
          <Link className="operacao-detail-link" to={`/producoes/${p.idProducao}`}>Produção #{p.idProducao}</Link> · Item #{p.idItemPedido} · {p.status ?? 'Situação não informada'} · Planejada: {p.quantidadePlanejada ?? '—'} · Produzida: {p.quantidadeProduzida ?? '—'}
        </p>)}
        <Link className="operacao-detail-link" to="/producoes">Abrir módulo de Produções</Link>
      </section>
    </>}
    {edit && <PedidoFormDialog original={edit} clientes={[]} produtos={[]} saving={saving} error={error} fieldErrors={fields}
      progress={uncertain ? { uncertain: true, confirmed: 0 } : null} onSave={saveMetadata} onHide={close} />}
    {planning && <ProducaoFormDialog itens={[planning.item]} itemInicial={planning.item} limiteQuantidade={planning.saldo}
      loading={false} itensError="" onReload={() => { close(); consulta.reload(); }} saving={saving} commandBlocked={uncertain} error={uncertain ? `${error} Feche e atualize o pedido para conferir. Não repita o envio.` : error}
      fieldErrors={fields} onSave={saveProduction} onHide={close} />}
  </section>;
}
