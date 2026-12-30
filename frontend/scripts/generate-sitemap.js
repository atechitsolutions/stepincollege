import { writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { newsArticles } from '../src/newsData.js';

const siteUrl = 'https://www.stepincollege.com';
const urls = [
  `${siteUrl}/`,
  `${siteUrl}/admission-partners`,
  `${siteUrl}/partner-login`,
  `${siteUrl}/partner-dashboard`,
  ...newsArticles.map((article) => `${siteUrl}/?article=${encodeURIComponent(article.slug)}`),
];
const entries = urls.map((url) => `  <url>\n    <loc>${url}</loc>\n  </url>`).join('\n');
const sitemap = `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${entries}\n</urlset>\n`;
const sitemapPath = fileURLToPath(new URL('../public/sitemap.xml', import.meta.url));

writeFileSync(sitemapPath, sitemap);
