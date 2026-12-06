const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export async function api(path, options = {}) {
  const token = localStorage.getItem('token');
  const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${API_URL}${path}`, { ...options, headers });
  if (response.status === 401 || response.status === 403) {
    localStorage.removeItem('token'); localStorage.removeItem('user');
    if (window.location.pathname !== '/login') window.location.assign('/login');
  }
  if (!response.ok) {
    let message = `Erreur ${response.status}`;
    try { message = (await response.json()).message || message; } catch { /* response body is not JSON */ }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

export async function graphql(query, variables = {}) {
  const result = await api('/graphql', { method: 'POST', body: JSON.stringify({ query, variables }) });
  if (result.errors?.length) {
    const message = result.errors.map(error => error.message).join(', ');
    if (/access denied|unauthorized|forbidden/i.test(message)) {
      localStorage.removeItem('token'); localStorage.removeItem('user'); window.location.assign('/login');
    }
    throw new Error(message);
  }
  return result.data;
}

export const API_URL_BASE = API_URL;
