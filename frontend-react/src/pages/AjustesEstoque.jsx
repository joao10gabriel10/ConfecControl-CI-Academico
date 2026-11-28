import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import { InputTextarea } from 'primereact/inputtextarea';
import PageHeader from '../components/PageHeader';
import EditorInsumo from '../components/insumos/EditorInsumo';
import { dataValida, descricaoValida, inteiroPositivo } from '../components/insumos/valores';
import { dataCivil } from '../components/producao/ProducaoStatus';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { listarProdutos } from '../services/producoes';
import { listarEstoqueProdutos } from '../services/estoqueProdutos';
import * as service from '../services/ajustesEstoque';
import './insumos.css';

const tipoTexto = tipo => ({ ENTRADA: 'Entrada', SAIDA: 'Saída' }[tipo?.toUpperCase()] ?? tipo ?? 'Não informado');
function hoje() {
  const data = new Date();
  return `${data.getFullYear()}-${String(data.getMonth() + 1).padStart(2, '0')}-${String(data.getDate()).padStart(2, '0')}`;
}
export default function AjustesEstoque() {
  const historico = useConsultaAdministrativa(service.listarAjustes);
  const produtos = useConsultaAdministrativa(listarProdutos);
  const estoque = useConsultaAdministrativa(listarEstoqueProdutos);
  const [busca, setBusca] = useState(''), [tipo, setTipo] = useState(''), [inicio, setInicio] = useState(''), [fim, setFim] = useState('');
  const [first, setFirst] = useState(0), [form, setForm] = useState(false), [notice, setNotice] = useState('');
  const filtrados = useMemo(() => (historico.data ?? []).filter(a => {
    const texto = `${a.produto?.nome ?? ''} ${a.produto?.idProduto ?? ''}`.toLocaleLowerCase();
    return texto.includes(busca.trim().toLocaleLowerCase()) && (!tipo || a.tipoMovimentacao?.toUpperCase() === tipo)
      && (!inicio || (a.dataMovimentacao && a.dataMovimentacao >= inicio)) && (!fim || (a.dataMovimentacao && a.dataMovimentacao <= fim));
  }).sort((a, b) => String(b.dataMovimentacao ?? '').localeCompare(String(a.dataMovimentacao ?? '')) || b.idAjuste - a.idAjuste), [historico.data, busca, tipo, inicio, fim]);
  function atualizar() { setNotice(''); setFirst(0); historico.reload(); produtos.reload(); estoque.reload(); }
  async function salvar(payload) {
    let salvo;
    try { salvo = await service.registrarAjuste(payload); }
    catch (error) {
      if (!error.response || error.response.status >= 500) {
        throw { response: { status: 409, data: { message: 'Não foi possível confirmar o resultado. Confira o histórico e o saldo de estoque antes de tentar novamente; o ajuste pode ter sido registrado.' } } };
      }
      throw error;
    }
    setForm(false); setFirst(0); setNotice(`Ajuste #${salvo.idAjuste} confirmado pelo servidor. Atualizando histórico e saldos.`);
    await Promise.all([historico.reload(), estoque.reload()]);
  }
  return <section className="operacao-page">
    <PageHeader title="Ajustes de estoque" eyebrow="ESTOQUE" description="Registre e consulte ajustes manuais de produtos acabados." />
    <div className="operacao-toolbar"><div className="insumos-actions">
      <Button label="Novo ajuste" icon="pi pi-plus" disabled={!produtos.data?.length || produtos.loading || form} onClick={() => { setForm(true); setNotice(''); }} />
      <Button label="Atualizar dados" icon="pi pi-refresh" outlined disabled={form || historico.loading || estoque.loading || produtos.loading} onClick={atualizar} />
    </div><Link className="operacao-detail-link" to="/estoque-produtos">Consultar estoque de produtos acabados</Link></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {produtos.error && <p role="alert" className="operacao-error">Não foi possível carregar os produtos. {produtos.error}</p>}
    {produtos.data && !produtos.data.length && <p>Nenhum produto cadastrado para ajuste.</p>}
    <section className="operacao-card" aria-label="Histórico de ajustes manuais" aria-busy={historico.loading}>
      <h2>Histórico de ajustes manuais</h2>
      <p className="operacao-hint">Este histórico contém somente ajustes manuais; não inclui todas as movimentações de estoque.</p>
      <div className="insumos-filters">
        <div><label htmlFor="ajuste-busca">Buscar produto por nome ou código</label><InputText id="ajuste-busca" value={busca} onChange={e => { setBusca(e.target.value); setFirst(0); }} /></div>
        <div><label htmlFor="ajuste-filtro-tipo">Tipo</label><select className="p-inputtext" id="ajuste-filtro-tipo" value={tipo} onChange={e => { setTipo(e.target.value); setFirst(0); }}><option value="">Todos</option><option value="ENTRADA">Entrada</option><option value="SAIDA">Saída</option></select></div>
        <div><label htmlFor="ajuste-inicio">Data inicial</label><InputText type="date" id="ajuste-inicio" value={inicio} onChange={e => { setInicio(e.target.value); setFirst(0); }} /></div>
        <div><label htmlFor="ajuste-fim">Data final</label><InputText type="date" id="ajuste-fim" value={fim} onChange={e => { setFim(e.target.value); setFirst(0); }} /></div>
      </div>
      {inicio && fim && inicio > fim && <p role="alert">A data inicial deve ser anterior ou igual à data final.</p>}
      {historico.error && <p role="alert" className="operacao-error">Não foi possível carregar o histórico. {historico.error}</p>}
      {historico.loading && <p role="status">Carregando ajustes…</p>}
      {historico.data && <div className="operacao-table"><DataTable value={filtrados} dataKey="idAjuste" paginator rows={10} first={first} onPage={e => setFirst(e.first)} tableStyle={{ minWidth: '750px' }} emptyMessage={historico.data.length ? 'Nenhum ajuste corresponde aos filtros.' : 'Nenhum ajuste manual registrado.'}>
        <Column field="idAjuste" header="Código" /><Column header="Produto" body={a => a.produto?.nome ?? 'Não informado'} />
        <Column header="Tipo" body={a => tipoTexto(a.tipoMovimentacao)} /><Column header="Quantidade" body={a => a.quantidade ?? 'Não informada'} />
        <Column header="Data" body={a => dataCivil(a.dataMovimentacao)} /><Column header="Observação" body={a => a.observacao || '—'} />
      </DataTable></div>}
    </section>
    <section className="operacao-card" aria-label="Saldos de produtos acabados" aria-busy={estoque.loading}>
      <h2>Saldos de produtos acabados</h2><p className="operacao-hint">Saldos confirmados pelo servidor. Produtos sem saldo cadastrado não são exibidos como zero.</p>
      {estoque.error && <p role="alert" className="operacao-error">Não foi possível carregar os saldos. {estoque.error}</p>}
      {estoque.loading && <p role="status">Carregando saldos…</p>}
      {estoque.data && <div className="operacao-table"><DataTable value={estoque.data} dataKey="idEstoque" paginator rows={5} emptyMessage="Nenhum saldo de produto cadastrado."><Column header="Produto" body={e => e.produto?.nome ?? 'Não informado'} /><Column header="Quantidade disponível" body={e => e.quantidadeDisponivel ?? 'Não informada'} /></DataTable></div>}
    </section>
    {form && <EditorInsumo title="Novo ajuste" initial={{ idProduto: '', tipoMovimentacao: 'ENTRADA', quantidade: '', dataMovimentacao: hoje(), observacao: '' }}
      build={v => {
        if (!v.idProduto) throw new Error('Selecione um produto cadastrado.');
        const idProduto = inteiroPositivo(v.idProduto);
        if (!produtos.data.some(p => p.idProduto === idProduto)) throw new Error('Selecione um produto cadastrado.');
        if (!['ENTRADA', 'SAIDA'].includes(v.tipoMovimentacao)) throw new Error('Selecione entrada ou saída.');
        return { idProduto, tipoMovimentacao: v.tipoMovimentacao, quantidade: inteiroPositivo(v.quantidade), dataMovimentacao: dataValida(v.dataMovimentacao), observacao: descricaoValida(v.observacao) };
      }} confirmation={v => `Confirmar ${tipoTexto(v.tipoMovimentacao).toLocaleLowerCase()} de ${v.quantidade} unidade(s) de ${produtos.data.find(p => p.idProduto === v.idProduto)?.nome}, em ${dataCivil(v.dataMovimentacao)}? Observação: ${v.observacao || 'não informada'}.`}
      onSave={salvar} onHide={() => setForm(false)}>
      {({ values: v, change, disabled }) => <>
        <label htmlFor="ajuste-produto">Produto</label><select id="ajuste-produto" className="p-inputtext" value={v.idProduto} disabled={disabled} onChange={e => change('idProduto', e.target.value)}><option value="">Selecione o produto</option>{produtos.data.map(p => <option key={p.idProduto} value={p.idProduto}>#{p.idProduto} · {p.nome}</option>)}</select>
        <label htmlFor="ajuste-tipo">Tipo de movimentação</label><select id="ajuste-tipo" className="p-inputtext" value={v.tipoMovimentacao} disabled={disabled} onChange={e => change('tipoMovimentacao', e.target.value)}><option value="ENTRADA">Entrada</option><option value="SAIDA">Saída</option></select>
        <label htmlFor="ajuste-quantidade">Quantidade</label><InputText id="ajuste-quantidade" inputMode="numeric" value={v.quantidade} disabled={disabled} onChange={e => change('quantidade', e.target.value)} />
        <label htmlFor="ajuste-data">Data da movimentação</label><InputText type="date" id="ajuste-data" value={v.dataMovimentacao} disabled={disabled} onChange={e => change('dataMovimentacao', e.target.value)} />
        <label htmlFor="ajuste-observacao">Observação</label><InputTextarea id="ajuste-observacao" maxLength={255} value={v.observacao} disabled={disabled} onChange={e => change('observacao', e.target.value)} />
        <p>O servidor confirma o saldo e valida a movimentação. Após falha de comunicação, confira o histórico e o saldo antes de tentar novamente.</p>
      </>}
    </EditorInsumo>}
  </section>;
}
