const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');
const CHAVE_TOKEN = 'javastudio.token';
const MENSAGEM_SEM_CONEXAO = 'Não foi possível conectar ao servidor. Verifique se o backend está rodando.';

let aoExpirarSessao = () => {};

export function obterToken() {
  return localStorage.getItem(CHAVE_TOKEN);
}

export function salvarToken(token) {
  localStorage.setItem(CHAVE_TOKEN, token);
}

export function limparToken() {
  localStorage.removeItem(CHAVE_TOKEN);
}

export function definirAoExpirarSessao(callback) {
  aoExpirarSessao = callback;
}

async function enviar(caminho, { metodo = 'GET', corpo } = {}) {
  const token = obterToken();
  const cabecalhos = {};
  if (token) cabecalhos.Authorization = `Bearer ${token}`;
  if (corpo !== undefined) cabecalhos['Content-Type'] = 'application/json';

  let resposta;
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      method: metodo,
      headers: cabecalhos,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    });
  } catch {
    throw new Error(MENSAGEM_SEM_CONEXAO);
  }

  if (resposta.status === 401 && token) {
    limparToken();
    aoExpirarSessao();
  }
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => ({}));
    throw new Error(erro.erro || `Erro ${resposta.status} ao falar com o servidor.`);
  }
  return resposta;
}

export async function requisitar(caminho, opcoes) {
  const resposta = await enviar(caminho, opcoes);
  return resposta.status === 204 ? null : resposta.json();
}

export async function baixarArquivo(caminho, nomeArquivo) {
  const resposta = await enviar(caminho);
  const endereco = URL.createObjectURL(await resposta.blob());
  const link = document.createElement('a');
  link.href = endereco;
  link.download = nomeArquivo;
  link.click();
  URL.revokeObjectURL(endereco);
}
