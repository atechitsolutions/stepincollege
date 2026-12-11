import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { ArrowRight, Check, Sparkles } from 'lucide-react';
import { pricingPlans } from './brandingData.js';

export function PricingPlans({ onChoose, plans = pricingPlans }) {
  const [annual, setAnnual] = useState(false);

  return (
    <div className="brand-pricing">
      <div className="brand-subsection-heading">
        <div><span className="brand-kicker">SIMPLE, FLEXIBLE PLANS</span><h3>Choose your growth plan</h3></div>
        <div className="brand-billing-toggle" role="group" aria-label="Billing period">
          <button type="button" className={!annual ? 'selected' : ''} onClick={() => setAnnual(false)} aria-pressed={!annual}>Monthly</button>
          <button type="button" className={annual ? 'selected' : ''} onClick={() => setAnnual(true)} aria-pressed={annual}>Annual</button>
        </div>
      </div>
      <div className="brand-plan-grid">
        {plans.map((plan) => {
          const price = annual ? plan.annualPrice : plan.monthlyPrice;
          return (
            <motion.article className={`brand-plan-card${plan.featured ? ' brand-plan-featured' : ''}`} key={plan.id} whileHover={{ y: -4 }} transition={{ duration: 0.2 }}>
              {plan.featured && <span className="brand-plan-badge"><Sparkles size={12} /> MOST POPULAR</span>}
              <span className="brand-plan-name">{plan.name}</span>
              <p>{plan.description}</p>
              <div className="brand-plan-price">
                {price === null ? <strong>Custom</strong> : <><strong>₹{price.toLocaleString('en-IN')}</strong><span>/{annual ? 'year' : 'month'}</span></>}
              </div>
              {annual && price !== null && <small className="brand-billing-note">Billed annually</small>}
              <ul>{plan.features.map((feature) => <li key={feature}><Check size={14} />{feature}</li>)}</ul>
              <motion.button type="button" className={`brand-button ${plan.featured ? 'brand-button-primary' : 'brand-button-outline'}`} onClick={() => onChoose(plan.campaign)} whileTap={{ scale: 0.97 }}>
                {plan.action}<ArrowRight size={15} />
              </motion.button>
            </motion.article>
          );
        })}
      </div>
    </div>
  );
}
