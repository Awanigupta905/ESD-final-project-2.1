import { useState } from 'react';

const EMPTY_FORM = { code: '', name: '', description: '', year: 1, creditsRequired: 0 };

export function SpecialisationForm({ initialValue, onSave, onCancel }) {
  const [form, setForm] = useState(initialValue ? {
    code: initialValue.code,
    name: initialValue.name,
    description: initialValue.description ?? '',
    year: initialValue.year,
    creditsRequired: initialValue.creditsRequired,
  } : EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  function update(field, value) { setForm((current) => ({ ...current, [field]: value })); }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    await onSave({ ...form, code: form.code.trim().toUpperCase(), name: form.name.trim(), description: form.description.trim() });
    setSaving(false);
  }

  return (
    <form className="specialisation-form" onSubmit={submit}>
      <div className="eyebrow">{initialValue ? 'UPDATE PROGRAM AREA' : 'NEW PROGRAM AREA'}</div>
      <h2>{initialValue ? 'Edit specialisation' : 'Create specialisation'}</h2>
      <p className="muted">Set a unique code and the academic requirements for this area.</p>
      <div className="form-grid">
        <label>Code<input value={form.code} onChange={(event) => update('code', event.target.value)} placeholder="e.g. DS" pattern="[A-Za-z0-9-]{2,20}" maxLength="20" required /></label>
        <label>Name<input value={form.name} onChange={(event) => update('name', event.target.value)} placeholder="e.g. Data Science" minLength="2" maxLength="120" required /></label>
        <label>Program year<select value={form.year} onChange={(event) => update('year', Number(event.target.value))}>{[1, 2, 3, 4, 5, 6, 7, 8].map((year) => <option key={year} value={year}>{year}</option>)}</select></label>
        <label>Credits required<input type="number" min="0" max="200" value={form.creditsRequired} onChange={(event) => update('creditsRequired', Number(event.target.value))} required /></label>
        <label className="full-width">Description<textarea value={form.description} onChange={(event) => update('description', event.target.value)} placeholder="Describe the focus of this specialisation" maxLength="1000" rows="4" /></label>
      </div>
      <div className="form-actions"><button className="secondary-button" type="button" onClick={onCancel}>Cancel</button><button className="primary-button" type="submit" disabled={saving}>{saving ? 'Saving...' : initialValue ? 'Save changes' : 'Create specialisation'}</button></div>
    </form>
  );
}
