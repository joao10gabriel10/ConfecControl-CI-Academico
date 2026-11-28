import axios from 'axios';

// Cookies são administrados pelo navegador; não há token de autenticação no JS.
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL?.trim() || 'http://localhost:8081',
  withCredentials: true,
  withXSRFToken: false,
  xsrfCookieName: null,
  timeout: 15000,
  headers: { Accept: 'application/json' },
});
