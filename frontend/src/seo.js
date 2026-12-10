const siteUrl = 'https://www.stepincollege.com';
const siteName = 'Step In College';
const homeTitle = 'Find Colleges & Courses in India | Step In College';
const homeDescription = 'Explore colleges and courses across India, compare your options, discover admissions and scholarship updates, and get guidance for your next step.';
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
  const title = article ? `${article.title} | ${siteName}` : homeTitle;
  const description = article?.summary || homeDescription;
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
