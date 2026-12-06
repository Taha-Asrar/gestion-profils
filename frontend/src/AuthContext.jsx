import { createContext, useContext, useMemo, useState } from 'react';
import { API_URL_BASE } from './apiClient';

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    try { return JSON.parse(localStorage.getItem('user')) || null; } catch { return null; }
  });
  const signIn = async (username, password) => {
    const response = await fetch(`${API_URL_BASE}/api/auth/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username, password })
    });
    if (!response.ok) throw new Error('Nom d’utilisateur ou mot de passe incorrect.');
    const data = await response.json();
    const next = { username: data.username, roles: data.roles || [] };
    localStorage.setItem('token', data.token); localStorage.setItem('user', JSON.stringify(next)); setSession(next);
  };
  const signOut = () => { localStorage.removeItem('token'); localStorage.removeItem('user'); setSession(null); };
  const value = useMemo(() => ({ session, signIn, signOut, isAdmin: session?.roles?.includes('ROLE_ADMIN') }), [session]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
export const useAuth = () => useContext(AuthContext);
