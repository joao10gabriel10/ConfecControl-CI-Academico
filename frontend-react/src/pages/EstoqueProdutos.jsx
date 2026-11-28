import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Button } from 'primereact/button';
import { InputText } from 'primereact/inputtext';
import { Dropdown } from 'primereact/dropdown';
import PageHeader from '../components/PageHeader';
import useConsultaAdministrativa from '../components/producao/useConsultaAdministrativa';
import { listarEstoqueProdutos } from '../services/estoqueProdutos';
import './producao-estoque.css';

export default function EstoqueProdutos() {
  const consulta = useConsultaAdministrativa(listarEstoqueProdutos);
  const [search, setSearch] = useState(''); const [saldo, setSaldo] = useState(null); const [first, setFirst] = useState(0);
  const filtered = useMemo(() => (consulta.data ?? []).filter(e => {
    const text = `${e.produto?.idProduto ?? ''} ${e.produto?.nome ?? ''}`.toLocaleLowerCase();
    return text.includes(search.trim().toLocaleLowerCase()) && (saldo === null
      || (saldo === 'positivo' ? e.quantidadeDisponivel > 0 : e.quantidadeDisponivel === 0));
  }).sort((a,b) => (a.produto?.nome ?? '').localeCompare(b.produto?.nome ?? '', 'pt-BR')), [consulta.data,search,saldo]);
  return <section className="producao-page operacao-page">
    <PageHeader title="Estoque de produtos acabados" eyebrow="ESTOQUE" description="Consulte as quantidades disponíveis confirmadas pelo servidor." />
    <div className="operacao-toolbar"><Button label="Atualizar estoque" icon="pi pi-refresh" outlined disabled={consulta.loading} onClick={consulta.reload} />
      <Link className="operacao-detail-link" to="/producoes">Consultar produções</Link></div>
    {consulta.error && <p role="alert" className="operacao-error">{consulta.error}</p>}
    <section className="operacao-card" aria-label="Estoque de produtos" aria-busy={consulta.loading}>
      <div className="producao-filters"><label htmlFor="estoque-busca">Buscar produto por nome ou código<InputText id="estoque-busca" value={search} onChange={e => { setSearch(e.target.value); setFirst(0); }} /></label>
        <div><label htmlFor="estoque-saldo">Disponibilidade</label><Dropdown inputId="estoque-saldo" optionValue="value" value={saldo} onChange={e => { setSaldo(e.value); setFirst(0); }}
          options={[{ label: 'Todos', value: null },{ label: 'Com saldo', value: 'positivo' },{ label: 'Sem saldo', value: 'zero' }]} /></div></div>
      {consulta.loading && <p role="status">Carregando estoque…</p>}
      {consulta.data && <div className="operacao-table"><DataTable value={filtered} dataKey="idEstoque" paginator rows={10} first={first} onPage={e => setFirst(e.first)}
        tableStyle={{ minWidth: '550px' }} emptyMessage={consulta.data.length ? 'Nenhum produto corresponde aos filtros.' : 'Nenhum saldo de produto cadastrado.'}>
        <Column header="Código do produto" body={e => e.produto?.idProduto == null ? '—' : `#${e.produto.idProduto}`} />
        <Column header="Produto" body={e => e.produto?.nome ?? 'Não informado'} />
        <Column header="Quantidade disponível" body={e => e.quantidadeDisponivel == null ? 'Não informada' : e.quantidadeDisponivel.toLocaleString('pt-BR')} />
      </DataTable></div>}
      <p className="operacao-hint">A listagem mostra os saldos cadastrados. Após concluir uma produção, atualize para consultar o saldo atual.</p>
    </section>
    <section className="operacao-card" aria-label="Informações sobre entradas e movimentações">
      <h2>Entradas da produção</h2>
      <p className="operacao-hint">A conclusão da última etapa com quantidade aprovada positiva registra a entrada automaticamente, conforme o roteiro congelado. Perda total não gera entrada.</p>
      <p className="operacao-hint">O histórico de movimentações de produtos ainda não está disponível para consulta nesta interface. O saldo isolado não identifica origem, data ou produção de cada entrada.</p>
    </section>
  </section>;
}
