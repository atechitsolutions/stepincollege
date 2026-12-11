import React, { useEffect, useRef, useState } from 'react';
import { motion, useReducedMotion } from 'framer-motion';
import { ArrowRight, Check, ChevronDown, Sparkles } from 'lucide-react';
import { BrandingCard } from './BrandingCard.jsx';
import { PricingPlans } from './PricingPlans.jsx';
import { SuccessMetrics } from './SuccessMetrics.jsx';
import { CaseStudyCard } from './CaseStudyCard.jsx';
import { BrandingLeadForm } from './BrandingLeadForm.jsx';
import { brandingServices, pricingPlans as defaultPricingPlans, brandingMetrics as defaultBrandingMetrics, brandingCaseStudy as defaultCaseStudy } from './brandingData.js';
import { useCmsCollection } from './cms.js';
import { defaultSiteCopy } from './siteContentData.js';
import './branding.css';

const defaultCaseStudies = [{ ...defaultCaseStudy, title: defaultCaseStudy.institution }];

export function BrandingSection({ api, toast = () => {} }) {
  const [campaignType, setCampaignType] = useState('Online Branding');
  const [stickyVisible, setStickyVisible] = useState(false);
  const reduceMotion = useReducedMotion();
  const sectionRef = useRef(null);
  const services = useCmsCollection(api, 'branding-services', brandingServices);
  const plans = useCmsCollection(api, 'pricing-plans', defaultPricingPlans);
  const metrics = useCmsCollection(api, 'branding-metrics', defaultBrandingMetrics);
  const caseStudies = useCmsCollection(api, 'case-study', defaultCaseStudies);
  const siteCopy = useCmsCollection(api, 'site-copy', defaultSiteCopy);
  const copyRecord = siteCopy.find((item) => item.slug === 'branding-section');
  const copy = copyRecord?.data || copyRecord || {};
  const caseStudy = caseStudies[0]?.data || caseStudies[0] || defaultCaseStudy;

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
          <h2 id="branding-title">{copy.heading}<br /><em>{copy.highlight}</em></h2>
          <p>{copy.description}</p>
        </motion.header>

        <div className="branding-services">
          {services.map((service) => <BrandingCard key={service.id || service.slug} service={service} onChoose={chooseCampaign} />)}
        </div>

        <section className="brand-pricing-section" aria-label="Branding plans and pricing">
          <PricingPlans plans={plans} onChoose={chooseCampaign} />
        </section>

        <SuccessMetrics metrics={metrics} />

        <section className="brand-case-section">
          <div className="brand-subsection-heading">
            <div><span className="brand-kicker">RESULTS THAT MATTER</span><h3>Built for education. Focused on outcomes.</h3></div>
            <span className="brand-case-caption"><Check size={13} />Campaigns tailored to each institution</span>
          </div>
          <CaseStudyCard caseStudy={caseStudy} />
        </section>

        <BrandingLeadForm campaignType={campaignType} setCampaignType={setCampaignType} toast={toast} />
      </div>
      {stickyVisible && <a className="brand-sticky-cta" href="#brand-consultation">Talk to our team <ArrowRight size={16} /><ChevronDown size={14} /></a>}
    </section>
  );
}
