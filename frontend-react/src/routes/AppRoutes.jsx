import { Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from '../layouts/AppLayout';
import Dashboard from '../pages/Dashboard';
import ModulePage from '../pages/ModulePage';
import NotFound from '../pages/NotFound';
import { modules } from './navigation';
import RequireAuth from '../auth/RequireAuth';
import RequireRole from '../auth/RequireRole';
import { useAuth } from '../auth/useAuth';
import { entryFor } from '../auth/destinations';
import Login from '../pages/Login';
import AccessDenied from '../pages/AccessDenied';
import SessionContextPage from '../pages/SessionContextPage';
import LogoutProvider from '../components/LogoutProvider';
import Setores from '../pages/Setores';
import Servicos from '../pages/Servicos';
import Funcionarios from '../pages/Funcionarios';
import Usuarios from '../pages/Usuarios';
import Operacao from '../pages/Operacao';
import EtapaOperacional from '../pages/EtapaOperacional';
import Producoes from '../pages/Producoes';
import ProducaoDetalhe from '../pages/ProducaoDetalhe';
import EstoqueProdutos from '../pages/EstoqueProdutos';
import MateriasPrimas from '../pages/MateriasPrimas';
import FichasTecnicas from '../pages/FichasTecnicas';
import FichaTecnicaDetalhe from '../pages/FichaTecnicaDetalhe';
import EstoqueMateriasPrimas from '../pages/EstoqueMateriasPrimas';
import Clientes from '../pages/Clientes';
import Categorias from '../pages/Categorias';
import Produtos from '../pages/Produtos';
import Pedidos from '../pages/Pedidos';
import PedidoDetalhe from '../pages/PedidoDetalhe';
import AjustesEstoque from '../pages/AjustesEstoque';
import ContasReceber from '../pages/ContasReceber';
import Relatorios from '../pages/Relatorios';

function Entry() {
  const { user } = useAuth();
  return <Navigate to={entryFor(user)} replace />;
}

export default function AppRoutes() {
  return (
    <LogoutProvider><Routes>
      <Route path="login" element={<Login />} />
      <Route element={<RequireAuth />}>
        <Route index element={<Entry />} />
        <Route element={<AppLayout />}>
          <Route path="sessao" element={<SessionContextPage />} />
        </Route>
        <Route path="acesso-negado" element={<AccessDenied />} />
        <Route element={<RequireRole roles={['ADMINISTRADOR', 'ENCARREGADO']} />}>
          <Route element={<AppLayout />}>
            <Route path="operacao" element={<Operacao />} />
            <Route path="operacao/etapas/:id" element={<EtapaOperacional />} />
          </Route>
        </Route>
        <Route element={<RequireRole />}>
          <Route element={<AppLayout />}>
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="producoes/:id" element={<ProducaoDetalhe />} />
            <Route path="pedidos/:id" element={<PedidoDetalhe />} />
            <Route path="fichas-tecnicas/:id" element={<FichaTecnicaDetalhe />} />
            {modules.filter((item) => item.path !== '/dashboard').map((item) => (
              <Route key={item.path} path={item.path} element={item.path === '/setores' ? <Setores />
                : item.path === '/clientes' ? <Clientes /> : item.path === '/categorias' ? <Categorias /> : item.path === '/produtos' ? <Produtos /> : item.path === '/pedidos' ? <Pedidos />
                : item.path === '/servicos' ? <Servicos /> : item.path === '/funcionarios' ? <Funcionarios /> : item.path === '/usuarios' ? <Usuarios />
                  : item.path === '/producoes' ? <Producoes /> : item.path === '/estoque-produtos' ? <EstoqueProdutos /> : item.path === '/ajustes-estoque' ? <AjustesEstoque />
                    : item.path === '/etapas' ? <Navigate to="/operacao" replace />
                      : item.path === '/materias-primas' ? <MateriasPrimas /> : item.path === '/fichas-tecnicas' ? <FichasTecnicas />
                        : item.path === '/estoque-materias-primas' ? <EstoqueMateriasPrimas /> : item.path === '/contas-receber' ? <ContasReceber /> : item.path === '/relatorios' ? <Relatorios /> : <ModulePage module={item} />} />
            ))}
          </Route>
        </Route>
        <Route path="*" element={<div className="session-screen"><NotFound /></div>} />
      </Route>
    </Routes></LogoutProvider>
  );
}
