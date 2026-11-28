import { useCallback, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { dataCivil } from '../components/producao/ProducaoStatus';
import FichaForm from '../components/insumos/FichaForm';
import EditorInsumo from '../components/insumos/EditorInsumo';
import { decimalInsumo, quantidadeInsumo, inteiroPositivo } from '../components/insumos/valores';
import { listarProducoes } from '../services/producoes';
import * as service from '../services/insumos';
import './insumos.css';

export default function FichaTecnicaDetalhe() { const { id } = useParams(); return <Detalhe key={id} id={id} />; }
function Detalhe({ id }) {
  const valid = /^[1-9]\d*$/.test(id) && Number(id) <= 2147483647;
  const load = useCallback(options => valid ? service.buscarFicha(id,options) : Promise.reject({ response: { status: 404 } }),[id,valid]);
  const loadItens = useCallback(options => valid ? service.listarComposicao(id,options) : Promise.reject({ response: { status: 404 } }),[id,valid]);
  const ficha = useConsultaAdministrativa(load); const itens = useConsultaAdministrativa(loadItens);
  const materias = useConsultaAdministrativa(service.listarMaterias); const produtos = useConsultaAdministrativa(service.listarProdutosFicha);
  const outras = useConsultaAdministrativa(service.listarFichas); const producoes = useConsultaAdministrativa(listarProducoes);
  const [form,setForm] = useState(null); const [notice,setNotice] = useState('');
  const f = ficha.data; const usadas = (producoes.data ?? []).filter(p => p.idFichaTecnicaUtilizada === f?.idFichaTecnica);
  const protegida = !producoes.data || usadas.length > 0;
  const bloquearItens = protegida || !itens.data || !materias.data || itens.loading || materias.loading;
  const current = form?.item?.materiaPrima;
  const options = [...(materias.data ?? [])];
  if (current && !options.some(m => m.idMateriaPrima === current.idMateriaPrima)) options.push(current);
  function reload() { ficha.reload(); itens.reload(); materias.reload(); produtos.reload(); outras.reload(); producoes.reload(); setNotice(''); }
  async function saveFicha(payload) {
    const result = await service.atualizarFicha(f.idFichaTecnica,payload);
    ficha.confirm(result); setForm(null); setNotice('Ficha técnica atualizada pelo servidor.'); outras.reload();
  }
  async function saveItem(payload) {
    const result = form.item ? await service.atualizarComponente(form.item.idFichaTecnicaItem,payload) : await service.criarComponente(payload);
    itens.confirm([...(itens.data ?? []).filter(i => i.idFichaTecnicaItem !== result.idFichaTecnicaItem),result]);
    setForm(null); setNotice('Componente salvo. A quantidade é por unidade produzida.');
  }
  async function removeItem() {
    await service.removerComponente(form.item.idFichaTecnicaItem);
    itens.confirm(itens.data.filter(i => i.idFichaTecnicaItem !== form.item.idFichaTecnicaItem));
    setForm(null); setNotice('Componente removido após confirmação do servidor.');
  }
  return <section className="operacao-page">
    <PageHeader title={`Ficha técnica #${id}`} description="Consulte a composição por unidade e preserve as versões utilizadas em produção." />
    <div className="operacao-toolbar"><Link className="operacao-detail-link" to="/fichas-tecnicas">Voltar às fichas técnicas</Link>
      <Button label="Atualizar ficha e composição" icon="pi pi-refresh" outlined disabled={!!form || ficha.loading || itens.loading} onClick={reload} /></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {ficha.error && <p role="alert" className="operacao-error">{ficha.error}</p>}
    {ficha.loading && <p role="status">Carregando ficha técnica…</p>}
    {f && <>
      <section className="operacao-card" aria-label="Dados da ficha técnica">
        <div className="operacao-card-heading"><h2>{f.produto?.nome ?? 'Produto não informado'}</h2><span>{f.ativo ? 'Ativa' : 'Inativa'}</span></div>
        <dl className="operacao-info"><div><dt>Versão</dt><dd>{f.versao ?? 'Não informada'}</dd></div><div><dt>Criação</dt><dd>{dataCivil(f.dataCriacao)}</dd></div>
          <div><dt>Utilização em produção</dt><dd>{!producoes.data ? 'Não confirmada' : usadas.length ? 'Ficha utilizada: composição protegida' : 'Nenhuma utilização registrada na consulta'}</dd></div></dl>
        {producoes.error && <p role="alert" className="operacao-error">Não foi possível confirmar o uso da ficha. A composição permanece protegida. {producoes.error}</p>}
        {protegida && <p className="insumos-warning">A composição está protegida. Para mudar o consumo, cadastre outra versão. O servidor também valida a utilização no momento da alteração.</p>}
        {produtos.error && <p role="alert" className="operacao-error">Não foi possível atualizar o catálogo de produtos. {produtos.error}</p>}
        {outras.error && <p role="alert" className="operacao-error">Não foi possível conferir outras versões. {outras.error}</p>}
        <Button label="Editar ficha técnica" outlined disabled={!!form || !outras.data || (!protegida && !produtos.data)} onClick={() => { setForm({ type: 'ficha' }); setNotice(''); }} />
        {usadas.length > 0 && <div className="insumos-links">{usadas.map(p => <Link key={p.idProducao} className="operacao-detail-link" to={`/producoes/${p.idProducao}`}>Produção #{p.idProducao}</Link>)}</div>}
      </section>
      <section className="operacao-card" aria-label="Composição da ficha técnica" aria-busy={itens.loading}>
        <div className="operacao-card-heading"><h2>Insumos por unidade produzida</h2><Button label="Adicionar componente" icon="pi pi-plus" disabled={bloquearItens || !!form} onClick={() => { setForm({ type: 'item',item: null }); setNotice(''); }} /></div>
        {itens.error && <p role="alert" className="operacao-error">{itens.error}</p>}
        {materias.error && <p role="alert" className="operacao-error">Não foi possível carregar matérias-primas. {materias.error}</p>}
        {itens.loading && <p role="status">Carregando composição…</p>}
        {itens.data && <div className="operacao-table"><DataTable value={itens.data} dataKey="idFichaTecnicaItem" paginator rows={10} emptyMessage="Nenhum componente cadastrado. Adicione os insumos antes de iniciar produções." tableStyle={{ minWidth: '700px' }}>
          <Column header="Matéria-prima" body={i => i.materiaPrima?.nome ?? 'Não informada'} />
          <Column header="Quantidade por unidade" body={i => quantidadeInsumo(i.quantidadeNecessaria)} />
          <Column header="Unidade do cadastro" body={i => i.materiaPrima?.unidadeMedida ?? 'Não informada'} />
          <Column header="Situação do insumo" body={i => i.materiaPrima?.ativo == null ? 'Não informada' : i.materiaPrima.ativo ? 'Ativa' : 'Inativa — impede novo consumo'} />
          <Column header="Ações" body={i => <div className="insumos-actions"><Button label="Editar" text aria-label={`Editar componente ${i.idFichaTecnicaItem}`} disabled={bloquearItens || !!form} onClick={() => setForm({ type: 'item',item: i })} />
            <Button label="Remover" text severity="danger" aria-label={`Remover componente ${i.idFichaTecnicaItem}`} disabled={bloquearItens || !!form} onClick={() => setForm({ type: 'remover',item: i })} /></div>} />
        </DataTable></div>}
      </section>
      <section className="operacao-card"><h2>Integração com a produção</h2>
        <p className="operacao-hint">No início da produção, o servidor exige uma ficha ativa com componentes válidos e insumos ativos, calcula o consumo por unidade multiplicado pela quantidade planejada e verifica os saldos. O consumo ocorre uma única vez. As perdas das etapas não reduzem retroativamente esse consumo.</p>
        <p className="operacao-hint">Esta consulta não é uma reserva nem uma validação definitiva de disponibilidade. Não há prévia de consumo disponível; as regras e o congelamento do roteiro são aplicados pelo servidor.</p>
        <div className="insumos-links"><Link className="operacao-detail-link" to="/estoque-materias-primas">Consultar estoque de insumos</Link><Link className="operacao-detail-link" to="/producoes">Abrir produções</Link></div>
      </section>
      {form?.type === 'ficha' && <FichaForm ficha={f} produtos={produtos.data ?? []} fichas={outras.data ?? []} locked={protegida} onSave={saveFicha} onHide={() => setForm(null)} />}
      {form?.type === 'item' && <EditorInsumo title={form.item ? 'Editar componente' : 'Adicionar componente'} initial={{ idMateriaPrima: current?.idMateriaPrima ?? null,quantidadeNecessaria: String(form.item?.quantidadeNecessaria ?? '') }} blocked={bloquearItens}
        build={v => {
          const idMateriaPrima = inteiroPositivo(v.idMateriaPrima);
          if (!options.some(m => m.idMateriaPrima === idMateriaPrima)) throw new Error('Selecione uma matéria-prima cadastrada.');
          if (itens.data.some(i => i.idFichaTecnicaItem !== form.item?.idFichaTecnicaItem && i.materiaPrima?.idMateriaPrima === idMateriaPrima)) throw new Error('Esta matéria-prima já está cadastrada na composição.');
          return { idFichaTecnica: f.idFichaTecnica,idMateriaPrima,quantidadeNecessaria: decimalInsumo(v.quantidadeNecessaria,true) };
        }} confirmation={v => `Salvar ${quantidadeInsumo(v.quantidadeNecessaria)} por unidade produzida para o insumo #${v.idMateriaPrima}?`} onSave={saveItem} onHide={() => setForm(null)}>
        {({ values: v,change,disabled }) => <>
          <label htmlFor="componente-materia">Matéria-prima</label><Dropdown inputId="componente-materia" value={v.idMateriaPrima} optionValue="value" filter placeholder="Selecione o insumo" options={options.filter(m => m.ativo || m.idMateriaPrima === current?.idMateriaPrima).map(m => ({ label: `#${m.idMateriaPrima} · ${m.nome} · ${m.unidadeMedida}${m.ativo ? '' : ' (inativa)'}`,value: m.idMateriaPrima,disabled: itens.data.some(i => i.idFichaTecnicaItem !== form.item?.idFichaTecnicaItem && i.materiaPrima?.idMateriaPrima === m.idMateriaPrima) }))} disabled={disabled} onChange={e => change('idMateriaPrima',e.value)} />
          <label htmlFor="componente-quantidade">Quantidade por unidade produzida</label><InputText id="componente-quantidade" inputMode="decimal" value={v.quantidadeNecessaria} disabled={disabled} onChange={e => change('quantidadeNecessaria',e.target.value)} />
          <p>Informe uma quantidade positiva, com até 3 casas decimais, na unidade da matéria-prima selecionada.</p>
          {current?.ativo === false && <p className="insumos-warning">O insumo atual está inativo e impedirá o início de novas produções com esta composição.</p>}
        </>}
      </EditorInsumo>}
      {form?.type === 'remover' && <EditorInsumo title="Remover componente" initial={{}} build={() => ({})} blocked={bloquearItens} confirmation={`Remover ${form.item.materiaPrima?.nome ?? 'este insumo'} da ficha #${f.idFichaTecnica}? O servidor recusará a remoção se a ficha já tiver sido utilizada.`} onSave={removeItem} onHide={() => setForm(null)}>
        {() => <p>Remova somente componentes de uma ficha ainda não utilizada. Revise antes de confirmar.</p>}
      </EditorInsumo>}
    </>}
  </section>;
}
