export default function EmptyState({ icon = 'pi-inbox', title, description }) {
  return <div className="empty-state"><span className="empty-icon"><i className={`pi ${icon}`} aria-hidden="true" /></span><h3>{title}</h3><p>{description}</p></div>;
}
