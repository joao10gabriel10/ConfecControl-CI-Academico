import { useEffect, useRef, useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { Button } from 'primereact/button';
import { useAuth } from '../../auth/useAuth';
import { mensagemAdministrativa } from '../../services/mensagemAdministrativa';

const labels = { nome: 'Nome', descricao: 'Descrição', unidadeMedida: 'Unidade', estoqueMinimo: 'Estoque mínimo', ativo: 'Situação', idProduto: 'Produto', versao: 'Versão', dataCriacao: 'Data de criação', idMateriaPrima: 'Matéria-prima', quantidadeNecessaria: 'Quantidade por unidade', quantidade: 'Quantidade', observacao: 'Observação', tipo: 'Tipo' };
export default function EditorInsumo({ title, initial, build, children, confirmation, onSave, onHide, blocked = false }) {
  const [values, setValues] = useState(initial); const [review, setReview] = useState(null);
  const [error, setError] = useState(''); const [fields, setFields] = useState({}); const [saving, setSaving] = useState(false);
  const pending = useRef(false); const alive = useRef(true); const { refreshSession } = useAuth();
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  function change(field, value) { setValues(v => ({ ...v, [field]: value })); setError(''); setFields({}); }
  function submit(event) {
    event.preventDefault(); if (pending.current || blocked || review) return;
    try { setReview(build(values)); setError(''); setFields({}); } catch (failure) { setError(failure.message); }
  }
  async function commit() {
    if (pending.current || !review || blocked) return;
    pending.current = true; setSaving(true); setError('');
    try { await onSave(review); }
    catch (failure) {
      if (!alive.current) return;
      setReview(null); setError(mensagemAdministrativa(failure)); setFields(failure.response?.data?.fieldErrors ?? {});
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current = false; if (alive.current) setSaving(false); }
  }
  return <Dialog header={title} visible modal closable={!saving} closeOnEscape={!saving} onHide={() => { if (!pending.current) onHide(); }} style={{ width: '600px', maxWidth: '95vw' }}>
    <form className="insumos-form" aria-label={title} aria-busy={saving} noValidate onSubmit={submit}>
      {error && <p role="alert" className="operacao-error">{error}</p>}
      {Object.entries(fields).map(([key,message]) => <p key={key} role="alert" className="operacao-error">{labels[key] ?? 'Dados informados'}: {message}</p>)}
      {review ? <>
        <p role="status">{typeof confirmation === 'function' ? confirmation(review) : confirmation}</p>
        <p>Confira os dados. A alteração será aplicada somente após a confirmação do servidor.</p>
        <div className="insumos-actions"><Button label="Voltar ao formulário" type="button" outlined disabled={saving} onClick={() => setReview(null)} />
          <Button label="Confirmar alteração" type="button" loading={saving} disabled={saving || blocked} onClick={commit} /></div>
      </> : <>
        {children({ values, change, disabled: saving })}
        <div className="insumos-actions"><Button label="Cancelar" type="button" outlined disabled={saving} onClick={onHide} />
          <Button label="Revisar dados" type="submit" disabled={saving || blocked} /></div>
      </>}
    </form>
  </Dialog>;
}
