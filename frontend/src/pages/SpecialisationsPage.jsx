import { useEffect, useState } from 'react';
import { addCourseToSpecialisation, createSpecialisation, deleteSpecialisation, getAvailableCourses, removeCourseFromSpecialisation, updateSpecialisation } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { useSpecialisations } from '../hooks/useSpecialisations.js';
import { CourseList } from '../components/CourseList.jsx';
import { SpecialisationForm } from '../components/SpecialisationForm.jsx';
import { SpecialisationList } from '../components/SpecialisationList.jsx';

export function SpecialisationsPage({ user }) {
  const { signOut } = useAuth();
  const { specialisations, loading, error, reload } = useSpecialisations(user.token);
  const [selectedId, setSelectedId] = useState(null);
  const [formMode, setFormMode] = useState(null);
  const [actionError, setActionError] = useState('');
  const [notice, setNotice] = useState('');
  const [availableCourses, setAvailableCourses] = useState([]);
  const [courseBusy, setCourseBusy] = useState(false);
  const isAdmin = user.role === 'ADMIN';
  const selected = specialisations.find((item) => item.id === selectedId) ?? null;

  useEffect(() => {
    let active = true;
    if (!selectedId || !isAdmin) { setAvailableCourses([]); return () => { active = false; }; }
    getAvailableCourses(user.token, selectedId).then((items) => { if (active) setAvailableCourses(items); })
      .catch((requestError) => { if (active) setActionError(requestError.message); });
    return () => { active = false; };
  }, [selectedId, isAdmin, user.token]);

  async function changeCourse(courseId, action) {
    if (!selected) return;
    setCourseBusy(true);
    setActionError('');
    setNotice('');
    try {
      if (action === 'add') await addCourseToSpecialisation(user.token, selected.id, courseId);
      else await removeCourseFromSpecialisation(user.token, selected.id, courseId);
      await reload();
      setAvailableCourses(await getAvailableCourses(user.token, selected.id));
      setNotice(action === 'add' ? 'Course added to the specialisation.' : 'Course removed from the specialisation.');
    } catch (requestError) {
      setActionError(requestError.message);
    } finally {
      setCourseBusy(false);
    }
  }

  async function saveSpecialisation(form) {
    setActionError('');
    try {
      const saved = formMode === 'create'
        ? await createSpecialisation(user.token, form)
        : await updateSpecialisation(user.token, selected.id, form);
      setSelectedId(saved.id);
      setFormMode(null);
      setNotice(formMode === 'create' ? 'Specialisation created.' : 'Specialisation changes saved.');
      await reload();
    } catch (requestError) {
      setActionError(requestError.message);
    }
  }

  async function removeSelected() {
    if (!selected || !window.confirm(`Delete ${selected.name}?`)) return;
    setActionError('');
    setNotice('');
    try {
      await deleteSpecialisation(user.token, selected.id);
      setSelectedId(null);
      setNotice('Specialisation deleted.');
      await reload();
    } catch (requestError) {
      setActionError(requestError.message);
    }
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand sidebar-brand" href="#top"><span className="brand-mark">A</span> ACADEMIC ERP</a>
        <div className="side-label">ACADEMIC MANAGEMENT</div>
        <div className="nav-item active"><span className="nav-icon">◈</span> Specialisations</div>
        <div className="sidebar-bottom">
          <div className="user-chip"><span className="avatar">{user.name?.[0] ?? 'A'}</span><span><b>{user.name}</b><small>{isAdmin ? 'Administrator' : 'Normal user'}</small></span></div>
          <button className="sign-out" onClick={signOut}>Sign out <span>↗</span></button>
        </div>
      </aside>

      <main className="main-content" id="top">
        <header className="page-header">
          <div><div className="eyebrow">COURSE CATALOGUE</div><h1>Specialisations</h1><p>Manage academic specialisations and explore their registered courses.</p></div>
          {isAdmin && <button className="primary-button add-button" onClick={() => { setFormMode('create'); setActionError(''); setNotice(''); }}>+ Add specialisation</button>}
        </header>

        <div className="page-meta"><span><i className="status-dot" /> {loading ? 'Updating catalogue' : `${specialisations.length} specialisation${specialisations.length === 1 ? '' : 's'}`}</span><span>COURSE MANAGEMENT <b>/</b> SPECIALISATIONS</span></div>
        {error && <div className="alert" role="alert">{error}</div>}
        {actionError && <div className="alert" role="alert">{actionError}</div>}
        {notice && <div className="notice" role="status">{notice}</div>}

        <div className="workspace">
          <SpecialisationList
            items={specialisations}
            selectedId={selected?.id}
            loading={loading}
            onSelect={(item) => { setSelectedId(item.id); setFormMode(null); setActionError(''); setNotice(''); }}
          />

          <section className="detail-panel">
            {formMode ? (
              <SpecialisationForm
                key={formMode === 'edit' ? selected?.id : 'new'}
                initialValue={formMode === 'edit' ? selected : null}
                onSave={saveSpecialisation}
                onCancel={() => { setFormMode(null); setActionError(''); }}
              />
            ) : selected ? (
              <>
                <div className="detail-heading">
                  <div><span className="code-pill">{selected.code}</span><h2>{selected.name}</h2><p>{selected.description || 'No description has been added.'}</p></div>
                  {isAdmin && <div className="detail-actions"><button className="secondary-button" onClick={() => { setFormMode('edit'); setActionError(''); setNotice(''); }}>Edit</button><button className="danger-button" onClick={removeSelected}>Delete</button></div>}
                </div>
                <div className="stat-row">
                  <div><span>PROGRAM YEAR</span><b>{selected.year}</b></div>
                  <div><span>CREDITS REQUIRED</span><b>{selected.creditsRequired}</b></div>
                  <div><span>REGISTERED COURSES</span><b>{selected.courses.length}</b></div>
                </div>
                <CourseList courses={selected.courses} isAdmin={isAdmin} availableCourses={availableCourses} busy={courseBusy}
                  onAddCourse={(courseId) => changeCourse(courseId, 'add')}
                  onRemoveCourse={(courseId) => changeCourse(courseId, 'remove')} />
              </>
            ) : (
              <div className="empty-detail"><div className="empty-symbol">◈</div><h2>Select a specialisation</h2><p>Choose an entry from the catalogue to view its details and registered courses.</p></div>
            )}
          </section>
        </div>
        <footer className="footer">ACADEMIC ERP <span>•</span> COURSE MANAGEMENT <span className="footer-right">USE CASE 2.1</span></footer>
      </main>
    </div>
  );
}
