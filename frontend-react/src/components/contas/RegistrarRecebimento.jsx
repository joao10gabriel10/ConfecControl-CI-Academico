import { useRef, useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { Button } from 'primereact/button';
import { InputText } from 'primereact/inputtext';
import { dataValida, moeda } from '../pedidos/regras';
import { precoDecimal } from '../cadastros/valores';
import { formasPagamento, rotuloPagamento } from '../pedidos/pagamento';
import { dataCivil } from '../producao/ProducaoStatus';
import { registrarRecebimento } from '../../services/recebimentos';
import { mensagemAdministrativa } from '../../services/mensagemAdministrativa';
import { dataLocalHoje } from './regras';
import { useAuth } from '../../auth/useAuth';

export default function RegistrarRecebimento({ conta, usuario, onHide, onSuccess }) {
  const { refreshSession } = useAuth();
  const key = `confeccontrol:recebimento:${usuario}:${conta.idContaReceber}`;
  const [recuperacao,setRecuperacao] = useState(() => { try { return JSON.parse(sessionStorage.getItem(key)); } catch { return null; } });
  const [valor,setValor] = useState(recuperacao?.payload.valor ?? String(conta.valor ?? ''));
  const [data,setData] = useState(recuperacao?.payload.dataRecebimento ?? dataLocalHoje());
  const [forma,setForma] = useState(recuperacao?.payload.formaRecebida ?? '');
  const [review,setReview] = useState(!!recuperacao), [erro,setErro] = useState(''), [saving,setSaving] = useState(false);
  const pending = useRef(false);
  function preparar(e) {
    e.preventDefault(); const decimal=precoDecimal(valor), esperado=precoDecimal(conta.valor);
    if (!decimal || !esperado || decimal !== esperado || !dataValida(data) || !formasPagamento.some(f=>f.value===forma)) { setErro('Informe data, forma e valor integral válido igual ao valor da conta.'); return; }
    setErro(''); setReview(true);
  }
  async function enviar() {
    if (pending.current) return;
    let tentativa = recuperacao;
    if (!tentativa) {
      tentativa = { chave: crypto.randomUUID(), payload: { valor: precoDecimal(valor), dataRecebimento: data, formaRecebida: forma } };
      try { sessionStorage.setItem(key,JSON.stringify(tentativa)); } catch { setErro('Não foi possível guardar a chave de recuperação. O envio não foi realizado.'); return; }
      setRecuperacao(tentativa);
    }
    pending.current=true; setSaving(true); setErro('');
    try { const result=await registrarRecebimento(conta.idContaReceber,tentativa.payload,tentativa.chave); sessionStorage.removeItem(key); onSuccess(result); }
    catch (failure) {
      if ([400,401,403,404,409,422].includes(failure.response?.status)) { try { sessionStorage.removeItem(key); } catch {} setRecuperacao(null); setReview(false); }
      setErro(`${mensagemAdministrativa(failure)} Confira a conta e o histórico antes de repetir. Uma resposta não confirmada pode ser recuperada com a mesma chave.`);
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current=false; setSaving(false); }
  }
  return <Dialog visible modal header={`Receber conta #${conta.idContaReceber}`} onHide={()=>{if(!pending.current) onHide();}} closable={!saving}>
    <form aria-label="Registrar recebimento" className="cadastro-form" onSubmit={preparar}>
      {erro && <p role="alert" className="form-error">{erro}</p>}
      {review ? <><p role="status">Confira os dados antes de confirmar o recebimento integral.</p>
        <dl className="cadastro-detail">
          <div><dt>Cliente</dt><dd>{conta.pedido?.cliente?.nome?.trim() || 'Não informado'}</dd></div>
          <div><dt>Pedido vinculado</dt><dd>{conta.pedido?.idPedido == null ? 'Não informado' : `#${conta.pedido.idPedido}`}</dd></div>
          <div><dt>Valor recebido</dt><dd>{precoDecimal(valor) ? moeda(precoDecimal(valor)) : 'Não informado'}</dd></div>
          <div><dt>Data do recebimento</dt><dd>{dataValida(data) ? dataCivil(data) : 'Não informada'}</dd></div>
          <div><dt>Forma efetivamente recebida</dt><dd>{forma ? rotuloPagamento(forma) : 'Não informada'}</dd></div>
        </dl>
        {recuperacao && <p>Há uma tentativa pendente; a mesma chave será reutilizada.</p>}
        <Button type="button" label="Confirmar recebimento" disabled={saving} loading={saving} onClick={enviar}/>
        {!recuperacao && <Button type="button" label="Voltar" outlined disabled={saving} onClick={()=>setReview(false)}/>}</> : <>
        <label htmlFor="recebimento-valor">Valor recebido (R$)</label><InputText id="recebimento-valor" value={valor} onChange={e=>setValor(e.target.value)}/>
        <label htmlFor="recebimento-data">Data do recebimento</label><InputText id="recebimento-data" type="date" value={data} onChange={e=>setData(e.target.value)}/>
        <label htmlFor="recebimento-forma">Forma efetivamente recebida</label><select id="recebimento-forma" className="p-inputtext" value={forma} onChange={e=>setForma(e.target.value)}><option value="">Selecione</option>{formasPagamento.map(f=><option key={f.value} value={f.value}>{f.label}</option>)}</select>
        <Button type="submit" label="Revisar recebimento"/>
      </>}
    </form>
  </Dialog>;
}
