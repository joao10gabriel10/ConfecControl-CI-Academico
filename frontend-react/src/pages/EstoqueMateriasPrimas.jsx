import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import { InputTextarea } from 'primereact/inputtextarea';
import { Dropdown } from 'primereact/dropdown';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { formatarHorario } from '../components/operacao/formatarHorario';
import EditorInsumo from '../components/insumos/EditorInsumo';
import { decimalInsumo, escalado, quantidadeInsumo, inteiroPositivo, descricaoValida } from '../components/insumos/valores';
import * as service from '../services/insumos';
import './insumos.css';

function abaixoMinimo(e) {
  const saldo = escalado(e.quantidadeDisponivel), minimo = escalado(e.materiaPrima?.estoqueMinimo);
  return saldo != null && minimo != null && saldo < minimo;
}
function unidadeHistorica(m) {
  if (m.unidadeMedidaSnapshot) return m.unidadeMedidaSnapshot;
  if (m.origem === 'CONSUMO_PRODUCAO') return 'Snapshot não informado';
  return m.materiaPrima?.unidadeMedida ? `${m.materiaPrima.unidadeMedida} (cadastro atual)` : 'Não informada';
}
export default function EstoqueMateriasPrimas() {
  const estoque = useConsultaAdministrativa(service.listarEstoqueMaterias); const movimentos = useConsultaAdministrativa(service.listarMovimentosMaterias);
  const materias = useConsultaAdministrativa(service.listarMaterias);
  const [search,setSearch] = useState(''); const [saldo,setSaldo] = useState(null); const [first,setFirst] = useState(0);
  const [historySearch,setHistorySearch] = useState(''); const [tipo,setTipo] = useState(null); const [origem,setOrigem] = useState(null); const [historyFirst,setHistoryFirst] = useState(0);
  const [form,setForm] = useState(false); const [notice,setNotice] = useState('');
  const filtered = useMemo(() => (estoque.data ?? []).filter(e => {
    const q = escalado(e.quantidadeDisponivel);
    return `${e.materiaPrima?.idMateriaPrima ?? ''} ${e.materiaPrima?.nome ?? ''}`.toLocaleLowerCase().includes(search.trim().toLocaleLowerCase())
      && (saldo === null || (saldo === 'minimo' ? abaixoMinimo(e) : saldo === 'zero' ? q === 0n : q != null && q > 0n));
  }),[estoque.data,search,saldo]);
  const historico = useMemo(() => (movimentos.data ?? []).filter(m => (tipo === null || m.tipo === tipo) && (origem === null || m.origem === origem)
    && `${m.materiaPrima?.idMateriaPrima ?? ''} ${m.materiaPrima?.nome ?? ''} ${m.idProducao ?? ''}`.toLocaleLowerCase().includes(historySearch.trim().toLocaleLowerCase()))
    .sort((a,b) => String(b.dataMovimentacao ?? '').localeCompare(String(a.dataMovimentacao ?? '')) || b.idMovimentacaoMateriaPrima - a.idMovimentacaoMateriaPrima),[movimentos.data,tipo,origem,historySearch]);
  function reload() { setNotice(''); setFirst(0); setHistoryFirst(0); estoque.reload(); movimentos.reload(); materias.reload(); }
  async function save(payload) {
    const result = await service.registrarMovimentoMateria(payload);
    // A API confirma a movimentação; o saldo é relido, sem somas ou subtrações locais.
    if (movimentos.data) movimentos.confirm([result,...movimentos.data.filter(m => m.idMovimentacaoMateriaPrima !== result.idMovimentacaoMateriaPrima)]);
    else movimentos.reload();
    setForm(false); setNotice(`Movimentação #${result.idMovimentacaoMateriaPrima} confirmada pelo servidor. Consulte a atualização do saldo abaixo.`); setHistoryFirst(0);
    await estoque.reload();
  }
  return <section className="operacao-page">
    <PageHeader title="Estoque de matéria-prima" description="Consulte saldos e movimentações reais, incluindo o consumo das produções." />
    <div className="insumos-actions"><Button label="Registrar movimentação" icon="pi pi-plus" disabled={!materias.data?.length || materias.loading || form} onClick={() => { setForm(true); setNotice(''); }} />
      <Button label="Atualizar saldos e histórico" outlined icon="pi pi-refresh" disabled={!!form || estoque.loading || movimentos.loading} onClick={reload} /></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {materias.error && <p role="alert" className="operacao-error">Não foi possível carregar o catálogo de insumos. {materias.error}</p>}
    <section className="operacao-card" aria-label="Saldos de matéria-prima" aria-busy={estoque.loading}>
      <h2>Saldos disponíveis</h2>
      <div className="insumos-filters"><div><label htmlFor="insumos-busca">Buscar saldo por matéria-prima ou código</label><InputText id="insumos-busca" value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></div>
        <div><label htmlFor="insumos-saldo">Disponibilidade</label><Dropdown inputId="insumos-saldo" value={saldo} optionValue="value" options={[{ label: 'Todos',value: null },{ label: 'Com saldo',value: 'positivo' },{ label: 'Sem saldo',value: 'zero' },{ label: 'Abaixo do mínimo',value: 'minimo' }]} onChange={e => { setSaldo(e.value); setFirst(0); }} /></div></div>
      {estoque.error && <p role="alert" className="operacao-error">Não foi possível atualizar os saldos. {estoque.error}</p>}
      {estoque.loading && <p role="status">Carregando saldos de insumos…</p>}
      {estoque.data && <div className="operacao-table"><DataTable value={filtered} dataKey="idEstoqueMateriaPrima" paginator rows={10} first={first} onPage={e => setFirst(e.first)} tableStyle={{ minWidth: '800px' }} emptyMessage={estoque.data.length ? 'Nenhum saldo corresponde aos filtros.' : 'Nenhum saldo de matéria-prima cadastrado.'}>
        <Column header="Código" body={e => e.materiaPrima?.idMateriaPrima ?? '—'} /><Column header="Matéria-prima" body={e => e.materiaPrima?.nome ?? 'Não informada'} />
        <Column header="Quantidade disponível" body={e => quantidadeInsumo(e.quantidadeDisponivel)} /><Column header="Unidade atual" body={e => e.materiaPrima?.unidadeMedida ?? 'Não informada'} />
        <Column header="Estoque mínimo" body={e => quantidadeInsumo(e.materiaPrima?.estoqueMinimo)} /><Column header="Indicador" body={e => escalado(e.quantidadeDisponivel) == null || escalado(e.materiaPrima?.estoqueMinimo) == null ? 'Referência não informada' : abaixoMinimo(e) ? 'Abaixo do mínimo' : 'No mínimo ou acima'} />
      </DataTable></div>}
      <p className="operacao-hint">O mínimo é uma referência cadastral, não uma confirmação de disponibilidade para uma produção. Insumos sem registro de saldo não são exibidos como zero; uma entrada confirmada cria o saldo pelo fluxo existente.</p>
    </section>
    <section className="operacao-card" aria-label="Histórico de movimentações de insumos" aria-busy={movimentos.loading}>
      <h2>Movimentações registradas</h2>
      <div className="insumos-filters"><div><label htmlFor="insumos-historico">Buscar movimento por matéria-prima, código ou produção</label><InputText id="insumos-historico" value={historySearch} onChange={e => { setHistorySearch(e.target.value); setHistoryFirst(0); }} /></div>
        <div><label htmlFor="insumos-tipo">Tipo de movimento</label><Dropdown inputId="insumos-tipo" optionValue="value" value={tipo} options={[{ label: 'Todos',value: null },{ label: 'Entrada',value: 'ENTRADA' },{ label: 'Saída',value: 'SAIDA' }]} onChange={e => { setTipo(e.value); setHistoryFirst(0); }} /></div>
        <div><label htmlFor="insumos-origem">Origem do movimento</label><Dropdown inputId="insumos-origem" optionValue="value" value={origem} options={[{ label: 'Todas',value: null },{ label: 'Manual',value: 'MANUAL' },{ label: 'Consumo de produção',value: 'CONSUMO_PRODUCAO' }]} onChange={e => { setOrigem(e.value); setHistoryFirst(0); }} /></div></div>
      {movimentos.error && <p role="alert" className="operacao-error">Não foi possível atualizar o histórico. {movimentos.error}</p>}
      {movimentos.loading && <p role="status">Carregando movimentações…</p>}
      {movimentos.data && <div className="operacao-table"><DataTable value={historico} dataKey="idMovimentacaoMateriaPrima" paginator rows={10} first={historyFirst} onPage={e => setHistoryFirst(e.first)} tableStyle={{ minWidth: '1100px' }} emptyMessage={movimentos.data.length ? 'Nenhuma movimentação corresponde aos filtros.' : 'Nenhuma movimentação registrada.'}>
        <Column field="idMovimentacaoMateriaPrima" header="Movimento" /><Column header="Matéria-prima" body={m => m.materiaPrima?.nome ?? 'Não informada'} /><Column header="Tipo" body={m => m.tipo ?? 'Não informado'} />
        <Column header="Quantidade" body={m => quantidadeInsumo(m.quantidade)} /><Column header="Unidade" body={unidadeHistorica} />
        <Column header="Origem" body={m => m.origem === 'CONSUMO_PRODUCAO' ? 'Consumo de produção' : m.origem === 'MANUAL' ? 'Manual' : m.origem ?? 'Não informada'} />
        <Column header="Produção" body={m => m.idProducao == null ? '—' : <Link className="operacao-detail-link" to={`/producoes/${m.idProducao}`}>#{m.idProducao}</Link>} />
        <Column header="Data" body={m => formatarHorario(m.dataMovimentacao)} /><Column header="Consumo unitário registrado" body={m => quantidadeInsumo(m.quantidadeNecessariaSnapshot)} />
        <Column header="Observação" body={m => m.observacao || '—'} />
      </DataTable></div>}
      <p className="operacao-hint">O consumo de produção exibe a unidade congelada no movimento. Movimentos manuais sem snapshot mostram a unidade atual do cadastro, que não comprova a unidade histórica. A data é registrada pelo servidor.</p>
    </section>
    <div className="insumos-links"><Link className="operacao-detail-link" to="/materias-primas">Matérias-primas</Link><Link className="operacao-detail-link" to="/fichas-tecnicas">Fichas técnicas</Link><Link className="operacao-detail-link" to="/producoes">Produções</Link></div>
    {form && <EditorInsumo title="Registrar movimentação de insumo" initial={{ idMateriaPrima: null,tipo: 'ENTRADA',quantidade: '',observacao: '' }} blocked={!materias.data?.length}
      build={v => {
        const idMateriaPrima = inteiroPositivo(v.idMateriaPrima);
        if (!materias.data.some(m => m.idMateriaPrima === idMateriaPrima)) throw new Error('Selecione uma matéria-prima cadastrada.');
        if (!['ENTRADA','SAIDA'].includes(v.tipo)) throw new Error('Selecione Entrada ou Saída.');
        return { idMateriaPrima,tipo: v.tipo,quantidade: decimalInsumo(v.quantidade,true),observacao: descricaoValida(v.observacao) };
      }} confirmation={v => `Registrar ${v.tipo === 'ENTRADA' ? 'entrada' : 'saída'} manual de ${quantidadeInsumo(v.quantidade)} ${materias.data.find(m => m.idMateriaPrima === v.idMateriaPrima)?.unidadeMedida ?? ''} para o insumo #${v.idMateriaPrima}? O servidor validará o saldo e registrará a movimentação.`} onSave={save} onHide={() => setForm(false)}>
      {({ values: v,change,disabled }) => <>
        <label htmlFor="movimento-materia">Matéria-prima</label><Dropdown inputId="movimento-materia" value={v.idMateriaPrima} optionValue="value" filter placeholder="Selecione o insumo" options={materias.data.map(m => ({ label: `#${m.idMateriaPrima} · ${m.nome} · ${m.unidadeMedida}${m.ativo ? '' : ' (inativa)'}`,value: m.idMateriaPrima }))} disabled={disabled} onChange={e => change('idMateriaPrima',e.value)} />
        <label htmlFor="movimento-tipo">Tipo</label><Dropdown inputId="movimento-tipo" value={v.tipo} optionValue="value" options={[{ label: 'Entrada',value: 'ENTRADA' },{ label: 'Saída',value: 'SAIDA' }]} disabled={disabled} onChange={e => change('tipo',e.value)} />
        <label htmlFor="movimento-quantidade">Quantidade</label><InputText id="movimento-quantidade" inputMode="decimal" value={v.quantidade} disabled={disabled} onChange={e => change('quantidade',e.target.value)} />
        <label htmlFor="movimento-observacao">Observação</label><InputTextarea id="movimento-observacao" value={v.observacao} maxLength={255} disabled={disabled} onChange={e => change('observacao',e.target.value)} />
        <p>Movimentação manual altera o saldo. Não registre aqui o consumo de uma produção: ele ocorre automaticamente no início da produção. Após erro de comunicação, confira o saldo e o histórico antes de reenviar.</p>
      </>}
    </EditorInsumo>}
  </section>;
}
