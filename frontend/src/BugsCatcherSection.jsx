import React, { useEffect, useRef, useState } from 'react';
import { Activity, Bug, Database, LockKeyhole, ShieldCheck, X } from 'lucide-react';
import './bugs-catcher.css';

const cards = [
  { icon: ShieldCheck, title: 'Admission Follow-up Tracking', line: 'See which student enquiries are pending, who is handling them and when to follow up.' },
  { icon: Database, title: 'Student Information Protection', line: 'Keep enquiry details in one secure place instead of scattered sheets and personal phones.' },
  { icon: Activity, title: 'Staff Access and Activity Monitoring', line: 'Choose who can view or update records, and review what your team does with them.' },
  { icon: Bug, title: 'Security Issue Reporting', line: 'Report software security issues, assign them for fixing and track their progress.' },
];
const steps = [
  'Review',
  'Configure',
  'Protect',
  'Monitor',
];

export function BugsCatcherSection({ api }) {
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState(null);
  const dialog = useRef(null);
  const opener = useRef(null);

  useEffect(() => {
    if (!open) return undefined;
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const first = dialog.current?.querySelector('input:not([tabindex="-1"])');
    first?.focus();
    const onKeyDown = event => {
      if (event.key === 'Escape') { setOpen(false); return; }
      if (event.key !== 'Tab' || !dialog.current) return;
      const focusable = [...dialog.current.querySelectorAll('button:not([disabled]),input:not([disabled]):not([tabindex="-1"]),textarea:not([disabled]),a[href]')];
      if (!focusable.length) return;
      const firstEl = focusable[0], lastEl = focusable[focusable.length - 1];
      if (event.shiftKey && document.activeElement === firstEl) { event.preventDefault(); lastEl.focus(); }
      else if (!event.shiftKey && document.activeElement === lastEl) { event.preventDefault(); firstEl.focus(); }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => { document.body.style.overflow = previousOverflow; document.removeEventListener('keydown', onKeyDown); opener.current?.focus(); };
  }, [open]);

  function close() { if (!busy) setOpen(false); }
  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    const next = {};
    if (!values.collegeName.trim()) next.collegeName = 'Enter your college name.';
    if (!values.contactPersonName.trim()) next.contactPersonName = 'Enter the contact person’s name.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.officialEmail.trim())) next.officialEmail = 'Enter a valid official email address.';
    if (!/^\+?[0-9][0-9\s().-]{7,30}$/.test(values.phoneNumber.trim())) next.phoneNumber = 'Enter a valid phone number.';
    if (!values.consent) next.consent = 'Please agree before sending your enquiry.';
    setErrors(next); setMessage(null);
    if (Object.keys(next).length) { dialog.current?.querySelector(`[name="${Object.keys(next)[0]}"]`)?.focus(); return; }
    setBusy(true);
    try {
      const response = await fetch(`${api}/bugs-catcher/enquiries`, { method: 'POST', credentials: 'include', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ collegeName: values.collegeName.trim(), contactPersonName: values.contactPersonName.trim(), officialEmail: values.officialEmail.trim(), phoneNumber: values.phoneNumber.trim(), message: values.message.trim(), consent: true, website: values.website }) });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.message || result.detail || result.error || `Enquiry could not be sent (${response.status}).`);
      setMessage({ type: 'success', text: result.message || 'Your enquiry has been received.' });
      form.reset(); setErrors({});
    } catch (error) {
      setMessage({ type: 'error', text: error.message || 'We could not send your enquiry. Please try again.' });
    } finally { setBusy(false); }
  }

  return <section className="bugs-catcher" id="bugs-catcher" aria-labelledby="bugs-catcher-title">
    <div className="bugs-catcher-shell">
      <figure className="bugs-catcher-photo"><img src="https://i.pinimg.com/736x/f6/99/89/f69989d362798d0294e25a31bf58f6e9.jpg" alt="Image provided for the Bugs Catcher college software section." onError={event => { event.currentTarget.onerror = null; event.currentTarget.src = '/campuses/aligarh-muslim-university.jpg'; }}/></figure>
      <div className="bugs-catcher-content">
        <header className="bugs-catcher-heading"><span className="bugs-catcher-kicker"><ShieldCheck size={15}/> COLLEGE ADMISSION LEAD MANAGEMENT SOFTWARE</span><h2 id="bugs-catcher-title">Bugs Catcher</h2><h3>Protect your college leads and student data</h3><p>Bugs Catcher keeps your student enquiry details organised in one place. It lets you control which staff can access student information and review admission activity, helping your college use student data responsibly and protect it from leaks and unauthorised access.</p></header>
        <div className="bugs-catcher-cards">{cards.map(({ icon: Icon, title, line }) => <article className="bugs-catcher-card" key={title}><span className="bugs-catcher-icon"><Icon size={18}/></span><div><h4>{title}</h4><p>{line}</p></div></article>)}</div>
        <div className="bugs-catcher-how"><h4>How it works</h4><div className="bugs-catcher-how-window" aria-label="Review, configure, protect, monitor"><div className="bugs-catcher-how-track">{[0, 1].map(copy => <ol className="bugs-catcher-how-sequence" key={copy} aria-hidden={copy === 1}>{steps.map((step, index) => <li key={step}><span>{String(index + 1).padStart(2, '0')}</span><b>{step}</b>{index < steps.length - 1 && <i aria-hidden="true">→</i>}</li>)}</ol>)}</div></div></div>
        <div className="bugs-catcher-cta"><button type="button" onClick={event => { opener.current = event.currentTarget; setMessage(null); setOpen(true); }}>Contact Us for More Information</button><span>Tell us what your college needs ?</span></div>
      </div>
    </div>
    {open && <div className="bugs-catcher-modal-shade" onMouseDown={event => { if (event.target === event.currentTarget) close(); }}>
      <section className="bugs-catcher-modal" role="dialog" aria-modal="true" aria-labelledby="bugs-catcher-modal-title" ref={dialog}>
        <button className="bugs-catcher-modal-close" type="button" onClick={close} aria-label="Close enquiry form" disabled={busy}><X size={21}/></button>
        <span className="bugs-catcher-kicker">BUGS CATCHER ENQUIRY</span><h2 id="bugs-catcher-modal-title">Tell us about your college</h2><p>Share your contact details and we’ll follow up about your enquiry.</p>
        <form className="bugs-catcher-form" onSubmit={submit} noValidate>
          <label>College Name <span aria-hidden="true">*</span><input name="collegeName" maxLength="240" autoComplete="organization" aria-invalid={Boolean(errors.collegeName)} aria-describedby={errors.collegeName ? 'bugs-college-error' : undefined} required/><small id="bugs-college-error">{errors.collegeName}</small></label>
          <label>Contact Person Name <span aria-hidden="true">*</span><input name="contactPersonName" maxLength="160" autoComplete="name" aria-invalid={Boolean(errors.contactPersonName)} aria-describedby={errors.contactPersonName ? 'bugs-contact-error' : undefined} required/><small id="bugs-contact-error">{errors.contactPersonName}</small></label>
          <label>Official Email <span aria-hidden="true">*</span><input name="officialEmail" type="email" maxLength="254" autoComplete="email" aria-invalid={Boolean(errors.officialEmail)} aria-describedby={errors.officialEmail ? 'bugs-email-error' : undefined} required/><small id="bugs-email-error">{errors.officialEmail}</small></label>
          <label>Phone Number <span aria-hidden="true">*</span><input name="phoneNumber" type="tel" maxLength="32" autoComplete="tel" aria-invalid={Boolean(errors.phoneNumber)} aria-describedby={errors.phoneNumber ? 'bugs-phone-error' : undefined} required/><small id="bugs-phone-error">{errors.phoneNumber}</small></label>
          <label className="bugs-catcher-message">Message / Requirement <textarea name="message" rows="3" maxLength="3000"/></label>
          <label className="bugs-catcher-honeypot" aria-hidden="true">Website<input name="website" tabIndex="-1" autoComplete="off"/></label>
          <label className="bugs-catcher-consent"><input type="checkbox" name="consent" required aria-invalid={Boolean(errors.consent)} aria-describedby={errors.consent ? 'bugs-consent-error' : undefined}/><span>I agree to be contacted about this enquiry</span><small id="bugs-consent-error">{errors.consent}</small></label>
          {message && <p className={`bugs-catcher-form-message is-${message.type}`} role={message.type === 'error' ? 'alert' : 'status'}>{message.text}</p>}
          <button className="bugs-catcher-submit" type="submit" disabled={busy}>{busy ? 'Sending enquiry…' : 'Send enquiry'}</button>
        </form>
      </section>
    </div>}
  </section>;
}
