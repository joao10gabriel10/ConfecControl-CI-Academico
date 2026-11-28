import { modules } from '../routes/navigation';

export function entryFor(user) {
  return user?.tipo === 'ADMINISTRADOR' ? '/dashboard' : '/operacao';
}

export function loginDestination(user, previous) {
  // Lista de caminhos internos e detalhe com ID positivo; nenhum host ou caminho codificado.
  const allowed = user?.tipo === 'ADMINISTRADOR'
    ? [...modules.map((module) => module.path), '/operacao'] : ['/sessao', '/operacao'];
  const operationalRole = ['ADMINISTRADOR', 'ENCARREGADO'].includes(user?.tipo);
  return typeof previous === 'string' && (allowed.includes(previous)
    || operationalRole && /^\/operacao\/etapas\/[1-9]\d*$/.test(previous)) ? previous : entryFor(user);
}
