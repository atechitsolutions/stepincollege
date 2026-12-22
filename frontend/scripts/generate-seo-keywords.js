import { readFileSync, mkdirSync, writeFileSync } from 'node:fs';
const root = new URL('../src/data/', import.meta.url);
const colleges = JSON.parse(readFileSync(new URL('colleges.json', root), 'utf8'));
const eligibility = JSON.parse(readFileSync(new URL('collegeCourseEligibility.json', root), 'utf8'));
const courses = [...new Set(eligibility.map(row => row.Course).filter(Boolean))];
const cities = [...new Set(colleges.map(row => row.city).filter(Boolean))].slice(0, 35);
const states = [...new Set(colleges.map(row => row.state).filter(Boolean))];
const candidates = new Map();
function add(keyword, intent, local) { const k=keyword.trim().replace(/\s+/g,' '); if(k&&!candidates.has(k.toLowerCase())) candidates.set(k.toLowerCase(),{keyword:k,intent,local_relevance:local?5:1,conversion_score:intent==='Transactional'?5:intent==='Commercial'?4:intent==='Local'?5:2}); }
for(const course of courses){
  for(const city of cities){add(`${course} colleges in ${city}`,'Local',true);add(`${course} admission in ${city}`,'Transactional',true);add(`${course} fees in ${city}`,'Commercial',true);add(`best ${course} colleges in ${city}`,'Commercial',true);}
  for(const state of states){add(`${course} colleges in ${state}`,'Commercial',state==='Rajasthan');add(`${course} admission 2027 ${state}`,'Transactional',state==='Rajasthan');add(`${course} eligibility in ${state}`,'Informational',state==='Rajasthan');}
  for(const suffix of ['admission 2027','eligibility after 12th','fees and admission','scholarships','cutoff and entrance exams','direct admission','best colleges after 12th','CUET colleges']) add(`${course} ${suffix}`,/admission|direct/.test(suffix)?'Transactional':'Informational',false);
}
for(const city of cities) for(const phrase of ['college admission consultant','admission guidance','college counselling','college admission help','best colleges after 12th']) add(`${phrase} in ${city}`,'Local',city==='Jaipur');
for(const phrase of ['how to choose a college after class 12','which course should I choose after 12th','how college admission eligibility works','how to compare colleges and courses','what documents are needed for college admission','how to apply for college admission in India','how to find colleges accepting CUET','how to get admission counselling in Jaipur','how to compare college fees and scholarships','how to shortlist colleges based on marks']) add(phrase,'Informational',false);
const rows=[...candidates.values()];
const csv=(values)=>values.map(v=>`"${String(v??'').replaceAll('"','""')}"`).join(',');
const dir=new URL('../../seo/',import.meta.url);mkdirSync(dir,{recursive:true});
writeFileSync(new URL('keywords.csv',dir),[csv(['keyword','intent','volume','difficulty','conversion_score','local_relevance','page_fit']),...rows.map(r=>csv([r.keyword,r.intent,'unverified','unverified',r.conversion_score,r.local_relevance,'homepage sections / existing content']))].join('\n')+'\n');
const clusters=[
 ['college search in India','Local','/#explore','College directory',courses.filter(x=>x.includes('B.Tech')||x==='BBA'||x==='BCA').slice(0,4).map(x=>`${x} colleges in Jaipur`) ,3],
 ['courses after 12th','Informational','/#professional-paths','Course and pathway guidance',['best courses after 12th','B.Tech eligibility after 12th','BBA eligibility after 12th','BCA colleges in Jaipur'],3],
 ['college admission guidance in Jaipur','Transactional','/#experts','Counselling lead',['college admission consultant in Jaipur','college admission help in Jaipur','admission guidance in Jaipur','how to get admission counselling in Jaipur'],1],
 ['college admission news and updates','Informational','/#news','News articles',['CUET colleges','college admission documents','college admission 2027','college scholarships after 12th'],2],
 ['find eligible colleges by marks','Transactional','/#college-match','College Match',['B.Tech admission 2027 Rajasthan','BBA colleges in Jaipur','CUET colleges in Rajasthan','college admission eligibility after 12th'],1],
];
writeFileSync(new URL('keyword-map.csv',dir),[csv(['keyword','secondary_keywords','intent','volume','difficulty','conversion_score','priority','target_url','page_type']),...clusters.map(([p,i,u,t,s,priority])=>csv([p,s.join(' | '),i,'unverified','unverified',i==='Transactional'?5:3,priority,u,t]))].join('\n')+'\n');
console.log(`Generated ${rows.length} candidates and ${clusters.length} page clusters.`);
