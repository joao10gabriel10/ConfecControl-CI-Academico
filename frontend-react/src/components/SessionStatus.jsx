import { Button } from 'primereact/button';
import { ProgressSpinner } from 'primereact/progressspinner';

export default function SessionStatus({ error, onRetry }) {
  return <main className="session-screen"><section className="session-card" aria-busy={!error}>
    <span className="session-brand">ConfecControl</span>
    {error ? <><h1>Serviço indisponível</h1>
      <p role="alert">Não foi possível verificar sua sessão. Tente novamente.</p>
      <Button label="Tentar novamente" icon="pi pi-refresh" onClick={onRetry} /></>
      : <><ProgressSpinner style={{ width: '42px', height: '42px' }} />
        <h1 role="status">Verificando sessão</h1><p>Aguarde um instante.</p></>}
  </section></main>;
}
