import { precoDecimal, telefoneValido, digitosTelefone, mascaraTelefone, normalizarNomeCategoria } from './valores';
export { precoDecimal } from './valores';

export const configs = {
  clientes: {
    title: 'Clientes', singular: 'cliente', id: 'idCliente', create: 'Novo cliente',
    description: 'Organize os clientes e seus contatos.',
    search: 'Buscar por nome, telefone ou e-mail',
    policy: 'Clientes com pedidos mantêm o nome. Telefone e e-mail podem ser corrigidos; os pedidos exibem os contatos atuais.',
    columns: [['nome', 'Nome'], ['telefone', 'Telefone'], ['email', 'E-mail']],
  },
  categorias: {
    title: 'Categorias', singular: 'categoria', id: 'idCategoria', create: 'Nova categoria',
    description: 'Organize as categorias dos produtos.', search: 'Buscar por nome',
    policy: 'Categorias com produtos vinculados não podem ser renomeadas ou excluídas.',
    columns: [['nome', 'Nome']],
  },
  produtos: {
    title: 'Produtos', singular: 'produto', id: 'idProduto', create: 'Novo produto',
    description: 'Gerencie o catálogo de produtos da confecção.', search: 'Buscar por nome, descrição ou categoria',
    policy: 'Produtos com pedidos, fichas, produções, estoque, movimentações ou ajustes permitem alterar somente o preço de catálogo. Preços dos itens de pedidos são preservados.',
    columns: [['nome', 'Nome'], ['descricao', 'Descrição'], ['categoria', 'Categoria'], ['preco', 'Preço']],
  },
};

export function validarCadastro(kind, values, original = null) {
  const errors = {};
  const changed = key => !original || values[key] !== (original[key] ?? '');
  if (kind !== 'clientes' || changed('nome')) {
    if (!values.nome?.trim()) errors.nome = 'O nome é obrigatório.';
    else if (values.nome.length > 100) errors.nome = 'O nome deve ter no máximo 100 caracteres.';
  }
  if (kind === 'clientes') {
    const telefoneInalterado = original && values.telefone === (telefoneValido(original.telefone) ? mascaraTelefone(original.telefone) : original.telefone ?? '');
    if (!telefoneInalterado && !telefoneValido(values.telefone)) errors.telefone = 'Informe um telefone brasileiro com DDD e 10 ou 11 dígitos.';
    const email = values.email?.trim() ?? '';
    if (changed('email') && email && (email.length > 100 || !/^[^\s@]+@[^\s@]+$/.test(email))) errors.email = 'Informe um e-mail válido com até 100 caracteres.';
  }
  if (kind === 'produtos') {
    if (values.descricao?.length > 255) errors.descricao = 'A descrição deve ter no máximo 255 caracteres.';
    if (precoDecimal(values.preco) === null) errors.preco = 'Informe um preço maior que zero, com até 10 dígitos inteiros e 2 casas decimais.';
    if (!Number.isInteger(Number(values.idCategoria)) || Number(values.idCategoria) <= 0) errors.idCategoria = 'Selecione uma categoria existente.';
  }
  return errors;
}

export function payloadCadastro(kind, values, original) {
  // Preserva exatamente valores históricos que não foram editados, inclusive null e espaços.
  const text = key => original && values[key] === (original[key] ?? '') ? original[key] : values[key].trim();
  const result = { nome: kind === 'categorias' && (!original || values.nome !== original.nome) ? normalizarNomeCategoria(values.nome) : text('nome') };
  if (kind === 'clientes') {
    const telefoneInalterado = original && values.telefone === (telefoneValido(original.telefone) ? mascaraTelefone(original.telefone) : original.telefone ?? '');
    Object.assign(result, {
      telefone: telefoneInalterado ? original.telefone : digitosTelefone(values.telefone),
      email: original && values.email === (original.email ?? '') ? original.email : values.email.trim() || null,
    });
  }
  if (kind === 'produtos') Object.assign(result, {
    descricao: text('descricao') ?? null, preco: precoDecimal(values.preco), idCategoria: Number(values.idCategoria),
  });
  return result;
}
