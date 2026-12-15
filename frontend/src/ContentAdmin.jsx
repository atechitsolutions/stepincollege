import React, { useEffect, useMemo, useState } from 'react';
import { ImagePlus, Plus, Save, Trash2, Upload, X } from 'lucide-react';
import { apiRequest, canUseLocalFallback, clearLocalContent, hasLocalContent, notifyCmsUpdated, readLocalContent, writeLocalContent } from './cms.js';
import localColleges from './data/colleges.json';

const collegeTemplate = {
  name: '', slug: '', institutionType: 'College', ownership: '', city: '', district: '', state: '',
  address: '', description: '', officialWebsite: '', sourceUrl: '', verificationStatus: 'UNVERIFIED',
  admissionStatus: 'UNKNOWN', collegeCategory: '', placeArea: '', rankNote: '', entranceExam: '',
  mainCourses: '', dataNote: '', campusImageUrl: '', imageSourceUrl: '', deleted: false,
};

function isImageField(name) {
  return /(image(url)?|photo(url)?|avatar(url)?|logo(url)?|banner(url)?|cover(url)?)$/i.test(name)
    && !/alt$/i.test(name);
}

function displayError(error) {
  return error instanceof TypeError ? 'Cannot reach the API. Start the backend with START-WINDOWS.bat and check MySQL.' : error.message;
}

function FormFields({ value, onChange, complexKeys, api, onError }) {
  const [uploading, setUploading] = useState('');
  const entries = Object.entries(value);

  async function uploadImage(field, file) {
    if (!file) return;
    setUploading(field);
    onError('');
    try {
      const body = new FormData();
      body.append('file', file);
      const response = await apiRequest(`${api}/admin/media`, { method: 'POST', body });
      onChange(field, new URL(response.path, api).toString());
    } catch (error) {
      onError(displayError(error));
    } finally {
      setUploading('');
    }
  }

  return (
    <div className="cms-fields">
      {entries.map(([key, fieldValue]) => {
        const label = key.replace(/([A-Z])/g, ' $1').replace(/[_-]/g, ' ').replace(/^./, (letter) => letter.toUpperCase());
        const complex = complexKeys.has(key);
        const inputId = `cms-field-${key}`;
        return (
          <label className={`cms-field${complex ? ' cms-field-wide' : ''}`} key={key} htmlFor={inputId}>
            <span>{label}</span>
            {isImageField(key) ? (
              <>
                <input id={inputId} value={typeof fieldValue === 'string' ? fieldValue : ''} onChange={(event) => onChange(key, event.target.value)} placeholder="Image URL or upload a file" />
                {typeof fieldValue === 'string' && fieldValue && <img className="cms-image-preview" src={fieldValue} alt={`${label} preview`} onError={(event) => { event.currentTarget.hidden = true; }} />}
                <span className="cms-upload-control"><Upload size={14} />{uploading === key ? 'Uploading…' : 'Upload image'}<input type="file" accept="image/jpeg,image/png,image/gif" disabled={Boolean(uploading)} onChange={(event) => uploadImage(key, event.target.files?.[0])} /></span>
              </>
            ) : typeof fieldValue === 'boolean' ? (
              <input id={inputId} type="checkbox" checked={fieldValue} onChange={(event) => onChange(key, event.target.checked)} />
            ) : complex ? (
              <textarea id={inputId} value={typeof fieldValue === 'string' ? fieldValue : JSON.stringify(fieldValue, null, 2)} onChange={(event) => onChange(key, event.target.value)} rows={Math.min(12, Math.max(4, String(fieldValue).split('\n').length))} />
            ) : typeof fieldValue === 'number' ? (
              <input id={inputId} type="number" value={fieldValue} onChange={(event) => onChange(key, event.target.value === '' ? '' : Number(event.target.value))} />
            ) : String(fieldValue ?? '').length > 120 ? (
              <textarea id={inputId} value={fieldValue ?? ''} onChange={(event) => onChange(key, event.target.value)} rows={4} />
            ) : (
              <input id={inputId} value={fieldValue ?? ''} onChange={(event) => onChange(key, event.target.value)} />
            )}
            <button type="button" className="cms-remove-field" aria-label={`Remove ${label}`} onClick={() => onChange(key, undefined)}>Remove field</button>
          </label>
        );
      })}
    </div>
  );
}

