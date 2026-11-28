import { api } from './api';
import { csrfHeaders, discardCsrf, getCsrf } from './csrf';

export async function getMe({ signal } = {}) {
  const { data } = await api.get('/me', { signal });
  return data;
}

export async function login(login, senha, { signal } = {}) {
  try {
    const headers = await csrfHeaders('POST');
    await api.post('/login', { login, senha }, {
      signal, headers: { ...headers, 'Content-Type': 'application/json' },
    });
    discardCsrf();
    await getCsrf();
    return await getMe({ signal });
  } catch (error) {
    discardCsrf();
    throw error;
  }
}

export async function logout({ signal } = {}) {
  try {
    const headers = await csrfHeaders('POST');
    await api.post('/logout', undefined, { signal, headers });
    discardCsrf();
  } catch (error) {
    discardCsrf();
    if (error.response?.status !== 401) throw error;
    // 401 também significa que não há sessão autenticada a encerrar.
  }
}
