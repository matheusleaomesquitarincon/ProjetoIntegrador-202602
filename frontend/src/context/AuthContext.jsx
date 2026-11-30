import { createContext, useContext, useEffect, useState } from 'react';
import { definirAoExpirarSessao, limparToken, obterToken, requisitar, salvarToken } from '../api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    definirAoExpirarSessao(() => setUser(null));
    if (!obterToken()) {
      setLoading(false);
      return;
    }
    requisitar('/api/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  async function login(email, senha) {
    const { token } = await requisitar('/api/auth/login', { metodo: 'POST', corpo: { email, senha } });
    salvarToken(token);
    setUser(await requisitar('/api/auth/me'));
  }

  async function cadastrar(email, senha, confirmacao) {
    await requisitar('/api/auth/cadastro', { metodo: 'POST', corpo: { email, senha, confirmacao } });
  }

  async function logout() {
    await requisitar('/api/auth/logout', { metodo: 'POST' }).catch(() => {});
    limparToken();
    setUser(null);
  }

  return <AuthContext.Provider value={{ user, loading, login, cadastrar, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