export function ContentAdmin({ api, defaults, sections, close }) {
  const [section, setSection] = useState('colleges');
  const [items, setItems] = useState([]);
  const [requests, setRequests] = useState([]);
  const [requestDraft, setRequestDraft] = useState(null);
  const [selected, setSelected] = useState(null);
  const [draft, setDraft] = useState(null);
  const [complexKeys, setComplexKeys] = useState(new Set());
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [newField, setNewField] = useState('');
  const [storageMode, setStorageMode] = useState('mysql');

  function localItems(current) {
    if (current === 'colleges') return readLocalContent('colleges', localColleges);
    if (current === 'faculty') return [];
    return readLocalContent(current, defaults[current] || []);
  }

  function saveLocally(current, rows) {
    writeLocalContent(current, rows);
    setStorageMode('browser');
    setItems(rows);
    setError('API unavailable. Changes are saved in this browser until MySQL is available.');
  }

  const sectionName = useMemo(() => sections.find(([key]) => key === section)?.[1] || section, [section, sections]);

  async function loadSection(current = section) {
    setError('');
    if (current === 'requests') {
      try {
        const [guidance, enquiries] = await Promise.all([
          apiRequest(`${api}/admin/guidance-requests`),
          apiRequest(`${api}/admin/enquiries`),
        ]);
        const rows = [
          ...guidance.map((request) => ({ ...request, type: 'guidance' })),
          ...enquiries.map((request) => ({
            ...request,
            type: 'enquiry',
            name: request.studentName,
            collegeId: request.college.id,
            collegeName: request.college.name,
            interest: `College enquiry · ${request.college.name}`,
          })),
        ].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
        setRequests(rows);
      } catch (loadError) {
        setError(displayError(loadError));
        setRequests([]);
      }
      return;
    }
    const url = current === 'colleges'
      ? `${api}/admin/colleges`
      : current === 'faculty' ? `${api}/admin/faculty` : `${api}/admin/content/${encodeURIComponent(current)}`;
    try {
      const result = await apiRequest(url);
      if (hasLocalContent(current)) {
        setStorageMode('browser');
        setItems(localItems(current));
        setError('Browser-saved changes are active for this section.');
      } else {
        setStorageMode('mysql');
        setItems(result);
      }
    } catch (loadError) {
      if (loadError.status === 401 || loadError.status === 403) {
        setStorageMode('mysql');
        setError(loadError.status === 401 ? 'Sign in with an administrator account to manage MySQL content.' : 'This account does not have administrator access.');
        setItems([]);
      } else {
        setStorageMode('browser');
        setError('API unavailable. Showing browser-saved content.');
        setItems(localItems(current));
      }
      setRequests([]);
    }
  }

  useEffect(() => {
    let active = true;
    apiRequest(`${api}/admin/content/bootstrap`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(defaults),
    }).then(() => {
      if (active) {
        notifyCmsUpdated();
        loadSection('colleges');
      }
    }).catch(() => {
      if (active) {
        loadSection('colleges');
      }
    });
    return () => { active = false; };
  }, [api, defaults]);

  useEffect(() => {
    if (section !== 'colleges') loadSection(section);
    else loadSection('colleges');
  }, [section]);

  function startCreate() {
    if (section === 'colleges') {
      setDraft({ ...collegeTemplate });
      setComplexKeys(new Set());
      setSelected({ creating: true });
      return;
    }
    const seed = defaults[section]?.[0]?.data || {};
    const data = Object.fromEntries(Object.entries(seed).map(([key, value]) => [
      key,
      Array.isArray(value) ? [] : value && typeof value === 'object' ? {} : typeof value === 'boolean' ? false : typeof value === 'number' ? 0 : '',
    ]));
    setDraft({ slug: '', title: '', sortOrder: items.length, published: true, data });
    setComplexKeys(new Set(Object.entries(seed).filter(([, value]) => value !== null && typeof value === 'object').map(([key]) => key)));
    setSelected({ creating: true });
  }

  function startEdit(item) {
    if (section === 'colleges') {
      setDraft({ ...collegeTemplate, ...item, deleted: Boolean(item.deletedAt) });
      setComplexKeys(new Set());
    } else {
      const data = { ...(item.data || {}) };
      setDraft({ slug: item.slug, title: item.title, sortOrder: item.sortOrder, published: item.published, data });
      setComplexKeys(new Set(Object.entries(data).filter(([, value]) => value !== null && typeof value === 'object').map(([key]) => key)));
    }
    setSelected(item);
  }

  function updateField(key, value) {
    if (section === 'colleges') {
      setDraft((current) => {
        const next = { ...current };
        if (value === undefined) delete next[key];
        else next[key] = value;
        return next;
      });
    } else {
      if (value === undefined) {
        setComplexKeys((keys) => {
          const next = new Set(keys);
          next.delete(key);
          return next;
        });
      }
      setDraft((current) => {
        const data = { ...current.data };
        if (value === undefined) delete data[key];
        else data[key] = value;
        return { ...current, data };
      });
    }
  }

  function addField() {
    const key = newField.trim().replace(/\s+/g, '_');
    if (!key || Object.prototype.hasOwnProperty.call(draft.data, key)) return;
    setDraft((current) => ({ ...current, data: { ...current.data, [key]: '' } }));
    setNewField('');
  }

  function parsedDraftData() {
    const data = { ...draft.data };
    for (const key of complexKeys) {
      if (typeof data[key] === 'string') {
        try {
          data[key] = JSON.parse(data[key]);
        } catch {
          throw new Error(`“${key}” must contain valid JSON.`);
        }
      }
    }
    return data;
  }

  async function save(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      if (section === 'colleges') {
        const payload = { ...draft };
        if (!payload.name.trim()) throw new Error('College name is required.');
        if (!payload.slug.trim()) throw new Error('Slug is required.');
        const method = selected.creating ? 'POST' : 'PUT';
        const url = selected.creating ? `${api}/admin/colleges` : `${api}/admin/colleges/${selected.id}`;
        try {
          await apiRequest(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
          clearLocalContent(section);
          setStorageMode('mysql');
        } catch (saveError) {
          if (!canUseLocalFallback(saveError)) throw saveError;
          const rows = localItems(section);
          const saved = selected.creating
            ? [...rows, { ...payload, id: `local-${crypto.randomUUID()}`, createdAt: new Date().toISOString(), updatedAt: new Date().toISOString() }]
            : rows.map((item) => String(item.id) === String(selected.id) ? { ...item, ...payload, updatedAt: new Date().toISOString() } : item);
          saveLocally(section, saved);
        }
      } else {
        const payload = { ...draft, data: parsedDraftData() };
        if (!payload.slug.trim() || !payload.title.trim()) throw new Error('Title and slug are required.');
        const method = selected.creating ? 'POST' : 'PUT';
        const url = selected.creating ? `${api}/admin/content/${section}` : `${api}/admin/content/${section}/${selected.id}`;
        try {
          await apiRequest(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
          clearLocalContent(section);
          setStorageMode('mysql');
        } catch (saveError) {
          if (!canUseLocalFallback(saveError)) throw saveError;
          const rows = localItems(section);
          const saved = selected.creating
            ? [...rows, { ...payload, id: `local-${crypto.randomUUID()}`, createdAt: new Date().toISOString(), updatedAt: new Date().toISOString() }]
            : rows.map((item) => String(item.id) === String(selected.id) ? { ...item, ...payload, updatedAt: new Date().toISOString() } : item);
          saveLocally(section, saved);
        }
      }
      setSelected(null);
      setDraft(null);
      notifyCmsUpdated();
      if (storageMode === 'mysql') await loadSection();
    } catch (saveError) {
      setError(displayError(saveError));
    } finally {
      setBusy(false);
    }
  }

  async function remove(item) {
    const label = section === 'colleges' ? item.name : item.title;
    if (!window.confirm(`Delete “${label}”?`)) return;
    setError('');
    try {
      const url = section === 'colleges'
        ? `${api}/admin/colleges/${item.id}`
        : `${api}/admin/content/${section}/${item.id}`;
      try {
        await apiRequest(url, { method: 'DELETE' });
        clearLocalContent(section);
        notifyCmsUpdated();
        setStorageMode('mysql');
        await loadSection();
      } catch (deleteError) {
        if (!canUseLocalFallback(deleteError)) throw deleteError;
        saveLocally(section, localItems(section).filter((row) => String(row.id) !== String(item.id)));
      }
    } catch (deleteError) {
      setError(displayError(deleteError));
    }
  }

  async function updateRequest(request) {
    setBusy(true);
    setError('');
    try {
      const isEnquiry = request.type === 'enquiry';
      const body = isEnquiry
        ? { collegeId: request.collegeId, studentName: request.name, email: request.email, phone: request.phone, state: request.state, city: request.city, qualification: request.qualification, passingYear: request.passingYear, preferredAdmissionYear: request.preferredAdmissionYear, message: request.message, status: request.status }
        : { name: request.name, email: request.email, phone: request.phone, interest: request.interest, pathway: request.pathway, status: request.status };
      await apiRequest(`${api}/admin/${isEnquiry ? 'enquiries' : 'guidance-requests'}/${request.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      });
      await loadSection('requests');
    } catch (requestError) {
      setError(displayError(requestError));
    } finally {
      setBusy(false);
    }
  }

  async function updateFacultyStatus(item, status) {
    setBusy(true);
    setError('');
    try {
      await apiRequest(`${api}/admin/faculty/${item.id}/status`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status, notes: item.verificationNotes || '' }),
      });
      await loadSection('faculty');
      notifyCmsUpdated();
    } catch (statusError) {
      setError(displayError(statusError));
    } finally { setBusy(false); }
  }

  async function deleteRequest(request) {
    if (!window.confirm(`Delete the guidance request from ${request.name}?`)) return;
    try {
      await apiRequest(`${api}/admin/${request.type === 'enquiry' ? 'enquiries' : 'guidance-requests'}/${request.id}`, { method: 'DELETE' });
      await loadSection('requests');
    } catch (requestError) {
      setError(displayError(requestError));
    }

    function editRequest(request) {
      setRequestDraft(request.type === 'enquiry'
        ? { ...request, studentName: request.name }
        : { ...request });
    }

    async function saveRequest(event) {
      event.preventDefault();
      setBusy(true);
      setError('');
      try {
        const isEnquiry = requestDraft.type === 'enquiry';
        const body = isEnquiry
          ? { collegeId: Number(requestDraft.collegeId), studentName: requestDraft.studentName, email: requestDraft.email, phone: requestDraft.phone, state: requestDraft.state, city: requestDraft.city, qualification: requestDraft.qualification, passingYear: requestDraft.passingYear === '' ? null : Number(requestDraft.passingYear), preferredAdmissionYear: requestDraft.preferredAdmissionYear === '' ? null : Number(requestDraft.preferredAdmissionYear), message: requestDraft.message, status: requestDraft.status }
          : { name: requestDraft.name, email: requestDraft.email, phone: requestDraft.phone, interest: requestDraft.interest, pathway: requestDraft.pathway, status: requestDraft.status };
        await apiRequest(`${api}/admin/${isEnquiry ? 'enquiries' : 'guidance-requests'}/${requestDraft.id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(body),
        });
        setRequestDraft(null);
        await loadSection('requests');
      } catch (saveError) {
        setError(displayError(saveError));
      } finally {
        setBusy(false);
      }
    }
  }

  return (
    <div className="portal-backdrop admin-backdrop" onMouseDown={(event) => event.target === event.currentTarget && close()}>
      <section className="admin-dialog cms-admin-dialog" role="dialog" aria-modal="true" aria-labelledby="cms-admin-title">
        <button type="button" className="portal-close" onClick={close} aria-label="Close admin"><X /></button>
        <div className="eyebrow">LOCAL MYSQL CONTENT WORKSPACE</div>
        <h2 id="cms-admin-title">Manage public content</h2>
        <p className="cms-admin-intro">{storageMode === 'mysql' ? 'Changes are saved to MySQL. Uploaded images are stored in the database.' : 'Local mode: changes are saved in this browser until the API and MySQL are available.'}</p>
        <nav className="admin-tabs cms-tabs" aria-label="Content sections">
          {[['colleges', 'Colleges'], ...sections, ['requests', 'Guidance requests']].map(([key, label]) => (
            <button type="button" className={section === key ? 'selected' : ''} onClick={() => { setSection(key); setSelected(null); setDraft(null); }} key={key}>{label}</button>
          ))}
        </nav>
        {error && <p className="cms-error" role="alert">{error}</p>}

        {section === 'requests' ? (
          <div className="admin-list cms-record-list">
            {requests.map((request) => (
              <article key={request.id} className="cms-record">
                <div className="cms-record-details"><b>{request.name}</b><span>{request.email} · {request.phone}</span><small>{request.interest}{request.pathway ? ` · ${request.pathway}` : ''}</small></div>
                <select aria-label={`Request status for ${request.name}`} value={request.status} disabled={busy} onChange={(event) => updateRequest({ ...request, status: event.target.value })}>
                  {(request.type === 'enquiry' ? ['NEW', 'CONTACTED', 'FOLLOW_UP', 'INTERESTED', 'APPLICATION_STARTED', 'CONVERTED', 'CLOSED', 'REJECTED'] : ['NEW', 'CONTACTED', 'CLOSED']).map((status) => <option value={status} key={status}>{status}</option>)}
                </select>
                <button type="button" onClick={() => editRequest(request)}>Edit</button>
                <button type="button" className="cms-delete-button" onClick={() => deleteRequest(request)} aria-label={`Delete request from ${request.name}`}><Trash2 size={15} /></button>
              </article>
            ))}
            {!requests.length && !error && <p className="cms-empty">No saved guidance requests.</p>}
          </div>
        ) : (
          <>
            <div className="cms-list-heading"><h3>{sectionName}</h3>{section !== 'faculty' && <button type="button" className="button button-blue" onClick={startCreate}><Plus size={15} /> Add item</button>}</div>
            <div className="admin-list cms-record-list">
              {items.map((item) => {
                const title = section === 'colleges' || section === 'faculty' ? item.name : item.title;
                const subtitle = section === 'colleges' ? `${item.city || ''}, ${item.state || ''}${item.deletedAt ? ' · archived' : ''}` : section === 'faculty' ? `${item.institutionName} · ${item.department} · ₹${(item.consultationRatePaise / 100).toFixed(0)}/15m · ${item.verificationStatus}` : `${item.slug}${item.published ? '' : ' · draft'}`;
                return (
                  <article key={item.id} className="cms-record">
                    <div className="cms-record-details"><b>{title}</b><span>{subtitle}</span></div>
                    {section === 'colleges' && item.campusImageUrl && <img className="cms-record-image" src={item.campusImageUrl} alt="" />}
                    {section === 'faculty' ? <>
                      {item.verificationStatus !== 'APPROVED' && <button type="button" disabled={busy} onClick={() => updateFacultyStatus(item, 'APPROVED')}>Approve</button>}
                      {item.verificationStatus === 'PENDING' && <button type="button" disabled={busy} onClick={() => updateFacultyStatus(item, 'UNDER_REVIEW')}>Review</button>}
                      {item.verificationStatus !== 'REJECTED' && <button type="button" disabled={busy} onClick={() => updateFacultyStatus(item, 'REJECTED')}>Reject</button>}
                    </> : <>
                      <button type="button" onClick={() => startEdit(item)}>Edit</button>
                      <button type="button" className="cms-delete-button" onClick={() => remove(item)} aria-label={`Delete ${title}`}><Trash2 size={15} /></button>
                    </>}
                  </article>
                );
              })}
              {!items.length && !error && <p className="cms-empty">No items in this section yet. Add one to publish it.</p>}
            </div>
          </>
        )}

        {requestDraft && section === 'requests' && (
          <form className="cms-editor" onSubmit={saveRequest}>
            <div className="cms-editor-heading"><h3>Edit {requestDraft.type === 'enquiry' ? 'college enquiry' : 'guidance request'}</h3><button type="button" onClick={() => setRequestDraft(null)} aria-label="Close request editor"><X size={17} /></button></div>
            <FormFields
              value={Object.fromEntries(Object.entries(requestDraft).filter(([key]) => !['id', 'type', 'createdAt', 'updatedAt', 'college', 'collegeName', 'interest'].includes(key) || requestDraft.type !== 'enquiry'))}
              onChange={(key, value) => setRequestDraft((current) => ({ ...current, [key]: value }))}
              complexKeys={new Set()}
              api={api}
              onError={setError}
            />
            <div className="cms-editor-actions"><button type="button" className="cms-cancel" onClick={() => setRequestDraft(null)}>Cancel</button><button type="submit" className="button button-blue" disabled={busy}>{busy ? 'Saving…' : 'Save request'}</button></div>
          </form>
        )}

        {selected && draft && section !== 'requests' && (
          <form className="cms-editor" onSubmit={save}>
            <div className="cms-editor-heading"><h3>{selected.creating ? 'Add item' : `Edit ${section === 'colleges' ? 'college' : 'content'}`}</h3><button type="button" onClick={() => { setSelected(null); setDraft(null); }} aria-label="Close editor"><X size={17} /></button></div>
            {section !== 'colleges' && (
              <div className="cms-meta-fields">
                <label>Title<input required maxLength={255} value={draft.title} onChange={(event) => setDraft((current) => ({ ...current, title: event.target.value }))} /></label>
                <label>Slug<input required maxLength={180} value={draft.slug} onChange={(event) => setDraft((current) => ({ ...current, slug: event.target.value.toLowerCase().replace(/[^a-z0-9-]/g, '-') }))} /></label>
                <label>Display order<input type="number" value={draft.sortOrder} onChange={(event) => setDraft((current) => ({ ...current, sortOrder: Number(event.target.value) }))} /></label>
                <label className="cms-publish-toggle"><input type="checkbox" checked={draft.published} onChange={(event) => setDraft((current) => ({ ...current, published: event.target.checked }))} /> Published</label>
              </div>
            )}
            <FormFields value={section === 'colleges' ? draft : draft.data} onChange={updateField} complexKeys={complexKeys} api={api} onError={setError} />
            {section !== 'colleges' && (
              <div className="cms-add-field"><input value={newField} onChange={(event) => setNewField(event.target.value)} placeholder="Add another field" /><button type="button" onClick={addField}><ImagePlus size={14} /> Add field</button></div>
            )}
            <div className="cms-editor-actions"><button type="button" className="cms-cancel" onClick={() => { setSelected(null); setDraft(null); }}>Cancel</button><button type="submit" className="button button-blue" disabled={busy || Boolean(error && error.includes('Uploading'))}>{busy ? 'Saving…' : <><Save size={15} /> Save changes</>}</button></div>
          </form>
        )}
      </section>
    </div>
  );
}
