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
import EditorInsumo from '../components/insumos/EditorInsumo';
import { decimalInsumo, quantidadeInsumo, unidades, nomeObrigatorio, descricaoValida } from '../components/insumos/valores';
import * as service from '../services/insumos';
import './insumos.css';

export default function MateriasPrimas() {
  const consulta = useConsultaAdministrativa(service.listarMaterias);
  const [search, setSearch] = useState(''); const [ativo, setAtivo] = useState(null); const [first, setFirst] = useState(0);
  const [form, setForm] = useState(null); const [notice, setNotice] = useState('');
  const filtered = useMemo(() => (consulta.data ?? []).filter(m => (ativo === null || m.ativo === ativo)
    && `${m.idMateriaPrima} ${m.nome ?? ''} ${m.descricao ?? ''}`.toLocaleLowerCase().includes(search.trim().toLocaleLowerCase())), [consulta.data,ativo,search]);
  async function save(payload) {
    const result = form.materia ? await service.atualizarMateria(form.materia.idMateriaPrima,payload) : await service.criarMateria(payload);
    consulta.confirm([...(consulta.data ?? []).filter(m => m.idMateriaPrima !== result.idMateriaPrima),result]);
    setFirst(0); setForm(null); setNotice(`Matéria-prima ${result.nome} salva. Situação: ${result.ativo ? 'Ativa' : 'Inativa'}.`);
  }
  return <section className="operacao-page">
    <PageHeader title="Matérias-primas" description="Cadastre os insumos, suas unidades e referências de estoque mínimo." />
    <div className="operacao-toolbar"><div className="insumos-actions"><Button label="Nova matéria-prima" icon="pi pi-plus" disabled={!consulta.data || consulta.loading} onClick={() => { setForm({ materia: null }); setNotice(''); }} />
      <Button label="Atualizar matérias-primas" icon="pi pi-refresh" outlined disabled={consulta.loading || !!form} onClick={() => { setFirst(0); setNotice(''); consulta.reload(); }} /></div>
      <Link className="operacao-detail-link" to="/estoque-materias-primas">Consultar estoque de insumos</Link></div>
    {notice && <p role="status" className="operacao-success">{notice}</p>}
    {consulta.error && <p role="alert" className="operacao-error">{consulta.error}</p>}
    <section className="operacao-card" aria-label="Listagem de matérias-primas" aria-busy={consulta.loading}>
      <div className="insumos-filters"><div><label htmlFor="materia-busca">Buscar matéria-prima por nome ou código</label><InputText id="materia-busca" value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></div>
        <div><label htmlFor="materia-situacao">Situação</label><Dropdown inputId="materia-situacao" optionValue="value" value={ativo} options={[{ label: 'Todas',value: null },{ label: 'Ativas',value: true },{ label: 'Inativas',value: false }]} onChange={e => { setAtivo(e.value); setFirst(0); }} /></div></div>
      {consulta.loading && <p role="status">Carregando matérias-primas…</p>}
      {consulta.data && <div className="operacao-table"><DataTable value={filtered} dataKey="idMateriaPrima" paginator rows={10} first={first} onPage={e => setFirst(e.first)} tableStyle={{ minWidth: '850px' }} emptyMessage={consulta.data.length ? 'Nenhuma matéria-prima corresponde aos filtros.' : 'Nenhuma matéria-prima cadastrada.'}>
        <Column field="idMateriaPrima" header="Código" /><Column field="nome" header="Nome" /><Column header="Descrição" body={m => m.descricao || '—'} />
        <Column header="Unidade" body={m => m.unidadeMedida ?? 'Não informada'} /><Column header="Estoque mínimo" body={m => quantidadeInsumo(m.estoqueMinimo)} />
        <Column header="Situação" body={m => m.ativo == null ? 'Não informada' : m.ativo ? 'Ativa' : 'Inativa'} />
        <Column header="Ações" body={m => <Button label="Editar" text aria-label={`Editar matéria-prima ${m.idMateriaPrima}`} onClick={() => { setForm({ materia: m }); setNotice(''); }} />} />
      </DataTable></div>}
      <p className="operacao-hint">A inativação é feita pela edição do cadastro e impede novos consumos dessa matéria-prima. Os registros vinculados são preservados. Não há exclusão física nesta tela.</p>
    </section>
    {form && <EditorInsumo title={form.materia ? 'Editar matéria-prima' : 'Nova matéria-prima'} initial={{ nome: form.materia?.nome ?? '', descricao: form.materia?.descricao ?? '', unidadeMedida: form.materia?.unidadeMedida ?? 'UNIDADE', estoqueMinimo: String(form.materia?.estoqueMinimo ?? '0'), ativo: form.materia?.ativo ?? true }}
      build={v => { if (!unidades.includes(v.unidadeMedida)) throw new Error('Selecione uma unidade válida.'); return { nome: nomeObrigatorio(v.nome), descricao: descricaoValida(v.descricao), unidadeMedida: v.unidadeMedida, estoqueMinimo: decimalInsumo(v.estoqueMinimo), ativo: v.ativo }; }}
      confirmation={v => `Salvar ${v.nome} como ${v.ativo ? 'ativa' : 'inativa'}, unidade ${v.unidadeMedida} e mínimo ${quantidadeInsumo(v.estoqueMinimo)}?${v.ativo ? '' : ' Novas produções que utilizem esse insumo serão bloqueadas pelo servidor.'}`} onSave={save} onHide={() => setForm(null)}>
      {({ values: v,change,disabled }) => <>
        <label htmlFor="materia-nome">Nome</label><InputText id="materia-nome" value={v.nome} maxLength={255} disabled={disabled} onChange={e => change('nome',e.target.value)} />
        <label htmlFor="materia-descricao">Descrição</label><InputTextarea id="materia-descricao" value={v.descricao} maxLength={255} disabled={disabled} onChange={e => change('descricao',e.target.value)} />
        <label htmlFor="materia-unidade">Unidade de medida</label><Dropdown inputId="materia-unidade" value={v.unidadeMedida} options={unidades} disabled={disabled || !!form.materia} onChange={e => change('unidadeMedida',e.value)} />
        {form.materia && <p>A unidade existente é preservada nesta tela para evitar reinterpretar saldos e quantidades de fichas técnicas.</p>}
        <label htmlFor="materia-minimo">Estoque mínimo</label><InputText id="materia-minimo" inputMode="decimal" value={v.estoqueMinimo} disabled={disabled} onChange={e => change('estoqueMinimo',e.target.value)} />
        <small>Use vírgula ou ponto decimal, até 3 casas, sem separador de milhar.</small>
        <label htmlFor="materia-ativo">Situação do cadastro</label><Dropdown inputId="materia-ativo" value={v.ativo} optionValue="value" options={[{ label: 'Ativa',value: true },{ label: 'Inativa',value: false }]} disabled={disabled} onChange={e => change('ativo',e.value)} />
      </>}
    </EditorInsumo>}
  </section>;
}
