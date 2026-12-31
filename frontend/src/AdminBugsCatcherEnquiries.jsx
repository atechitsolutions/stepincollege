import React, { useEffect, useState } from 'react';
import { apiRequest } from './cms.js';

export function AdminBugsCatcherEnquiries({ api }) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    apiRequest(`${api}/admin/bugs-catcher-enquiries`)
      .then((rows) => { if (active) setItems(rows); })
      .catch((cause) => { if (active) setError(cause.status === 401 ? 'Sign in with an administrator account to view these enquiries.' : cause.status === 403 ? 'This account does not have administrator access.' : cause.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [api]);

  if (loading) return <p className="cms-empty" role="status">Loading Bugs Catcher enquiries…</p>;
  if (error) return <p className="cms-error" role="alert">{error}</p>;
  if (!items.length) return <p className="cms-empty">No Bugs Catcher enquiries yet.</p>;
  return <div className="admin-list cms-record-list">{items.map((item) => <article className="cms-record bugs-admin-record" key={item.id}>
    <div className="cms-record-details"><b>{item.collegeName} · {item.contactPersonName}</b><span>{item.officialEmail} · {item.phoneNumber}</span>{item.message && <p>{item.message}</p>}<small>{item.status} · {new Date(item.createdAt).toLocaleString()}</small></div>
  </article>)}</div>;
}
