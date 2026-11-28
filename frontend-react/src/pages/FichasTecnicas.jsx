import { useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Button } from 'primereact/button';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { dataCivil } from '../components/producao/ProducaoStatus';
import FichaForm from '../components/insumos/FichaForm';
import * as service from '../services/insumos';
import './insumos.css';

export default function FichasTecnicas() {
  const consulta = useConsultaAdministrativa(service.listarFichas); const produtos = useConsultaAdministrativa(service.listarProdutosFicha);
  const [form,setForm] = useState(false); const [search,setSearch] = useState(''); const [ativo,setAtivo] = useState(null); const [first,setFirst] = useState(0);
  const navigate = useNavigate();
  const alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  const filtered = useMemo(() => (consulta.data ?? []).filter(f => (ativo === null || f.ativo === ativo)
    && `${f.produto?.idProduto ?? ''} ${f.produto?.nome ?? ''}`.toLocaleLowerCase().includes(search.trim().toLocaleLowerCase())), [consulta.data,ativo,search]);
  async function save(payload) { const result = await service.criarFicha(payload); if (alive.current) navigate(`/fichas-tecnicas/${result.idFichaTecnica}`); }
  return <section className="operacao-page">
    <PageHeader title="Fichas técnicas" description="Administre versões e a composição necessária para produzir uma unidade de cada produto." />
    <div className="insumos-actions"><Button label="Nova ficha técnica" icon="pi pi-plus" disabled={!consulta.data || !produtos.data || produtos.loading || consulta.loading} onClick={() => setForm(true)} />
      <Button label="Atualizar fichas e produtos" icon="pi pi-refresh" outlined disabled={consulta.loading || produtos.loading || form} onClick={() => { setFirst(0); consulta.reload(); produtos.reload(); }} /></div>
    {consulta.error && <p role="alert" className="operacao-error">{consulta.error}</p>}
    {produtos.error && <p role="alert" className="operacao-error">Não foi possível carregar produtos. {produtos.error}</p>}
    <section className="operacao-card" aria-label="Listagem de fichas técnicas" aria-busy={consulta.loading}>
      <div className="insumos-filters"><div><label htmlFor="fichas-busca">Buscar ficha por produto ou código do produto</label><InputText id="fichas-busca" value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></div>
        <div><label htmlFor="fichas-situacao">Situação</label><Dropdown inputId="fichas-situacao" value={ativo} optionValue="value" options={[{ label: 'Todas',value: null },{ label: 'Ativas',value: true },{ label: 'Inativas',value: false }]} onChange={e => { setAtivo(e.value); setFirst(0); }} /></div></div>
      {consulta.loading && <p role="status">Carregando fichas técnicas…</p>}
      {consulta.data && <div className="operacao-table"><DataTable value={filtered} dataKey="idFichaTecnica" paginator rows={10} first={first} onPage={e => setFirst(e.first)} tableStyle={{ minWidth: '700px' }} emptyMessage={consulta.data.length ? 'Nenhuma ficha corresponde aos filtros.' : 'Nenhuma ficha técnica cadastrada.'}>
        <Column field="idFichaTecnica" header="Ficha" /><Column header="Produto" body={f => f.produto?.nome ?? 'Não informado'} /><Column field="versao" header="Versão" />
        <Column header="Situação" body={f => f.ativo == null ? 'Não informada' : f.ativo ? 'Ativa' : 'Inativa'} /><Column header="Criação" body={f => dataCivil(f.dataCriacao)} />
        <Column header="Ações" body={f => <Link className="operacao-detail-link" to={`/fichas-tecnicas/${f.idFichaTecnica}`} aria-label={`Consultar ficha ${f.idFichaTecnica}`}>Consultar composição</Link>} />
      </DataTable></div>}
      {!produtos.loading && produtos.data?.length === 0 && <p>Cadastre um produto pelas funcionalidades existentes antes de criar uma ficha.</p>}
    </section>
    <div className="insumos-links"><Link className="operacao-detail-link" to="/materias-primas">Matérias-primas</Link><Link className="operacao-detail-link" to="/producoes">Produções</Link></div>
    {form && <FichaForm produtos={produtos.data ?? []} fichas={consulta.data ?? []} blocked={!produtos.data?.length || !consulta.data} onSave={save} onHide={() => setForm(false)} />}
  </section>;
}
