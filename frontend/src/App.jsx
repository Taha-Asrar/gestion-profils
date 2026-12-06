import { useState } from 'react';
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { AuthProvider, useAuth } from './AuthContext.jsx';
import Login from './pages/Login.jsx';
import Profiles from './pages/Profiles.jsx';
import Rights from './pages/Rights.jsx';
import Users from './pages/Users.jsx';

function ProtectedLayout() {
  const { session, signOut } = useAuth();
  const location = useLocation();
  const [menuOpen, setMenuOpen] = useState(false);
  if (!localStorage.getItem('token')) return <Navigate to="/login" replace state={{ from: location }} />;
  return <div className="app-shell">
    <header className="topbar">
      <Link className="brand" to="/profils"><span className="brand-mark">GP</span><span>Gestion<span className="brand-muted"> des profils</span></span></Link>
      <button className="menu-toggle" onClick={() => setMenuOpen(!menuOpen)} aria-label="Ouvrir la navigation">☰</button>
      <nav className={menuOpen ? 'nav-links open' : 'nav-links'}>
        <Link className={location.pathname.startsWith('/utilisateurs') ? 'active' : ''} to="/utilisateurs">Utilisateurs</Link>
        <Link className={location.pathname.startsWith('/profils') ? 'active' : ''} to="/profils">Profils</Link>
        <Link className={location.pathname.startsWith('/droits') ? 'active' : ''} to="/droits">Droits</Link>
      </nav>
      <div className="account"><div className="avatar">{session?.username?.slice(0, 1).toUpperCase()}</div><span className="account-name">{session?.username}<small>{session?.roles?.[0]?.replace('ROLE_', '')}</small></span><button className="button button-quiet logout" onClick={signOut}>Déconnexion</button></div>
    </header>
    <main className="main-content"><Routes>
      <Route path="/" element={<Navigate to="/profils" replace />} />
      <Route path="/profils" element={<Profiles />} />
      <Route path="/droits" element={<Rights />} />
      <Route path="/utilisateurs" element={<Users />} />
      <Route path="*" element={<Navigate to="/profils" replace />} />
    </Routes></main>
  </div>;
}

function AppRoutes() {
  const { session } = useAuth();
  return <Routes><Route path="/login" element={session && localStorage.getItem('token') ? <Navigate to="/profils" replace /> : <Login />} /><Route path="/*" element={<ProtectedLayout />} /></Routes>;
}

export default function App() { return <AuthProvider><AppRoutes /></AuthProvider>; }
