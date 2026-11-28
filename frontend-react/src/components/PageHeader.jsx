export default function PageHeader({ title, description, eyebrow = 'CONFEC CONTROL' }) {
  return <div className="page-header"><span className="eyebrow">{eyebrow}</span><h1>{title}</h1><p>{description}</p></div>;
}
