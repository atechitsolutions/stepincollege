import React, { useEffect, useRef, useState } from 'react';
import { motion, useReducedMotion } from 'framer-motion';
import { ArrowRight, Check, ChevronDown, Sparkles } from 'lucide-react';
import { BrandingCard } from './BrandingCard.jsx';
import { PricingPlans } from './PricingPlans.jsx';
import { SuccessMetrics } from './SuccessMetrics.jsx';
import { CaseStudyCard } from './CaseStudyCard.jsx';
import { BrandingLeadForm } from './BrandingLeadForm.jsx';
import { brandingServices } from './brandingData.js';
import './branding.css';

export function BrandingSection({ toast = () => {} }) {
  const [campaignType, setCampaignType] = useState('Online Branding');
  const [stickyVisible, setStickyVisible] = useState(false);
  const reduceMotion = useReducedMotion();
  const sectionRef = useRef(null);

  useEffect(() => {
    const section = sectionRef.current;
    if (!section) return undefined;
    const observer = new IntersectionObserver(([entry]) => setStickyVisible(entry.isIntersecting), { rootMargin: '-10% 0px -10% 0px' });
    observer.observe(section);
    return () => observer.disconnect();
  }, []);

  function chooseCampaign(campaign) {
    setCampaignType(campaign);
    document.getElementById('brand-consultation')?.scrollIntoView({
      behavior: reduceMotion ? 'auto' : 'smooth',
      block: 'center',
    });
  }

  return (
    <section className="branding-section" id="institutions" aria-labelledby="branding-title" ref={sectionRef}>
      <div className="branding-shell">
        <motion.header
          className="branding-heading"
          initial={reduceMotion ? false : { opacity: 0, y: 16 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: reduceMotion ? 0 : 0.4 }}
        >
          <span className="brand-badge"><Sparkles size={13} />FOR INSTITUTIONS</span>
          <h2 id="branding-title">Grow Your Institution<br /><em>Beyond Campus</em></h2>
          <p>Reach thousands of students actively searching for colleges, admissions, scholarships, and career opportunities every month.</p>
        </motion.header>

        <div className="branding-services">
          {brandingServices.map((service) => <BrandingCard key={service.id} service={service} onChoose={chooseCampaign} />)}
        </div>

        <section className="brand-pricing-section" aria-label="Branding plans and pricing">
          <PricingPlans onChoose={chooseCampaign} />
        </section>

        <SuccessMetrics />

        <section className="brand-case-section">
          <div className="brand-subsection-heading">
            <div><span className="brand-kicker">RESULTS THAT MATTER</span><h3>Built for education. Focused on outcomes.</h3></div>
            <span className="brand-case-caption"><Check size={13} />Campaigns tailored to each institution</span>
          </div>
          <CaseStudyCard />
        </section>

        <BrandingLeadForm campaignType={campaignType} setCampaignType={setCampaignType} toast={toast} />
      </div>
      {stickyVisible && <a className="brand-sticky-cta" href="#brand-consultation">Talk to our team <ArrowRight size={16} /><ChevronDown size={14} /></a>}
    </section>
  );
}
