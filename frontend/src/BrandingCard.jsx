import React from 'react';
import { motion } from 'framer-motion';
import { ArrowRight, Building2, Check, Globe } from 'lucide-react';

const icons = { globe: Globe, building: Building2 };

export function BrandingCard({ service, onChoose }) {
  const Icon = icons[service.icon] || Globe;

  return (
    <motion.article
      className={`brand-service-card brand-service-${service.id}`}
      initial={{ opacity: 0, y: 18 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, amount: 0.2 }}
      whileHover={{ y: -5 }}
      transition={{ duration: 0.28 }}
    >
      <div className="brand-service-top">
        <span className="brand-service-icon"><Icon size={21} /></span>
        <span className="brand-service-eyebrow">{service.eyebrow}</span>
      </div>
      <h3>{service.title}</h3>
      <p className="brand-service-description">{service.description}</p>
      <ul>
        {service.features.map((feature) => (
          <li key={feature}><Check size={15} />{feature}</li>
        ))}
      </ul>
      <motion.button type="button" className="brand-button brand-button-outline" onClick={() => onChoose(service.campaign)} whileTap={{ scale: 0.97 }}>
        {service.action}<ArrowRight size={16} />
      </motion.button>
    </motion.article>
  );
}
