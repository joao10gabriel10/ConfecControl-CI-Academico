export const navigation = [
  { label: 'Visão geral', items: [{ label: 'Dashboard', path: '/dashboard', icon: 'pi-th-large' }] },
  { label: 'Cadastros', items: [
    { label: 'Clientes', path: '/clientes', icon: 'pi-users' },
    { label: 'Categorias', path: '/categorias', icon: 'pi-tags' },
    { label: 'Produtos', path: '/produtos', icon: 'pi-box' },
    { label: 'Setores', path: '/setores', icon: 'pi-building' },
    { label: 'Serviços', path: '/servicos', icon: 'pi-wrench' },
    { label: 'Funcionários', path: '/funcionarios', icon: 'pi-id-card' },
    { label: 'Usuários', path: '/usuarios', icon: 'pi-user' },
  ] },
  { label: 'Comercial', items: [{ label: 'Pedidos', path: '/pedidos', icon: 'pi-shopping-bag' }] },
  { label: 'Produção', items: [
    { label: 'Produções', path: '/producoes', icon: 'pi-cog' },
    { label: 'Etapas', path: '/etapas', icon: 'pi-sitemap' },
  ] },
  { label: 'Matéria-prima', items: [
    { label: 'Matérias-primas', path: '/materias-primas', icon: 'pi-inbox' },
    { label: 'Fichas técnicas', path: '/fichas-tecnicas', icon: 'pi-file' },
    { label: 'Estoque de matéria-prima', path: '/estoque-materias-primas', icon: 'pi-database' },
  ] },
  { label: 'Estoque', items: [
    { label: 'Produtos acabados', path: '/estoque-produtos', icon: 'pi-warehouse' },
    { label: 'Ajustes', path: '/ajustes-estoque', icon: 'pi-sliders-h' },
  ] },
  { label: 'Financeiro', items: [{ label: 'Contas a receber', path: '/contas-receber', icon: 'pi-wallet' }] },
  { label: 'Análises', items: [{ label: 'Relatórios', path: '/relatorios', icon: 'pi-chart-bar' }] },
];
export const modules = navigation.flatMap((group) => group.items);

export const sectorNavigation = [
  { label: 'Contexto setorial', items: [{ label: 'Meu setor', path: '/sessao', icon: 'pi-building' }] },
];
export const operationalNavigation = [
  { label: 'Operação', items: [{ label: 'Painel operacional', path: '/operacao', icon: 'pi-play-circle' }] },
];
const catalogs = { ADMINISTRADOR: [...navigation, ...operationalNavigation], ENCARREGADO: [...operationalNavigation, ...sectorNavigation] };
export function navigationFor(user) { return catalogs[user?.tipo] ?? []; }
export const pageCatalog = [...modules, ...operationalNavigation.flatMap((group) => group.items), ...sectorNavigation.flatMap((group) => group.items)];
