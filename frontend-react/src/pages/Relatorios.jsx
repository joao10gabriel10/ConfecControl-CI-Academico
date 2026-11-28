import { useMemo, useState } from 'react';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { dataCivil } from '../components/producao/ProducaoStatus';
import { moeda } from '../components/pedidos/regras';
import { quantidadeInsumo } from '../components/insumos/valores';
import { listarPedidos } from '../services/pedidos';
import { listarProducoes } from '../services/producoes';
import { listarEstoqueProdutos } from '../services/estoqueProdutos';
import { listarEstoqueMaterias } from '../services/insumos';
import { baixarCsv, filtrarRegistros, resumoProduzido, resumirMaterias, situacaoMinimo } from '../services/relatorios';
import './pedidos.css';

const nomeProduto = r => r.produto?.nome ?? '';
const nomeMateria = r => r.materiaPrima?.nome ?? '';
const texto = value => value == null || value === '' ? 'Não informado' : value;
const financeiro = value => value == null || value === '' ? 'Não informado' : moeda(value);
const opcoes = { pedidos: 'Pedidos', producoes: 'Produções', produtos: 'Produtos acabados', materias: 'Matérias-primas' };

export default function Relatorios() {
  const pedidos = useConsultaAdministrativa(listarPedidos);
  const producoes = useConsultaAdministrativa(listarProducoes);
  const produtos = useConsultaAdministrativa(listarEstoqueProdutos);
  const materias = useConsultaAdministrativa(listarEstoqueMaterias);
  const [aba, setAba] = useState('pedidos');
  const [busca, setBusca] = useState(''), [status, setStatus] = useState(''), [inicio, setInicio] = useState(''), [fim, setFim] = useState(''), [first, setFirst] = useState(0);
  const consultas = { pedidos, producoes, produtos, materias }, consulta = consultas[aba];
  const data = consulta.data ?? [];
  const temporal = aba === 'pedidos' || aba === 'producoes';
  const campoData = aba === 'pedidos' ? 'dataPedido' : aba === 'producoes' ? 'dataInicio' : undefined;
  const buscaProduto = aba === 'materias' ? nomeMateria : aba === 'pedidos' ? undefined : nomeProduto;
  const filtrados = useMemo(() => filtrarRegistros(data, { busca: buscaProduto ? busca : '', status: temporal ? status : '', inicio: temporal ? inicio : '', fim: temporal ? fim : '' }, { campoData, produto: buscaProduto }), [data, busca, status, inicio, fim, temporal, campoData, buscaProduto]);
  const statuses = [...new Set(data.map(r => r.status).filter(s => typeof s === 'string' && s.trim()))].sort((a,b) => a.localeCompare(b, 'pt-BR'));
  const resumo = aba === 'producoes' ? resumoProduzido(filtrados) : aba === 'materias' ? resumirMaterias(filtrados) : null;
  function mudarAba(value) { setAba(value); setBusca(''); setStatus(''); setInicio(''); setFim(''); setFirst(0); }
  const colunas = {
    pedidos: [
      ['Pedido', r => texto(r.idPedido)], ['Cliente', r => texto(r.cliente?.nome)], ['Data do pedido', r => dataCivil(r.dataPedido)],
      ['Situação', r => texto(r.status)], ['Valor registrado', r => financeiro(r.valorTotal)],
    ],
    producoes: [
      ['Produção', r => texto(r.idProducao)], ['Produto', r => texto(r.produto?.nome)], ['Início', r => dataCivil(r.dataInicio)],
      ['Situação', r => texto(r.status)], ['Quantidade planejada', r => texto(r.quantidadePlanejada)], ['Quantidade produzida informada', r => texto(r.quantidadeProduzida)],
    ],
    produtos: [['Produto', r => texto(r.produto?.nome)], ['Código', r => texto(r.produto?.idProduto)], ['Saldo atual', r => texto(r.quantidadeDisponivel)]],
    materias: [['Matéria-prima', r => texto(r.materiaPrima?.nome)], ['Código', r => texto(r.materiaPrima?.idMateriaPrima)], ['Saldo atual', r => quantidadeInsumo(r.quantidadeDisponivel)],
      ['Unidade atual', r => texto(r.materiaPrima?.unidadeMedida)], ['Mínimo cadastrado', r => quantidadeInsumo(r.materiaPrima?.estoqueMinimo)], ['Comparação', situacaoMinimo]],
  }[aba];
  const ids = { pedidos: 'idPedido', producoes: 'idProducao', produtos: 'idEstoque', materias: 'idEstoqueMateriaPrima' };
  return <section className="pedidos-page">
    <PageHeader title="Relatórios" description="Consulte dados registrados de pedidos, produção e estoques." />
    <div className="sector-toolbar"><Button label="Atualizar relatório" outlined icon="pi pi-refresh" disabled={consulta.loading} onClick={() => { setFirst(0); consulta.reload(); }} />
      <Button label="Exportar CSV" outlined icon="pi pi-download" disabled={!consulta.data || !filtrados.length || !!(inicio && fim && inicio > fim)} onClick={() => baixarCsv(`relatorio-${aba}.csv`, colunas.map(c => c[0]), filtrados.map(r => colunas.map(c => c[1](r))))} /></div>
    <section className="sector-table-card" aria-label="Relatório gerencial" aria-busy={consulta.loading}>
      <div className="pedido-filters">
        <label>Relatório<select className="p-inputtext" value={aba} onChange={e => mudarAba(e.target.value)}>{Object.entries(opcoes).map(([key,label]) => <option key={key} value={key}>{label}</option>)}</select></label>
        {buscaProduto && <label>Buscar {aba === 'materias' ? 'matéria-prima' : 'produto'}<InputText value={busca} onChange={e => { setBusca(e.target.value); setFirst(0); }} /></label>}
        {temporal && <><label>Situação<select className="p-inputtext" value={status} onChange={e => { setStatus(e.target.value); setFirst(0); }}><option value="">Todas</option>{statuses.map(s => <option key={s} value={s}>{s}</option>)}</select></label>
          <label>{aba === 'pedidos' ? 'Data do pedido inicial' : 'Início da produção inicial'}<InputText type="date" value={inicio} onChange={e => { setInicio(e.target.value); setFirst(0); }} /></label>
          <label>{aba === 'pedidos' ? 'Data do pedido final' : 'Início da produção final'}<InputText type="date" value={fim} onChange={e => { setFim(e.target.value); setFirst(0); }} /></label></>}
      </div>
      {inicio && fim && inicio > fim && <p role="alert">A data final deve ser igual ou posterior à inicial.</p>}
      {consulta.error && <p role="alert" className="form-error">Não foi possível carregar {opcoes[aba].toLocaleLowerCase('pt-BR')}. {consulta.error}</p>}
      {consulta.loading && <p role="status">Carregando relatório…</p>}
      {consulta.data && <><div className="pedido-summary"><h2>Resumo dos registros exibidos</h2>
        <p>Registros: <strong>{filtrados.length}</strong></p>
        {aba === 'producoes' && <><p>Soma das quantidades produzidas informadas: <strong>{filtrados.length && resumo.ausentes === filtrados.length ? 'Não calculável' : resumo.total.toLocaleString('pt-BR')}</strong></p><p>Registros sem quantidade produzida válida: {resumo.ausentes}. A soma inclui apenas quantidades informadas, independentemente da situação.</p></>}
        {aba === 'materias' && <><p>Saldos registrados abaixo do mínimo: <strong>{resumo.abaixo}</strong></p><p>Comparações não calculáveis por saldo ou mínimo ausente/inválido: {resumo.indisponivel}.</p></>}
        {aba === 'pedidos' && <p>Valores registrados nos pedidos não representam recebimentos, faturamento ou lucro. Não há total financeiro neste relatório.</p>}
        {!temporal && <p>Saldos atuais registrados; não representam saldos históricos. Itens sem registro de saldo não são considerados zero.</p>}
      </div><div className="pedido-table"><DataTable value={filtrados} dataKey={ids[aba]} paginator rows={10} first={first} onPage={e => setFirst(e.first)} emptyMessage={data.length ? 'Nenhum registro corresponde aos filtros.' : 'Nenhum registro disponível.'} tableStyle={{ minWidth: '55rem' }}>
        {colunas.map(([label, render]) => <Column key={label} header={label} body={render} />)}
      </DataTable></div></>}
      <p className="operacao-hint">{aba === 'pedidos' ? 'O período usa a data do pedido; registros sem data são excluídos quando há filtro de período.' : aba === 'producoes' ? 'O período usa a data de início; registros sem data são excluídos quando há filtro de período.' : 'O filtro por produto ou matéria-prima usa o nome atual cadastrado.'}</p>
    </section>
  </section>;
}
