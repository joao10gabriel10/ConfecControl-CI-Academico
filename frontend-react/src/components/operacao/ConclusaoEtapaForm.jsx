import { useState } from 'react';
import { InputNumber } from 'primereact/inputnumber';
import { Button } from 'primereact/button';

export default function ConclusaoEtapaForm({ etapa, busy, onConcluir }) {
  const [perdida, setPerdida] = useState(0);
  const [error, setError] = useState('');
  const recebida = etapa.quantidadeRecebida;
  const valid = Number.isInteger(recebida) && recebida > 0 && Number.isInteger(perdida) && perdida >= 0 && perdida <= recebida;
  function submit(event) {
    event.preventDefault();
    if (busy) return;
    if (!valid) { setError('Informe uma perda inteira entre zero e a quantidade recebida.'); return; }
    setError(''); onConcluir({ quantidadeProcessada: recebida, quantidadePerdida: perdida });
  }
  return <form className="operacao-form operacao-card" aria-label="Concluir etapa" onSubmit={submit} aria-busy={busy}>
    <h2>Concluir etapa</h2><p>O processamento é integral: a quantidade processada deve ser igual à recebida.</p>
    <div className="operacao-form-fields">
      <div><label htmlFor="processada">Quantidade processada</label>
        <InputNumber inputId="processada" value={recebida ?? null} readOnly useGrouping={false} minFractionDigits={0} maxFractionDigits={0} />
        <small>Definida pela quantidade recebida desta etapa.</small></div>
      <div><label htmlFor="perdida">Quantidade perdida</label>
        <InputNumber inputId="perdida" value={perdida} onValueChange={(event) => { setPerdida(event.value); setError(''); }}
          min={0} max={recebida ?? 0} minFractionDigits={0} maxFractionDigits={0} useGrouping={false} disabled={busy}
          aria-describedby="perda-ajuda" />
        <small id="perda-ajuda">De zero até {recebida ?? 'a quantidade recebida'} unidade(s).</small></div>
    </div>
    <div className="operacao-preview"><span>Prévia da quantidade aprovada</span><strong>{valid ? recebida - perdida : '—'}</strong>
      <small>O resultado oficial será confirmado pelo servidor.</small></div>
    {valid && perdida === recebida && <p className="operacao-hint">A perda total conclui esta etapa com zero aprovado. Nenhuma etapa seguinte será iniciada automaticamente.</p>}
    {error && <p role="alert" className="operacao-error">{error}</p>}
    <Button type="submit" label="Concluir etapa" icon="pi pi-check" loading={busy} disabled={busy || !valid} />
  </form>;
}
