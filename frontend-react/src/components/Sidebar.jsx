import { NavLink } from 'react-router-dom';
import { navigationFor } from '../routes/navigation';
import { useAuth } from '../auth/useAuth';

export default function Sidebar({ onNavigate }) {
  const { user } = useAuth();
  return <>
    <div className="brand"><span className="brand-mark" aria-hidden="true">C</span><div>Confec<span>Control</span><small>GESTÃO DE CONFECÇÃO</small></div></div>
    <nav aria-label="Navegação principal">
      {navigationFor(user).map((group) => <section className="nav-group" key={group.label}>
        <h2>{group.label}</h2>
        {group.items.map((item) => <NavLink key={item.path} to={item.path} onClick={onNavigate} className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
          <i className={`pi ${item.icon}`} aria-hidden="true" /><span>{item.label}</span>
        </NavLink>)}
      </section>)}
    </nav>
    <div className="sidebar-footer">Da matéria-prima ao produto final.</div>
  </>;
}
