export function mensagemAdministrativa(error) {
  const status = error.response?.status;
  if (status === 401) return 'Sua sessão precisa ser verificada novamente.';
  if (status === 403) return 'Acesso não permitido ou falha na validação de segurança. A operação não foi repetida.';
  if (status === 404) return 'Registro não encontrado. Atualize os dados antes de continuar.';
  if (status === 400 || status === 409) return error.response.data?.message || 'Confira os campos e as regras da operação.';
  return 'Serviço indisponível. Atualize os dados para conferir o resultado antes de tentar novamente.';
}
