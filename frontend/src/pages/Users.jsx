import { useCallback, useEffect, useState } from 'react';
import { api, graphql } from '../apiClient.js';
import { useAuth } from '../AuthContext.jsx';

const USERS_QUERY = `query { allUtilisateurs { id username email actif profils { id nom } } }`;
const blank = { username: '', email: '', password: '', actif: true, profilIds: [] };
export default function Users() {
  const { isAdmin } = useAuth(); const [users, setUsers] = useState([]); const [profiles, setProfiles] = useState([]);
  const [form, setForm] = useState(blank); const [editing, setEditing] = useState(null); const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState(''); const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true); setError('');
    try {
      const [data, roleData] = await Promise.all([graphql(USERS_QUERY), api('/api/profils')]);
      setUsers(data.allUtilisateurs || []); setProfiles(roleData || []);
    } catch (e) { setError(e.message); } finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);
  const startEdit = user => { setEditing(user.id); setForm({ username: user.username, email: user.email, password: '', actif: user.actif, profilIds: (user.profils || []).map(p => String(p.id)) }); setShowForm(true); };
  const startCreate = () => { setEditing(null); setForm(blank); setShowForm(true); };
  const closeForm = () => { setShowForm(false); setEditing(null); setForm(blank); };
  const save = async e => {
    e.preventDefault(); setError('');
    const input = { username: form.username, email: form.email, actif: form.actif, profilIds: form.profilIds };
    if (!editing || form.password) input.password = form.password;
    try {
      if (editing) await graphql(`mutation Update($id: ID!, $input: UtilisateurInput!) { updateUtilisateur(id: $id, input: $input) { id } }`, { id: String(editing), input });
      else await graphql(`mutation Create($input: UtilisateurInput!) { createUtilisateur(input: $input) { id } }`, { input });
      closeForm(); await load();
    } catch (err) { setError(err.message); }
  };
  const remove = async user => { if (!window.confirm(`Supprimer l’utilisateur « ${user.username} » ?`)) return; try { await graphql(`mutation Delete($id: ID!) { deleteUtilisateur(id: $id) }`, { id: String(user.id) }); await load(); } catch (e) { setError(e.message); } };
  const toggleActive = async user => { try { await graphql(`mutation Update($id: ID!, $input: UtilisateurInput!) { updateUtilisateur(id: $id, input: $input) { id } }`, { id: String(user.id), input: { username: user.username, email: user.email, actif: !user.actif, profilIds: (user.profils || []).map(p => String(p.id)) } }); await load(); } catch (e) { setError(e.message); } };
  const setProfile = (id, checked) => setForm(f => ({ ...f, profilIds: checked ? [...f.profilIds, String(id)] : f.profilIds.filter(value => value !== String(id)) }));
  return <>
    <div className="page-heading"><div><span className="eyebrow">COMPTES & RÔLES</span><h1>Utilisateurs</h1><p>Gérez les comptes et leurs profils d’accès depuis GraphQL.</p></div><div className="heading-actions"><div className="heading-stat"><span>{users.length}</span><small>comptes</small></div>{isAdmin && <button className="button button-primary" onClick={startCreate}>+ Nouvel utilisateur</button>}</div></div>
    {error && <div className="alert error">{error}<button onClick={() => setError('')}>×</button></div>}
    {showForm && isAdmin && <section className="card form-card"><div className="card-heading"><div><span className="section-icon blue">♙</span><div><h2>{editing ? 'Modifier le compte' : 'Créer un compte'}</h2><p>Les mots de passe sont chiffrés avant leur enregistrement.</p></div></div><button className="button button-quiet" onClick={closeForm}>Annuler</button></div>
      <form onSubmit={save}><div className="inline-form user-form-grid"><label>Nom d’utilisateur<input value={form.username} onChange={e => setForm({ ...form, username: e.target.value })} autoComplete="off" required /></label><label>Adresse e-mail<input type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required /></label><label>{editing ? 'Nouveau mot de passe (facultatif)' : 'Mot de passe'}<input type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} autoComplete="new-password" required={!editing} /></label><label className="checkbox-inline"><input type="checkbox" checked={form.actif} onChange={e => setForm({ ...form, actif: e.target.checked })}/> Compte actif</label></div><div className="profile-picker"><b>Profils attribués</b><div className="picker-options">{profiles.map(profile => <label key={profile.id} className="check-chip"><input type="checkbox" checked={form.profilIds.includes(String(profile.id))} onChange={e => setProfile(profile.id, e.target.checked)}/>{profile.nom}</label>)}</div>{!profiles.length && <small className="muted">Créez d’abord un profil pour pouvoir l’attribuer.</small>}</div><div className="form-footer"><button className="button button-primary">{editing ? 'Enregistrer' : 'Créer l’utilisateur'}</button></div></form>
    </section>}
    <section className="card table-card"><div className="card-heading"><div><h2>Tous les utilisateurs</h2><p>Attributions de profils et état des comptes.</p></div><button className="button button-outline" onClick={load}>↻ <span className="refresh-label">Actualiser</span></button></div>
      {loading ? <div className="empty-state">Chargement des utilisateurs…</div> : !users.length ? <div className="empty-state">Aucun utilisateur trouvé.</div> : <div className="data-table-wrap"><table className="data-table"><thead><tr><th>Utilisateur</th><th>Profils</th><th>État</th>{isAdmin && <th className="actions-column">Actions</th>}</tr></thead><tbody>{users.map(user => <tr key={user.id}><td><div className="user-cell"><span className="avatar table-avatar">{user.username.slice(0, 1).toUpperCase()}</span><span><b>{user.username}</b><small>{user.email}</small></span></div></td><td><div className="rights-preview">{user.profils?.length ? user.profils.map(p => <span className="badge" key={p.id}>{p.nom}</span>) : <span className="muted small">Aucun profil</span>}</div></td><td><span className={user.actif ? 'status status-active' : 'status status-inactive'}><i/> {user.actif ? 'Actif' : 'Inactif'}</span></td>{isAdmin && <td className="row-actions"><button className="icon-button" onClick={() => startEdit(user)} title="Modifier">✎</button><button className="icon-button" onClick={() => toggleActive(user)} title={user.actif ? 'Désactiver' : 'Activer'}>{user.actif ? '◉' : '○'}</button><button className="icon-button danger-icon" onClick={() => remove(user)} title="Supprimer">⌫</button></td>}</tr>)}</tbody></table></div>}
    </section>
  </>;
}
