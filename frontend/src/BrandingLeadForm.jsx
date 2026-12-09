import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { ArrowRight, Check, Send } from 'lucide-react';

const campaignOptions = ['Online Branding', 'Offline Branding', 'Full Branding Package'];

export function BrandingLeadForm({ campaignType, setCampaignType, toast }) {
  const [error, setError] = useState('');
  const [submitted, setSubmitted] = useState(false);

  function submitLead(event) {
    event.preventDefault();
    setError('');
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form).entries());

    try {
      const saved = window.localStorage.getItem('sic.branding.leads');
      const leads = saved ? JSON.parse(saved) : [];
      if (!Array.isArray(leads)) throw new Error('Stored consultation requests are invalid.');
      leads.push({ ...data, submittedAt: new Date().toISOString() });
      window.localStorage.setItem('sic.branding.leads', JSON.stringify(leads));
      setSubmitted(true);
      form.reset();
      setCampaignType('Online Branding');
      toast('Consultation request saved successfully.');
    } catch (saveError) {
      console.error('Unable to save the institution consultation request.', saveError);
      setError('We could not save your request in this browser. Please try again.');
      toast('Your consultation request could not be saved.');
    }
  }

  return (
    <div className="brand-form-layout" id="brand-consultation">
      <div className="brand-form-intro">
        <span className="brand-kicker">LET’S BUILD YOUR NEXT CAMPAIGN</span>
        <h3>Tell us what you’re looking to grow.</h3>
        <p>Share a few details and our institution partnerships team will help shape the right plan.</p>
        <div className="brand-form-proof"><span><Check size={14} />Built for education</span><span><Check size={14} />Flexible campaign options</span></div>
      </div>
      <form className="brand-lead-form" onSubmit={submitLead}>
        <div className="brand-form-grid">
          <label>Institution Name<input name="institutionName" placeholder="e.g. Northstar University" required maxLength={160} /></label>
            <label>Email<input name="email" type="email" placeholder="you@institution.edu" required maxLength={254} /></label>
          <label>Phone Number<input name="phone" type="tel" placeholder="+91 98765 43210" pattern="[+0-9 ()-]{8,20}" required /></label>
          <label>City<input name="city" placeholder="City" required maxLength={100} /></label>
          <label>Institution Type<select name="institutionType" defaultValue="" required><option value="" disabled>Select type</option><option>University</option><option>College</option><option>Institute</option><option>Coaching Center</option><option>EdTech</option></select></label>
          <label>Campaign Type<select name="campaignType" value={campaignType} onChange={(event) => setCampaignType(event.target.value)} required>{campaignOptions.map((option) => <option key={option}>{option}</option>)}</select></label>
           </div>
        {error && <p className="brand-form-error" role="alert">{error}</p>}
        {submitted && <p className="brand-form-success" role="status"><Check size={15} />Your request is saved. We’ll be in touch soon.</p>}
        <motion.button className="brand-button brand-button-primary brand-submit" type="submit" whileTap={{ scale: 0.98 }}>
          Request Consultation <Send size={15} />
        </motion.button>

      </form>
    </div>
  );
}
