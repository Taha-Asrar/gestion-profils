import { useCallback, useEffect, useState } from 'react';
import { api } from '../apiClient.js';
import { useAuth } from '../AuthContext.jsx';

const blank = { code: '', libelle: '' };
export default function Rights() {
  const { isAdmin } = useAuth(); const [rights, setRights] = useState([]); const [form, setForm] = useState(blank);
  const [editing, setEditing] = useState(null); const [error, setError] = useState(''); const [loading, setLoading] = useState(true);
  const load = useCallback(async () => { setLoading(true); try { setRights(await api('/api/droits')); setError(''); } catch (e) { setError(e.message); } finally { setLoading(false); } }, []);
  useEffect(() => { load(); }, [load]);
  const reset = () => { setForm(blank); setEditing(null); };
  const save = async e => { e.preventDefault(); try { await api(editing ? `/api/droits/${editing}` : '/api/droits', { method: editing ? 'PUT' : 'POST', body: JSON.stringify(form) }); reset(); await load(); } catch (err) { setError(err.message); } };
  const remove = async right => { if (!window.confirm(`Supprimer le droit « ${right.code} » ?`)) return; try { await api(`/api/droits/${right.id}`, { method: 'DELETE' }); await load(); } catch (e) { setError(e.message); } };
  return <>
    <div className="page-heading"><div><span className="eyebrow">CATALOGUE DES AUTORISATIONS</span><h1>Droits</h1><p>Chaque droit décrit une action qui peut être attribuée à un profil.</p></div><div className="heading-stat"><span>{rights.length}</span><small>droits disponibles</small></div></div>
    {error && <div className="alert error">{error}<button onClick={() => setError('')}>×</button></div>}
    {isAdmin && <section className="card form-card"><div className="card-heading"><div><span className="section-icon amber">◇</span><div><h2>{editing ? 'Modifier le droit' : 'Ajouter un droit'}</h2><p>Utilisez un code unique pour chaque autorisation.</p></div></div>{editing && <button className="button button-quiet" onClick={reset}>Annuler</button>}</div><form className="inline-form" onSubmit={save}><label>Code<input value={form.code} onChange={e => setForm({ ...form, code: e.target.value.toUpperCase().replace(/\s/g, '_') })} placeholder="PROFIL_EXPORT" required /></label><label className="wide-field">Libellé<input value={form.libelle} onChange={e => setForm({ ...form, libelle: e.target.value })} placeholder="Exporter les profils" /></label><button className="button button-primary">{editing ? 'Enregistrer' : '+ Ajouter le droit'}</button></form></section>}
    <section className="card table-card"><div className="card-heading"><div><h2>Catalogue des droits</h2><p>Les droits système peuvent être associés depuis la page Profils.</p></div><button className="button button-outline" onClick={load}>↻ <span className="refresh-label">Actualiser</span></button></div>
      {loading ? <div className="empty-state">Chargement des droits…</div> : !rights.length ? <div className="empty-state">Aucun droit disponible.</div> : <div className="data-table-wrap"><table className="data-table"><thead><tr><th>Code</th><th>Libellé</th>{isAdmin && <th className="actions-column">Actions</th>}</tr></thead><tbody>{rights.map(right => <tr key={right.id}><td><span className="badge badge-code">{right.code}</span></td><td>{right.libelle || <span className="muted">—</span>}</td>{isAdmin && <td className="row-actions"><button className="icon-button" onClick={() => { setEditing(right.id); setForm({ code: right.code, libelle: right.libelle || '' }); window.scrollTo({ top: 0, behavior: 'smooth' }); }} title="Modifier">✎</button><button className="icon-button danger-icon" onClick={() => remove(right)} title="Supprimer">⌫</button></td>}</tr>)}</tbody></table></div>}
    </section>
  </>;
}
