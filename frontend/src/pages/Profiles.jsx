import { useCallback, useEffect, useState } from 'react';
import { api } from '../apiClient.js';
import { useAuth } from '../AuthContext.jsx';

const empty = { nom: '', description: '' };
export default function Profiles() {
  const { isAdmin } = useAuth();
  const [profiles, setProfiles] = useState([]); const [rights, setRights] = useState([]);
  const [form, setForm] = useState(empty); const [editing, setEditing] = useState(null); const [assigning, setAssigning] = useState(null);
  const [selected, setSelected] = useState([]); const [error, setError] = useState(''); const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true); setError('');
    try { const [p, d] = await Promise.all([api('/api/profils'), api('/api/droits')]); setProfiles(p); setRights(d); }
    catch (e) { setError(e.message); } finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);
  const resetForm = () => { setForm(empty); setEditing(null); };
  const save = async e => {
    e.preventDefault(); setError('');
    try { await api(editing ? `/api/profils/${editing}` : '/api/profils', { method: editing ? 'PUT' : 'POST', body: JSON.stringify(form) }); resetForm(); await load(); }
    catch (err) { setError(err.message); }
  };
  const edit = profile => { setEditing(profile.id); setForm({ nom: profile.nom, description: profile.description || '' }); window.scrollTo({ top: 0, behavior: 'smooth' }); };
  const remove = async profile => { if (!window.confirm(`Supprimer le profil « ${profile.nom} » ?`)) return; try { await api(`/api/profils/${profile.id}`, { method: 'DELETE' }); await load(); } catch (e) { setError(e.message); } };
  const openAssign = profile => { setAssigning(profile); setSelected((profile.droits || []).map(d => d.id)); };
  const saveRights = async () => { try { await api(`/api/profils/${assigning.id}/droits`, { method: 'PUT', body: JSON.stringify({ droitIds: selected }) }); setAssigning(null); await load(); } catch (e) { setError(e.message); } };
  return <>
    <div className="page-heading"><div><span className="eyebrow">ACCÈS & PERMISSIONS</span><h1>Profils</h1><p>Organisez les droits par rôle pour simplifier la gestion des accès.</p></div><div className="heading-stat"><span>{profiles.length}</span><small>profils configurés</small></div></div>
    {error && <div className="alert error">{error}<button onClick={() => setError('')}>×</button></div>}
    {isAdmin && <section className="card form-card"><div className="card-heading"><div><span className="section-icon violet">✦</span><div><h2>{editing ? 'Modifier le profil' : 'Nouveau profil'}</h2><p>Définissez un nom et une description.</p></div></div>{editing && <button className="button button-quiet" onClick={resetForm}>Annuler</button>}</div>
      <form className="inline-form" onSubmit={save}><label>Nom du profil<input value={form.nom} onChange={e => setForm({ ...form, nom: e.target.value })} placeholder="ex. GESTIONNAIRE" required /></label><label className="wide-field">Description<input value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="À quoi sert ce profil ?" /></label><button className="button button-primary">{editing ? 'Enregistrer' : '+ Créer le profil'}</button></form></section>}
    <section className="card table-card"><div className="card-heading"><div><div><h2>Tous les profils</h2><p>Les droits accordés apparaissent sous chaque profil.</p></div></div><button className="button button-outline" onClick={load}>↻ <span className="refresh-label">Actualiser</span></button></div>
      {loading ? <div className="empty-state">Chargement des profils…</div> : profiles.length === 0 ? <div className="empty-state">Aucun profil. Créez le premier ci-dessus.</div> : <div className="profile-grid">{profiles.map((profile, i) => <article className="profile-card" key={profile.id}><div className="profile-card-top"><div className={`profile-symbol tone-${i % 4}`}>{profile.nom?.slice(0, 1)}</div><div className="profile-name"><h3>{profile.nom}</h3><p>{profile.description || 'Aucune description'}</p></div><span className="count-pill">{profile.droits?.length || 0} droits</span></div><div className="rights-preview">{profile.droits?.length ? profile.droits.map(d => <span key={d.id} className="badge">{d.code}</span>) : <span className="muted small">Aucun droit attribué</span>}</div>{isAdmin && <div className="card-actions"><button className="button button-outline" onClick={() => openAssign(profile)}>☷ Gérer les droits</button><button className="icon-button" title="Modifier" onClick={() => edit(profile)}>✎</button><button className="icon-button danger-icon" title="Supprimer" onClick={() => remove(profile)}>⌫</button></div>}</article>)}</div>}
    </section>
    {assigning && <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && setAssigning(null)}><section className="modal"><div className="modal-heading"><div><span className="eyebrow">DROITS DU PROFIL</span><h2>{assigning.nom}</h2></div><button className="icon-button" onClick={() => setAssigning(null)}>×</button></div><p className="muted">Cochez les droits à accorder à ce profil.</p><div className="checkbox-list">{rights.map(right => <label className="check-row" key={right.id}><input type="checkbox" checked={selected.includes(right.id)} onChange={e => setSelected(e.target.checked ? [...selected, right.id] : selected.filter(id => id !== right.id))}/><span><b>{right.code}</b><small>{right.libelle}</small></span></label>)}</div>{rights.length === 0 && <div className="empty-state">Aucun droit disponible.</div>}<div className="modal-actions"><button className="button button-quiet" onClick={() => setAssigning(null)}>Annuler</button><button className="button button-primary" onClick={saveRights}>Enregistrer les droits</button></div></section></div>}
  </>;
}
