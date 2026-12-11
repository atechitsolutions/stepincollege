import React, { useEffect, useRef } from 'react';
import { animate, motion, useInView, useMotionValue, useReducedMotion, useTransform } from 'framer-motion';
import { brandingMetrics } from './brandingData.js';

function AnimatedMetric({ metric, reduceMotion }) {
  const ref = useRef(null);
  const inView = useInView(ref, { once: true, amount: 0.5 });
  const value = useMotionValue(0);
  const formatted = useTransform(value, (current) => Math.round(current).toLocaleString('en-IN'));

  useEffect(() => {
    if (!inView) return undefined;
    if (reduceMotion) {
      value.set(metric.value);
      return undefined;
    }
    const controls = animate(value, metric.value, { duration: 1.5, ease: 'easeOut' });
    return () => controls.stop();
  }, [inView, metric.value, reduceMotion, value]);

  return (
    <div className="brand-metric" ref={ref}>
      <div><motion.span>{formatted}</motion.span><span>{metric.suffix}</span></div>
      <p>{metric.label}</p>
    </div>
  );
}

export function SuccessMetrics({ metrics = brandingMetrics }) {
  const reduceMotion = useReducedMotion();
  return (
    <motion.div
      className="brand-metrics"
      initial={reduceMotion ? false : { opacity: 0, y: 16 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, amount: 0.25 }}
      transition={{ duration: reduceMotion ? 0 : 0.35 }}
      aria-label="Institution branding results"
    >
      {metrics.map((metric) => <AnimatedMetric key={metric.id || metric.label} metric={metric} reduceMotion={reduceMotion} />)}
    </motion.div>
  );
}
