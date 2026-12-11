import { brandingCaseStudy, brandingMetrics, brandingServices, pricingPlans } from './brandingData.js';
import { newsArticles, newsCategories, scholarshipUpdates, upcomingUpdates } from './newsData.js';
import { basePaths, sampleFaculty } from './PlatformExperience.jsx';
import { defaultCourseCards, defaultSiteCopy } from './siteContentData.js';

const records = (items) => items.map((item, index) => {
  const { slug, title, sortOrder, published, data, ...fields } = item;
  return {
    slug: slug || item.id || title || String(index + 1),
    title: title || item.name || slug || `Item ${index + 1}`,
    data: data || fields,
    sortOrder: sortOrder ?? index,
    published: published ?? true,
  };
});

export const cmsDefaults = {
  pathways: records(basePaths.map(([title, intro, steps, source], index) => ({
    slug: title.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/(^-|-$)/g, ''),
    title,
    data: { intro, steps, source },
    sortOrder: index,
  }))),
  faculty: records(sampleFaculty.map((item) => ({ ...item, slug: item.id, title: item.name }))),
  experts: records([
    { slug: 'mohit-mangal', title: 'Mohit Mangal', data: { name: 'Mohit Mangal', role: 'Career counsellor', city: 'Ahmedabad', description: 'Career choices, aptitude and post-school pathways.', imageUrl: 'https://iquefoundation.org/images/mohit-mangal-n.jpg', profileUrl: 'https://new.mohitmangal.com/' } },
    { slug: 'anjana-kanwal', title: 'Dr. Anjana Kanwal', data: { name: 'Dr. Anjana Kanwal', role: 'Career counsellor', city: 'Bengaluru', description: 'Career assessments and one-to-one course and career guidance.', imageUrl: 'https://www.edumilestones.com/create_channel/createpage/counsellor_images/trails1.jpg', profileUrl: 'https://trails-careerguidance.in/about/' } },
  ]),
  'course-cards': records(defaultCourseCards.map(([title, description, number, theme, imageUrl], index) => ({
    slug: `course-${number}`,
    title,
    data: { description, number, theme, imageUrl },
    sortOrder: index,
  }))),
  news: records(newsArticles),
  'news-categories': newsCategories.filter((category) => category !== 'All').map((category, index) => ({
    slug: category.toLowerCase().replace(/[^a-z0-9]+/g, '-'),
    title: category,
    data: {},
    sortOrder: index,
    published: true,
  })),
  'upcoming-updates': records(upcomingUpdates),
  'scholarship-updates': records(scholarshipUpdates),
  'branding-services': records(brandingServices),
  'pricing-plans': records(pricingPlans),
  'branding-metrics': records(brandingMetrics.map((item, index) => ({ ...item, id: `metric-${index + 1}` }))),
  'case-study': [{ slug: 'featured-case-study', title: brandingCaseStudy.institution, data: brandingCaseStudy, sortOrder: 0, published: true }],
  'site-copy': records(defaultSiteCopy),
};

export const cmsSections = [
  ['pathways', 'Pathways'],
  ['course-cards', 'Course cards'],
  ['faculty', 'Faculty'],
  ['experts', 'Career expert profiles'],
  ['news', 'News & articles'],
  ['news-categories', 'News categories'],
  ['upcoming-updates', 'Upcoming updates'],
  ['scholarship-updates', 'Scholarships'],
  ['branding-services', 'Branding services'],
  ['pricing-plans', 'Pricing plans'],
  ['branding-metrics', 'Branding metrics'],
  ['case-study', 'Case study'],
  ['site-copy', 'Page text & settings'],
];
