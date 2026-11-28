import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button } from 'primereact/button';
import { Column } from 'primereact/column';
import { DataTable } from 'primereact/datatable';
import { InputText } from 'primereact/inputtext';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { dataCivil } from '../components/producao/ProducaoStatus';
import { moeda } from '../components/pedidos/regras';
import { listarContas } from '../services/pedidos';
import { acompanhamento, dataLocalHoje, moedaCentavosExata, resumoPendentes } from '../components/contas/regras';
import { listarRecebimentos } from '../services/recebimentos';
import RegistrarRecebimento from '../components/contas/RegistrarRecebimento';
import { useAuth } from '../auth/useAuth';
import './pedidos.css';

const textoInformado = value => typeof value === 'string' && value.trim() ? value : null;
const valorFormatado = value => value == null || (typeof value === 'string' && !value.trim()) ? 'Não informado' : moeda(value);

export default function ContasReceber() {
  const consulta = useConsultaAdministrativa(listarContas);
  const historico = useConsultaAdministrativa(listarRecebimentos);
  const { user } = useAuth();
  const [receber, setReceber] = useState(null);
  const [busca, setBusca] = useState('');
  const [situacao, setSituacao] = useState('');
  const [inicio, setInicio] = useState('');
  const [fim, setFim] = useState('');
  const [first, setFirst] = useState(0);
  const situacoes = useMemo(() => [...new Set((consulta.data ?? []).map(c => textoInformado(c.status)).filter(Boolean))]
    .sort((a, b) => a.localeCompare(b, 'pt-BR')), [consulta.data]);
  const filtradas = useMemo(() => (consulta.data ?? []).filter(conta => {
    const pedido = conta.pedido?.idPedido;
    const texto = `${conta.pedido?.cliente?.nome ?? ''} ${pedido ?? ''}`.toLocaleLowerCase('pt-BR');
    const vencimento = conta.dataVencimento;
    return texto.includes(busca.trim().replace(/^#/, '').toLocaleLowerCase('pt-BR'))
      && (!situacao || (situacao === 'sem' ? !textoInformado(conta.status) : `status:${conta.status}` === situacao))
      && (!inicio || (vencimento && vencimento >= inicio)) && (!fim || (vencimento && vencimento <= fim));
  }).sort((a, b) => (b.idContaReceber ?? 0) - (a.idContaReceber ?? 0)), [consulta.data, busca, situacao, inicio, fim]);
  const resumo = useMemo(() => resumoPendentes(filtradas), [filtradas]);
  const hoje = dataLocalHoje();
  const vencidas = resumoPendentes(filtradas.filter(c => acompanhamento(c,hoje) === 'Pendente · vencida'));
  const ids = new Set(filtradas.map(c=>c.idContaReceber));
  const registrados = historico.data?.filter(r => ids.has(r.idContaReceber)) ?? [];
  const totalRecebido = resumoPendentes(registrados.map(r => ({status:'PENDENTE',valor:r.valor})));
  return <section className="pedidos-page">
    <PageHeader title="Contas a receber" description="Consulte as contas e suas situações registradas." />
    <div className="sector-toolbar"><Button label="Atualizar contas" outlined icon="pi pi-refresh" disabled={consulta.loading} onClick={() => { setFirst(0); consulta.reload(); historico.reload(); }} /></div>
    {consulta.error && <p role="alert" className="form-error">Não foi possível carregar as contas. {consulta.error}</p>}
    <section className="sector-table-card" aria-label="Listagem de contas a receber" aria-busy={consulta.loading}>
      <div className="pedido-filters">
        <label>Buscar cliente ou pedido<InputText value={busca} onChange={e => { setBusca(e.target.value); setFirst(0); }} /></label>
        <label>Situação<select className="p-inputtext" value={situacao} onChange={e => { setSituacao(e.target.value); setFirst(0); }}>
          <option value="">Todas</option><option value="sem">Não informada</option>
          {situacoes.map(status => <option key={status} value={`status:${status}`}>{status}</option>)}
        </select></label>
        <label>Vencimento inicial<InputText type="date" value={inicio} onChange={e => { setInicio(e.target.value); setFirst(0); }} /></label>
        <label>Vencimento final<InputText type="date" value={fim} onChange={e => { setFim(e.target.value); setFirst(0); }} /></label>
      </div>
      {inicio && fim && inicio > fim && <p role="alert" className="field-error">O vencimento final deve ser igual ou posterior ao inicial.</p>}
      {consulta.loading && <p role="status">Carregando contas a receber…</p>}
      {consulta.data && <div className="pedido-summary" aria-label="Resumo das contas filtradas">
        <h2>Resumo das contas filtradas</h2>
        <p>Contas com situação PENDENTE: <strong>{resumo.quantidade}</strong></p>
        <p>Valor registrado das contas pendentes: <strong>{moedaCentavosExata(resumo.total)}</strong></p>
        <p>Valor pendente vencido: <strong>{moedaCentavosExata(vencidas.total)}</strong> (somente vencimentos válidos anteriores a hoje).</p>
        <p>Recebimentos registrados: <strong>{historico.data ? moedaCentavosExata(totalRecebido.total) : 'Indisponível'}</strong></p>
        {historico.error && <p role="alert">Não foi possível consultar o histórico de recebimentos. {historico.error}</p>}
        {resumo.invalidos > 0 && <p>O total não pode ser calculado: {resumo.invalidos} conta(s) pendente(s) possuem valor ausente, inválido, com mais de duas casas decimais ou acima do limite suportado.</p>}
        <p>{resumo.outrasSituacoes} conta(s) com outras situações ou situação ausente não estão incluídas no total. A classificação de vencimento considera exclusivamente PENDENTE e a data local de hoje ({dataCivil(hoje)}).</p>
      </div>}
      {consulta.data && <div className="pedido-table"><DataTable value={filtradas} dataKey="idContaReceber" paginator rows={10} first={first} onPage={e => setFirst(e.first)}
        emptyMessage={consulta.data.length ? 'Nenhuma conta corresponde aos filtros.' : 'Nenhuma conta a receber cadastrada.'} tableStyle={{ minWidth: '60rem' }}>
        <Column header="Cliente" body={c => textoInformado(c.pedido?.cliente?.nome) ?? 'Não informado'} />
        <Column header="Pedido" body={c => c.pedido?.idPedido == null ? 'Não informado' : `#${c.pedido.idPedido}`} />
        <Column header="Valor da conta" body={c => valorFormatado(c.valor)} />
        <Column header="Forma de pagamento" body={c => textoInformado(c.formaPagamento) ?? 'Não informada'} />
        <Column header="Vencimento" body={c => dataCivil(c.dataVencimento)} />
        <Column header="Situação" body={c => textoInformado(c.status) ?? 'Não informada'} />
        <Column header="Acompanhamento" body={c => acompanhamento(c, hoje)} />
        <Column header="Pedido vinculado" body={c => c.pedido?.idPedido == null ? 'Não disponível' : <Link className="operacao-detail-link" to={`/pedidos/${c.pedido.idPedido}`} aria-label={`Consultar pedido ${c.pedido.idPedido}`}>Consultar pedido</Link>} />
        <Column header="Recebimento" body={c => String(c.status ?? '').trim().toUpperCase() === 'PENDENTE' ? <Button label={`Receber conta ${c.idContaReceber}`} text onClick={()=>setReceber(c)}/> : historico.data?.some(r=>r.idContaReceber===c.idContaReceber) ? 'Registrado' : 'Sem recebimento comprovado'} />
      </DataTable></div>}
      <p className="operacao-hint">A situação histórica não comprova recebimento: somente os registros de recebimento compõem o total recebido.</p>
      {historico.data && <section aria-label="Histórico de recebimentos"><h2>Histórico de recebimentos das contas filtradas</h2>{!registrados.length && <p>Nenhum recebimento registrado.</p>}{registrados.map(r=><p key={r.id}>Conta #{r.idContaReceber} · {valorFormatado(r.valor)} · {dataCivil(r.dataRecebimento)} · {r.formaRecebida} · Usuário #{r.idUsuario}</p>)}</section>}
    </section>
    {receber && <RegistrarRecebimento conta={receber} usuario={user?.idUsuario ?? 'sessao'} onHide={()=>setReceber(null)} onSuccess={()=>{setReceber(null); consulta.reload(); historico.reload();}} />}
  </section>;
}
