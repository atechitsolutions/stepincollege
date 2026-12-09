import React, { useState } from 'react';
import { ArrowRight, ArrowUpRight, Building2, CalendarDays, Megaphone, X } from 'lucide-react';
import { brandingCaseStudy } from './brandingData.js';

export function CaseStudyCard() {
  const [open, setOpen] = useState(false);

  return (
    <>

      {open && (
        <div className="brand-modal-backdrop" onMouseDown={(event) => event.target === event.currentTarget && setOpen(false)}>
          <section className="brand-case-modal" role="dialog" aria-modal="true" aria-labelledby="brand-case-title">
            <button type="button" className="brand-modal-close" onClick={() => setOpen(false)} aria-label="Close case study"><X size={18} /></button>
            <span className="brand-kicker">CAMPAIGN SPOTLIGHT · {brandingCaseStudy.duration}</span>
            <h2 id="brand-case-title">{brandingCaseStudy.institution}</h2>
            <p className="brand-case-result">{brandingCaseStudy.result}</p>
            <p>A combined digital campaign and educational fair helped this institution build awareness and connect with prospective students across its admissions journey.</p>
            <div className="brand-case-modal-meta"><b>Campaign</b><span>{brandingCaseStudy.campaign}</span></div>
            <small>{brandingCaseStudy.note} Results are illustrative and not a verified client claim.</small>
            <button className="brand-button brand-button-primary" type="button" onClick={() => setOpen(false)}>Close <ArrowUpRight size={15} /></button>
          </section>
        </div>
      )}
    </>
  );
}
