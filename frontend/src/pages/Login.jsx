import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

export default function Login() {
  const { signIn } = useAuth(); const navigate = useNavigate(); const location = useLocation();
  const [username, setUsername] = useState(''); const [password, setPassword] = useState('');
  const [error, setError] = useState(''); const [loading, setLoading] = useState(false);
  if (localStorage.getItem('token')) return <Navigate to="/profils" replace />;
  const submit = async event => {
    event.preventDefault(); setError(''); setLoading(true);
    try { await signIn(username, password); navigate(location.state?.from?.pathname || '/profils', { replace: true }); }
    catch (err) { setError(err.message); } finally { setLoading(false); }
  };
  return <div className="login-page">
    <div className="login-decoration"><div className="orb orb-one"/><div className="orb orb-two"/><div className="login-brand"><span className="brand-mark">GP</span><strong>Gestion des profils</strong></div><div className="login-copy"><span className="eyebrow light">ESPACE D’ADMINISTRATION</span><h1>Les bons accès,<br/>au bon endroit.</h1><p>Gérez vos utilisateurs, profils et droits depuis un espace unique.</p></div><div className="login-footer">Gestion sécurisée des accès · FSTT</div></div>
    <div className="login-panel"><form className="login-form" onSubmit={submit}>
      <div className="mobile-brand"><span className="brand-mark">GP</span><strong>Gestion des profils</strong></div>
      <span className="eyebrow">BON RETOUR</span><h2>Connectez-vous</h2><p className="muted">Saisissez vos identifiants pour accéder à votre espace.</p>
      {error && <div className="alert error">{error}</div>}
      <label>Nom d’utilisateur<input autoFocus autoComplete="username" value={username} onChange={e => setUsername(e.target.value)} placeholder="ex. admin" required /></label>
      <label>Mot de passe<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Votre mot de passe" required /></label>
      <button className="button button-primary full" disabled={loading}>{loading ? 'Connexion…' : 'Se connecter'} <span>→</span></button>
      <p className="login-hint">Comptes de démonstration : <b>admin</b> ou <b>user</b> · mot de passe <b>1234</b></p>
    </form></div>
  </div>;
}
