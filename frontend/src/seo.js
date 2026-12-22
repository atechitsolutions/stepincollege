import { seoFaqItems } from './SeoFaq.jsx';

const siteUrl = 'https://www.stepincollege.com';
const siteName = 'Step In College';
const homeTitle = 'College Admissions & Courses in India | Step In College';
const homeDescription = 'Explore colleges and courses across India, compare admission options and scholarships, and get personalized guidance. Find your fit with Step In College today.';
const homeImage = `${siteUrl}/campuses/university-of-delhi.jpg`;
const organizationId = `${siteUrl}/#organization`;

function setMeta(attribute, key, content) {
  let element = document.head.querySelector(`meta[${attribute}="${key}"]`);
  if (!element) {
    element = document.createElement('meta');
    element.setAttribute(attribute, key);
    document.head.appendChild(element);
  }
  element.setAttribute('content', content);
}

function removeMeta(attribute, key) {
  document.head.querySelector(`meta[${attribute}="${key}"]`)?.remove();
}

function absoluteUrl(path) {
  return new URL(path, `${siteUrl}/`).toString();
}

export function updatePageMetadata(article = null) {
  const rawTitle = article ? `${article.title} | ${siteName}` : homeTitle;
  const title = rawTitle.length > 60 ? `${rawTitle.slice(0, 57).trimEnd()}…` : rawTitle;
  const rawDescription = article?.summary || homeDescription;
  const description = (rawDescription.length < 140 ? `${rawDescription} Get practical college admission guidance from Step In College.` : rawDescription).slice(0, 160).trim();
  const pageUrl = new URL('/', `${siteUrl}/`);
  const imageUrl = absoluteUrl(article?.featuredImage || '/campuses/university-of-delhi.jpg');

  if (article) pageUrl.searchParams.set('article', article.slug);

  document.title = title;
  setMeta('name', 'description', description);
  setMeta('property', 'og:title', title);
  setMeta('property', 'og:description', description);
  setMeta('property', 'og:url', pageUrl.toString());
  setMeta('property', 'og:type', article ? 'article' : 'website');
  setMeta('property', 'og:site_name', siteName);
  setMeta('property', 'og:image', imageUrl);
  setMeta('property', 'og:image:alt', article?.imageAlt || 'Students exploring college options with Step In College');
  setMeta('name', 'twitter:card', 'summary_large_image');
  setMeta('name', 'twitter:title', title);
  setMeta('name', 'twitter:description', description);
  setMeta('name', 'twitter:image', imageUrl);

  let canonical = document.head.querySelector('link[rel="canonical"]');
  if (!canonical) {
    canonical = document.createElement('link');
    canonical.rel = 'canonical';
    document.head.appendChild(canonical);
  }
  canonical.href = pageUrl.toString();

  if (article) {
    setMeta('property', 'article:published_time', `${article.publishDate}T00:00:00+05:30`);
    setMeta('property', 'article:author', article.author);
    setMeta('property', 'article:section', article.category);
  } else {
    removeMeta('property', 'article:published_time');
    removeMeta('property', 'article:author');
    removeMeta('property', 'article:section');
  }

  const graph = [
    {
      '@type': 'Organization',
      '@id': organizationId,
      name: siteName,
      url: `${siteUrl}/`,
      logo: {
        '@type': 'ImageObject',
        url: absoluteUrl('/brand/step-in-college-logo.png'),
      },
      email: 'info@stepincollege.com',
      telephone: '+91 9799986456',
      areaServed: 'India',
      address: {
        '@type': 'PostalAddress',
        streetAddress: 'Shop Nos. 1–2, Pashavnath Colony, Om Plaza, Second Floor, near Punjabi Dhabha, Nirman Nagar, Ajmer Road',
        addressLocality: 'Jaipur',
        addressRegion: 'Rajasthan',
        postalCode: '302021',
        addressCountry: 'IN',
      },
    },
    {
      '@type': 'WebSite',
      '@id': `${siteUrl}/#website`,
      url: `${siteUrl}/`,
      name: siteName,
      publisher: { '@id': organizationId },
      inLanguage: 'en-IN',
    },
    {
      '@type': 'LocalBusiness',
      '@id': `${siteUrl}/#jaipur-office`,
      name: siteName,
      url: `${siteUrl}/`,
      telephone: '+91 9799986456',
      email: 'info@stepincollege.com',
      address: {
        '@type': 'PostalAddress',
        streetAddress: 'Shop Nos. 1–2, Pashavnath Colony, Om Plaza, Second Floor, near Punjabi Dhabha, Nirman Nagar, Ajmer Road',
        addressLocality: 'Jaipur', addressRegion: 'Rajasthan', postalCode: '302021', addressCountry: 'IN',
      },
    },
  ];

  if (article) {
    const author = article.author === 'Step In College Editorial'
      ? { '@type': 'Organization', name: article.author }
      : { '@type': 'Person', name: article.author };
    graph.push({
      '@type': 'NewsArticle',
      '@id': pageUrl.toString(),
      mainEntityOfPage: pageUrl.toString(),
      headline: article.title,
      description,
      image: [imageUrl],
      datePublished: `${article.publishDate}T00:00:00+05:30`,
      author,
      publisher: { '@id': organizationId },
      articleSection: article.category,
      keywords: article.tags.join(', '),
      inLanguage: 'en-IN',
    });
    graph.push({
      '@type': 'BreadcrumbList',
      itemListElement: [
        { '@type': 'ListItem', position: 1, name: 'Home', item: `${siteUrl}/` },
        { '@type': 'ListItem', position: 2, name: 'News & Articles', item: `${siteUrl}/#news` },
        { '@type': 'ListItem', position: 3, name: article.title, item: pageUrl.toString() },
      ],
    });
  } else {
    graph.push({
      '@type': 'WebPage',
      '@id': pageUrl.toString(),
      url: pageUrl.toString(),
      name: title,
      description,
      isPartOf: { '@id': `${siteUrl}/#website` },
      about: { '@id': organizationId },
      inLanguage: 'en-IN',
    });
    graph.push({
      '@type': 'FAQPage',
      mainEntity: seoFaqItems.map(([question, answer]) => ({
        '@type': 'Question',
        name: question,
        acceptedAnswer: { '@type': 'Answer', text: answer },
      })),
    });
  }

  let structuredData = document.getElementById('site-structured-data');
  if (!structuredData) {
    structuredData = document.createElement('script');
    structuredData.id = 'site-structured-data';
    structuredData.type = 'application/ld+json';
    document.head.appendChild(structuredData);
  }
  structuredData.textContent = JSON.stringify({ '@context': 'https://schema.org', '@graph': graph });
}

export function initializeSeoIntegrations() {
  const verification = import.meta.env.VITE_GSC_VERIFICATION;
  if (verification) setMeta('name', 'google-site-verification', verification);
  const measurementId = import.meta.env.VITE_GA4_ID;
  if (!measurementId || window.__sicAnalyticsLoaded) return;
  window.__sicAnalyticsLoaded = true;
  window.dataLayer = window.dataLayer || [];
  window.gtag = function gtag(){ window.dataLayer.push(arguments); };
  window.gtag('js', new Date());
  window.gtag('config', measurementId, { anonymize_ip: true });
  const script = document.createElement('script');
  script.async = true;
  script.src = `https://www.googletagmanager.com/gtag/js?id=${encodeURIComponent(measurementId)}`;
  document.head.appendChild(script);
}

export function trackConversion(eventName, details = {}) {
  window.gtag?.('event', eventName, details);
}
