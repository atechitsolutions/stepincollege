import React from 'react';

const items=[
 ['How do I find colleges that offer my preferred course?','Search the college directory by course, institution, city, or state. Open a college profile to review its listed courses and entrance information, then confirm current details with the institution.'],
 ['How does College Match work?','Enter your academic marks, stream, entrance examination, course, and preferred location. College Match compares the profile with available course and eligibility information; incomplete requirements are marked for verification.'],
 ['Are admission cutoffs and fees guaranteed to be current?','No. Published college details may be incomplete or change by admission year. Check fees, cutoffs, deadlines, and eligibility on the college’s official website before applying.'],
 ['Can I get help with a college application?','Use the admission help option on a College Match result or submit a guidance request. The team can follow up using the contact details you provide.'],
 ['Does Step In College cover colleges outside Rajasthan?','Yes. The directory includes institutions across India, while the service is rooted in Rajasthan and offers admission guidance for students exploring options nationwide.'],
];
export function SeoFaq(){return <section className="seo-faq" aria-labelledby="seo-faq-title"><div className="eyebrow">STUDENT QUESTIONS</div><h2 id="seo-faq-title">College admission questions, answered</h2>{items.map(([question,answer])=><details key={question}><summary>{question}</summary><p>{answer}</p></details>)}</section>}
export const seoFaqItems=items;
