import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button } from 'primereact/button';
import PageHeader from '../components/PageHeader';
import EtapaStatus from '../components/operacao/EtapaStatus';
import ConclusaoEtapaForm from '../components/operacao/ConclusaoEtapaForm';
import useConsultaOperacional from '../components/operacao/useConsultaOperacional';
import { formatarHorario } from '../components/operacao/formatarHorario';
import { useAuth } from '../auth/useAuth';
import * as service from '../services/operacao';
import './operacao.css';

// Os comandos retornam ProducaoServicoResponseDTO, distinto do DTO plano de consulta.
function confirmar(etapa, result) {
  return { ...etapa, statusOperacional: result.statusOperacional,
    quantidadeRecebida: result.quantidadeRecebida, quantidadeProcessada: result.quantidadeProcessada,
    quantidadePerdida: result.quantidadePerdida, quantidadeAprovada: result.quantidadeAprovada,
    dataHoraInicio: result.dataHoraInicio, dataHoraConclusao: result.dataHoraFim };
}

export default function EtapaOperacional() {
  const { id } = useParams();
  // Uma troca de URL desmonta a tela anterior e impede resposta de comando antigo na nova etapa.
  return <Detalhe key={id} id={id} />;
}
function Detalhe({ id }) {
  const { refreshSession, user } = useAuth();
  const load = useCallback((options) => {
    if (!/^[1-9]\d*$/.test(id) || Number(id) > 2147483647)
      return Promise.reject({ response: { status: 404 } });
    return service.buscarEtapa(id, options);
  }, [id]);
  const consulta = useConsultaOperacional(load);
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const pending = useRef(false);
  const alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  async function executar(payload) {
    if (pending.current || consulta.loading || !consulta.data) return;
    pending.current = true; setSaving(true); setNotice(''); setError('');
    const etapa = consulta.data;
    let confirmed = false;
    try {
      const result = payload ? await service.concluirEtapa(id, payload) : await service.iniciarEtapa(id);
      confirmed = true;
      if (!alive.current) return;
      consulta.confirm(confirmar(etapa, result));
      setNotice(payload ? result.producao?.status === 'FINALIZADA'
        ? 'Etapa concluída. Produção finalizada automaticamente e produtos acabados registrados no estoque.'
        : result.quantidadeAprovada === 0
          ? 'Etapa concluída com perda total. Solicite ao administrador o encerramento da produção, sem entrada no estoque.'
          : 'Etapa concluída. Quantidades confirmadas pelo servidor.' : 'Etapa iniciada.');
      await consulta.reload({ keepData: true, commandConfirmed: true });
    } catch (failure) {
      if (!alive.current) return;
      setError(confirmed
        ? 'A operação foi confirmada pelo servidor, mas não foi possível atualizar os detalhes. Atualize os dados antes de continuar.'
        : `A operação não foi confirmada. ${service.mensagemOperacional(failure)}`);
      if (failure.response?.status === 401) await refreshSession();
    } finally { pending.current = false; if (alive.current) setSaving(false); }
  }
  const etapa = consulta.data;
  const busy = saving || consulta.loading;
  return <section className="operacao-page">
    <PageHeader title="Detalhes da etapa" eyebrow="OPERAÇÃO" description="Consulte os dados e registre a execução desta etapa." />
    <div className="operacao-toolbar"><Link to="/operacao" className="operacao-detail-link"><i className="pi pi-arrow-left" aria-hidden="true" /> Voltar às etapas</Link>
      <Button label="Atualizar detalhes" icon="pi pi-refresh" outlined disabled={busy} onClick={() => { setError(''); setNotice(''); consulta.reload(); }} /></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {(error || consulta.error) && <p role="alert" className="operacao-error">{error || consulta.error}</p>}
    {consulta.loading && <p role="status">Carregando detalhes…</p>}
    {etapa && <>
      <section className="operacao-card" aria-label="Dados da etapa" aria-busy={busy}>
        <div className="operacao-card-heading"><h2>Etapa #{etapa.idEtapa}</h2><EtapaStatus status={etapa.statusOperacional} /></div>
        <dl className="operacao-info">
          <div><dt>Produção</dt><dd>{user.tipo === 'ADMINISTRADOR' ? <Link className="operacao-detail-link" to={`/producoes/${etapa.idProducao}`}>#{etapa.idProducao} · Consultar produção</Link> : `#${etapa.idProducao}`}</dd></div>
          <div><dt>Produto</dt><dd>{etapa.nomeProduto ?? 'Não informado'}</dd></div>
          <div><dt>Serviço congelado</dt><dd>{etapa.nomeServico ?? 'Não informado'}</dd></div>
          <div><dt>Setor congelado</dt><dd>{etapa.nomeSetor ?? 'Não informado'}</dd></div>
          <div><dt>Ordem da etapa</dt><dd>{etapa.ordemExecucao ?? '—'}</dd></div>
          <div><dt>Início</dt><dd>{formatarHorario(etapa.dataHoraInicio)}</dd></div>
          <div><dt>Conclusão</dt><dd>{formatarHorario(etapa.dataHoraConclusao)}</dd></div>
        </dl>
        <div className="operacao-quantities">{['Recebida','Processada','Perdida','Aprovada'].map((label) =>
          <div key={label}><span>{label}</span><strong>{etapa[`quantidade${label}`] ?? '—'}</strong></div>)}</div>
        {etapa.statusOperacional === 'PENDENTE' && <div className="operacao-command">
          <p className="operacao-hint">O início depende da sequência, da quantidade disponível e da produção em andamento. A permissão será validada pelo servidor.</p>
          <Button label="Iniciar etapa" icon="pi pi-play" disabled={busy} loading={saving} onClick={() => executar()} /></div>}
      </section>
      {etapa.statusOperacional === 'EM_ANDAMENTO' && <ConclusaoEtapaForm key={etapa.dataHoraInicio} etapa={etapa} busy={busy} onConcluir={executar} />}
    </>}
  </section>;
}
