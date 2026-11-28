import { Dropdown } from 'primereact/dropdown';
import { InputText } from 'primereact/inputtext';
import EditorInsumo from './EditorInsumo';
import { inteiroPositivo, dataValida } from './valores';

export default function FichaForm({ ficha, produtos, fichas = [], locked = false, blocked = false, onSave, onHide }) {
  const options = [...produtos];
  if (ficha?.produto && !options.some(p => p.idProduto === ficha.produto.idProduto)) options.push(ficha.produto);
  return <EditorInsumo title={ficha ? 'Editar ficha técnica' : 'Nova ficha técnica'} initial={{ idProduto: ficha?.produto?.idProduto ?? null, versao: String(ficha?.versao ?? ''), dataCriacao: ficha?.dataCriacao ?? '', ativo: ficha?.ativo ?? false }} blocked={blocked}
    build={v => {
      const payload = { idProduto: inteiroPositivo(v.idProduto),versao: inteiroPositivo(v.versao),dataCriacao: dataValida(v.dataCriacao),ativo: v.ativo };
      if (!options.some(p => p.idProduto === payload.idProduto)) throw new Error('Selecione um produto disponível.');
      if (fichas.some(f => f.idFichaTecnica !== ficha?.idFichaTecnica && f.produto?.idProduto === payload.idProduto && f.versao === payload.versao)) throw new Error('Já existe uma ficha com essa versão para o produto.');
      if (payload.ativo && fichas.some(f => f.idFichaTecnica !== ficha?.idFichaTecnica && f.produto?.idProduto === payload.idProduto && f.ativo)) throw new Error('Já existe uma ficha ativa para o produto. Inative-a antes de ativar outra versão.');
      return payload;
    }} confirmation={v => `Salvar ficha do produto #${v.idProduto}, versão ${v.versao}, como ${v.ativo ? 'ativa' : 'inativa'}? As regras de histórico e de ficha ativa serão validadas pelo servidor.`} onSave={onSave} onHide={onHide}>
    {({ values: v,change,disabled }) => <>
      <p>A composição informa o consumo por unidade produzida. Cadastre a ficha inativa, adicione seus componentes e depois ative-a.</p>
      {locked && <p className="insumos-warning">Produto, versão e data estão protegidos porque a ficha já foi utilizada ou a consulta de utilização não foi confirmada. Apenas a situação pode ser alterada.</p>}
      <label htmlFor="ficha-produto">Produto</label><Dropdown inputId="ficha-produto" value={v.idProduto} optionValue="value" filter options={options.map(p => ({ label: `#${p.idProduto} · ${p.nome}`,value: p.idProduto }))} disabled={disabled || locked} onChange={e => change('idProduto',e.value)} placeholder="Selecione o produto" />
      <label htmlFor="ficha-versao">Versão</label><InputText id="ficha-versao" inputMode="numeric" value={v.versao} disabled={disabled || locked} onChange={e => change('versao',e.target.value)} />
      <label htmlFor="ficha-data">Data de criação</label><InputText id="ficha-data" type="date" value={v.dataCriacao} disabled={disabled || locked} onChange={e => change('dataCriacao',e.target.value)} />
      <label htmlFor="ficha-ativo">Situação da ficha</label><Dropdown inputId="ficha-ativo" value={v.ativo} optionValue="value" options={[{ label: 'Inativa',value: false },{ label: 'Ativa',value: true }]} disabled={disabled} onChange={e => change('ativo',e.value)} />
    </>}
  </EditorInsumo>;
}
