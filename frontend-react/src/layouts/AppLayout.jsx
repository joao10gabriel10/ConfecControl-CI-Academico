import { useEffect, useRef, useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { Sidebar as Drawer } from 'primereact/sidebar';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { pageCatalog } from '../routes/navigation';

export default function AppLayout() {
  const [menuOpen, setMenuOpen] = useState(false);
  const { pathname } = useLocation();
  const mainRef = useRef(null);
  const currentPage = pageCatalog.find((item) => item.path === pathname)?.label
    ?? (/^\/pedidos\/[1-9]\d*$/.test(pathname) ? 'Detalhes do pedido'
      : pathname.startsWith('/operacao/etapas/') ? 'Detalhes da etapa' : 'Página não encontrada');
  useEffect(() => {
    document.title = `${currentPage} | ConfecControl`;
    mainRef.current?.focus();
    window.scrollTo(0, 0);
  }, [pathname, currentPage]);
  useEffect(() => {
    const desktop = window.matchMedia('(min-width: 1100px)');
    const closeOnDesktop = (event) => { if (event.matches) setMenuOpen(false); };
    desktop.addEventListener('change', closeOnDesktop);
    return () => desktop.removeEventListener('change', closeOnDesktop);
  }, []);
  return <div className="app-layout">
    <a className="skip-link" href="#main-content">Ir para o conteúdo</a>
    <aside className="desktop-sidebar"><Sidebar /></aside>
    <Drawer id="mobile-navigation" visible={menuOpen} onHide={() => setMenuOpen(false)} className="mobile-sidebar" aria-label="Menu de navegação" closeIcon="pi pi-times">
      <Sidebar onNavigate={() => setMenuOpen(false)} />
    </Drawer>
    <div className="app-body">
      <Header currentPage={currentPage} menuOpen={menuOpen} onMenu={() => setMenuOpen(true)} />
      <main id="main-content" ref={mainRef} tabIndex={-1}><Outlet /></main>
      <footer className="app-footer"><span>ConfecControl</span><span>Gestão de produção para confecções</span></footer>
    </div>
  </div>;
}
