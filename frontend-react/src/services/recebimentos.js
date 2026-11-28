import { api } from './api';
import { csrfHeaders } from './csrf';
export async function listarRecebimentos({signal} = {}) { return (await api.get('/contas-receber/recebimentos',{signal})).data; }
export async function registrarRecebimento(id,payload,chave) { return (await api.post(`/contas-receber/${id}/recebimentos`,payload,{headers:{...await csrfHeaders('POST'),'Idempotency-Key':chave}})).data; }
