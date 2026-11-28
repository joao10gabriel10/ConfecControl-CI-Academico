import { Button } from 'primereact/button';
import { useAuth } from '../auth/useAuth';
import { useLogoutAction } from './LogoutProvider';

export default function Header({ onMenu, menuOpen, currentPage }) {
  const { user } = useAuth();
  const { signOut, pending } = useLogoutAction();
  const administrator = user.tipo === 'ADMINISTRADOR';
  return <header className="app-header">
    <div className="header-context">
      <Button className="menu-button" icon="pi pi-bars" text aria-label="Abrir navegação" aria-expanded={menuOpen} aria-controls="mobile-navigation" onClick={onMenu} />
      <span className="header-product">{administrator ? 'Área de gestão' : 'Área do setor'}</span><i className="pi pi-angle-right" aria-hidden="true" /><span>{currentPage}</span>
    </div>
    <div className="header-account">
      <div className="header-identity"><strong>{user.nome}</strong>
        <span>{administrator ? 'Administrador' : 'Encarregado'} · {user.alcance === 'GLOBAL' ? 'Acesso global' : 'Acesso setorial'}</span>
        {!administrator && <span className="header-sector">{user.setor?.nome}</span>}
      </div>
      <Button label="Sair" icon="pi pi-sign-out" text loading={pending} disabled={pending} onClick={signOut} />
    </div>
  </header>;
}
