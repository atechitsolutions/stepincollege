# SEO audit

- Homepage title, description, canonical, Open Graph, Twitter metadata, and Organization/WebSite/WebPage JSON-LD are maintained in the existing SEO module and HTML shell.
- Article metadata and NewsArticle JSON-LD update for the selected article.
- Robots.txt allows public crawling and disallows API, admin, and login paths; llms.txt describes key sections.
- Sitemap is generated from the homepage and local news article data during frontend build.
- GA4 and Search Console verification use VITE_GA4_ID and VITE_GSC_VERIFICATION; conversion events cover College Match submit, admission help, calls, and WhatsApp.
- Keyword candidates and target clusters are in keywords.csv and keyword-map.csv. Candidate discovery used the supplied college/course dataset and public competitor page titles.
- Search volume and keyword difficulty are unverified: no GSC or Keyword Planner export was present.
- Missing data: verified course cutoffs, current fees, scholarships, structured course eligibility, counsellor review identities, and verified last-updated dates.
- Remaining: SPA still sends one HTML shell; no prerender/SSR, route-level 404/301 handling, unique college/course pages, or Lighthouse run is configured.
- Lighthouse before/after: not measured (no Lighthouse runner/browser profile configured in this workspace).
- Image delivery is not converted to WebP and source image dimensions are not uniformly available.
