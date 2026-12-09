# Step In College — UI/UX, Content, Brand & Production Audit

**Audit date:** 8 December 2026  
**Scope:** Current React/Vite frontend, homepage sections, article detail mode, dialogs and forms, local college data, responsive layout, image references, and SEO metadata. This is a source/UI audit, not a verification of every institution fact or a full accessibility, security, or performance lab.

## Executive summary

The interface has a polished, modern foundation and a recognisable Jaipur/Rajasthan anchor. The location section, clean cards, restrained blue palette, responsive layouts, and familiar iconography give the product a strong base. However, the current experience is still a prototype: its college directory is explicitly unverified, admissions data is unknown, news engagement counts and institutional results are seeded, and several forms and services only work in the visitor’s browser. A public Admin entry and an incorrect Courses navigation target are also present.

**Overall score: 4/10 — promising visual foundation, not ready to present as a production information or lead-generation service.**

### Critical issues before public release

1. **College information needs a reviewed source and visible freshness.** The local dataset contains 114 records; all are marked `UNVERIFIED`, and admission status is `UNKNOWN` for all. Sixty-one rank notes say “Not verified,” and only 19 records have a campus image. The UI shows local fallback records when the API is offline. Add a source, “last checked” date, and verification state per record; suppress unsupported rank/admission claims.
2. **Remove or clearly label unsubstantiated outcomes.** The institution section presents 10,000+ students reached, 500+ partners, 50,000+ leads, and 95% satisfaction without evidence. Its “ABC University” +220% case study is illustrative; its disclaimer is hidden inside the case-study dialog. Hide these claims until substantiated or label them “Illustrative example” beside the claim.
3. **Do not imply demo actions contact a real person.** Branding consultation, guidance requests, faculty profiles, chat, and payment are local/demo flows. Some disclose this, but “We’ll be in touch soon,” “Request Consultation,” “Start free 3 min,” and other success/CTA wording can imply delivery. Connect server-side workflows or change the language and clearly mark the feature as a demo.
4. **Remove public Admin access.** “Admin” is in the public navigation; the admin panel itself says it has no login or server security and saves changes in local storage. Do not expose it on a production site.
5. **Add real privacy and terms destinations before collecting contact details.** The footer’s “Privacy” and “Terms” are disclosure accordions, not policy pages. The app stores some enquiries, preferences, and consultation details in local storage. Publish accurate policies, consent/retention details, and a way to request deletion before enabling production lead capture.
6. **Fix navigation.** The header’s “Courses” link points to `#professional-paths`; no element has that ID. The actual section is `#courses`. The footer already points to `#courses`.
7. **Make articles and updates trustworthy and indexable.** News is static sample editorial content with seeded dates, authors, likes and views; the newsletter is not connected. Do not label general links as dated “alerts” or “upcoming deadlines.” Publish sourced, dated updates and use crawlable article URLs and metadata.
8. **Replace misleading image fallbacks.** College cards disclose representative photos, but the college-details dialog gives the fallback image alt text `"<college> campus"`. It can make an unrelated institution appear to be the selected college. Use an explicit neutral placeholder or preserve the representative-photo disclosure in the dialog.
9. **Update the earlier audit record.** `documentation/PROMPT_AUDIT.md` describes an earlier state (including different directory counts and no sample faculty cards). Reconcile it with the current app before treating it as a source of truth.

## Scorecard

| Area / section | Score | Assessment |
|---|---:|---|
| Header and navigation | 6/10 | Clear labels and compact header; broken Courses anchor and public Admin link are release issues. |
| Hero | 5/10 | Strong visual hierarchy, but “Your future, in focus” and “people who know” are generic and overstate the current advice service. |
| Trust strip | 3/10 | “One place to figure it out” and “People who can help” imply service breadth not currently supported. |
| College discovery | 3/10 | Useful cards/search, but all 114 local records are unverified and admission status is unknown. |
| Rajasthan location section | 8/10 | Strongest regional signal; keep the recognizable Jaipur architecture image with accurate attribution. |
| Course / exam pathways | 5/10 | Useful route cards, but these are mostly exams/career routes rather than courses; generic stock imagery weakens relevance. |
| Faculty profiles and guidance | 3/10 | Fictional sample profiles are disclosed, but chat, requests, and payment are not real services. |
| News listing and article details | 4/10 | Good component structure and reading layout; sample content, seeded engagement, and client-side metadata limit trust and SEO. |
| Career-expert section | 3/10 | Public counsellor profiles are explicitly unverified and not partnered; the CTA can imply endorsement. |
| Institution branding and pricing | 2/10 | Strong presentation, but unproven metrics, illustrative case study, and local-only lead capture look production-ready. |
| | 5/10 | Clear steps, but generic promises are not matched by current verified directory/advisor flows. |
| Closing CTA | 5/10 | Attractive close; copy is generic and repeats the broad promise. |
| Footer | 6/10 | Useful verified phone/email links and navigation; legal disclosures are not full policy pages and address details should be reconfirmed. |
| Mobile usability | 6/10 | No horizontal overflow observed at 320, 375, 425, or 768 px; several interactive controls are smaller than recommended touch targets. |
| Visual consistency | 7/10 | Modern typography/cards and Lucide iconography; separate stylesheets, varied accent treatments, and photo treatments need tighter tokens. |
| Rajasthan identity | 5/10 | Jaipur is present, but much of the imagery and editorial content is generic or from campuses outside Rajasthan. |
| SEO | 2/10 | Generic global title/description; no visible canonical, article social metadata, structured data, sitemap, or robots file. |
| Authenticity / trust | 2/10 | Core directory, advice, article engagement, institution metrics, and case study are partly or wholly demonstration content. |

## Homepage review and exact copy recommendations

Use the proposed text only when the corresponding service/data state is accurate. Until verification or integrations exist, keep transparent demo labels and avoid claims of live advice, deadlines, outcomes, or institution contact.

| Section | Current purpose / decision | Recommended exact text |
|---|---|---|
| Hero | Introduce college discovery and guidance. **Improve.** | **Headline:** “Find colleges in Jaipur and across Rajasthan.” **Subheading:** “Compare college options, explore courses and admission routes, and check important details with official sources before you decide.” **Primary CTA:** “Browse college listings” **Secondary CTA:** “Explore admission routes” |
| Trust strip | Establish confidence. **Replace claims with verifiable facts.** | **Heading:** “A clearer way to compare your options” **Items:** “College listings” · “Course and exam routes” · “Official-source links” · “Student guidance” (show the last item only when a real, staffed guidance service exists). Do not use “real people” or “people who can help” for unverified/demo profiles. |
| College directory | Help students compare institutions. **Keep, but verify.** | **Heading:** “Compare colleges in Jaipur and Rajasthan” **Subheading:** “Review location, courses, entrance routes and official links. Details marked ‘Not verified’ should be confirmed with the institution.” **CTA:** “Browse college listings” **Empty state:** “No matching colleges found. Try another city or search term.” |
| Location band | Establish Jaipur/Rajasthan identity and national reach. **Keep.** | **Heading:** “Start your search in Jaipur and Rajasthan.” **Subheading:** “Explore nearby options first, then compare colleges elsewhere in India if your plans take you further.” **CTAs:** “Jaipur colleges” · “Other Rajasthan cities” · “Explore India” |
| Pathways | Help students understand exams and career routes. **Rename and clarify.** | **Heading:** “Explore entrance exams and career routes” **Subheading:** “Find the official steps for routes such as JEE, NEET, CLAT, CA and NIFT. Always check the current notice before applying.” **CTA:** “View route” |
| Faculty profiles | Present education professionals. **Hide fictional profiles in production.** | **Heading:** “Learn from verified educators” **Subheading:** “Meet educators whose identity, affiliation and qualifications have been reviewed by Step In College.” **CTA:** “Apply to join the educator directory” (show only after a real review workflow exists). |
| Student guidance | Capture a request for help. **Connect to a staffed service or label as a saved draft.** | **Heading:** “Get help with your college decision” **Subheading:** “Tell us what you are comparing. A Step In College counsellor will respond only after your request is received.” **CTA:** “Request student guidance” (only when delivery is live); otherwise “Save a demo request on this device.” |
| News | Share useful admissions and student updates. **Keep the design; replace sample feed before launch.** | **Heading:** “Admissions, exams and scholarships” **Subheading:** “Read dated updates with links to the official notice or institution source.” **CTA:** “Read the update” Use “Upcoming deadlines” only for sourced deadlines with an explicit date and year. |
| Career experts | Help students find independent counsellors. **Improve or remove until verified.** | **Heading:** “Find a verified career counsellor” **Subheading:** “Review each counsellor’s qualifications, location, services and fees before you book.” **CTA:** “Explore counsellors” Add a clear “Independent provider; not a Step In College employee” label where applicable. |
| Institution campaigns | Offer colleges outreach services. **Keep the section, replace unsupported proof.** | **Heading:** “Reach students exploring colleges and admissions” **Subheading:** “Discuss online and offline outreach for your institution in Jaipur, Rajasthan and other selected markets. Campaign reach and availability are confirmed after consultation.” **CTA:** “Discuss an institution campaign” |
| Metrics / case study | Prove marketing results. **Hide until evidence is approved.** | Replace the metrics with “Campaign reporting available after launch” only if reporting exists. Replace the case-study headline with “Illustrative campaign example — not a client result” until there is a named, permissioned client and substantiated outcome. |
| | Explain the student journey. **Improve.** | **Heading:** “A practical way to choose your next step” **Subheading:** “Use current information, compare what matters to you, and confirm requirements with the official source.” **Steps:** “Explore your options” · “Compare courses, costs and location” · “Check the official admission notice” |
| Closing CTA | Send visitors back to discovery. **Improve.** | **Heading:** “Take your next step with clearer information.” **Subheading:** “Start with college options, a course route or an admission update.” **CTA:** “Browse college listings” |
| Footer | Navigation, support and legal details. **Keep and complete.** | Keep the verified phone/email links. Replace accordion-only “Privacy” and “Terms” with real “Privacy Policy” and “Terms of Use” links. Confirm the full current office addresses with the organisation before publishing them. |

There is no verified student testimonial section in the current app. Do not add placeholder names, Lorem Ipsum, invented quotes, or unconsented student stories; publish only permissioned testimonials with the student’s context and a clear statement of any incentive.

## Content, authenticity, and service-state findings

- **Directory:** Add source URL, verification status, and “last checked” date to each college record. Validate course availability, ownership, city/area, entrance exam, official website, and rankings against current institutional or official sources. The UI should not turn `UNKNOWN` admission status into an implicit open/closed state.
- **Rankings:** Display ranking body, year, category and source together (for example, NIRF category and year). Remove unsupported or unqualified rank labels.
- **News:** The 11 articles are sample/editorial content. Sample dates and named authors should not look like live newsroom reporting. Seeded view/like counts are not real audience metrics; remove them or label them as demo values. Link each admissions/exam/scholarship item to the current official notice and show its publication/update date.
- **Deadlines and scholarships:** “Upcoming Admission Deadlines” is not useful without actual dates, years, eligibility and an official source. Where there is only a general portal link, rename the widget “Official exam portals” or “Scholarship resources.”
- **Institution proof:** The visible +220% outcome and headline metrics are unsubstantiated. The case-study dialog disclaimer does not sufficiently qualify the claim before a user clicks it.
- **Forms:** The branding lead form stores contact details in local storage, yet its success message says “We’ll be in touch soon.” College enquiries have a transparent offline warning, and guidance requests say no counsellor was contacted; use this same clarity consistently. Local storage is not a substitute for a delivered enquiry or a secure lead system.
- **Advice and chat:** Fictional sample faculty are marked as such, which is good disclosure, but should not be presented in a live marketplace. The 3-minute chat and payment are browser demos; do not advertise paid availability until a real-time service and payment flow work.
- **Existing documentation:** `documentation/PROMPT_AUDIT.md` describes an earlier frontend/data state. Update it after reviewing the live implementation so counts, demo features and release status do not conflict.

## Visual and branding audit

### What is working

- The interface uses a restrained blue-led palette, legible display/body font pairing, rounded cards, and consistent line icons.
- The Jaipur/Rajasthan location section gives the homepage a useful local anchor without requiring a full-bleed photographic background.
- The footer contains actionable phone/email links, and the brand mark is used consistently in the header/footer.
- Reduced-motion support exists in the CSS and Framer Motion-based sections.

### What to align

- Establish shared CSS tokens for brand blue, accent, text, surfaces, borders, radii, shadows and spacing. Several independent stylesheets define section-specific values, while orange/rose/gold/lilac pathway treatments and the legacy logo add visual variation.
- Use a single naming/content system for “courses,” “professional pathways,” “entrance exams,” “faculty,” “educators,” and “career counsellors.” The current labels make distinct services appear interchangeable.
- Keep photography as visible content (cards, article thumbnails or a side image), not a full-section background. This fits the requested style and protects text contrast.
- Use one clear hierarchy for eyebrow labels, headings, body copy, metadata and buttons. Several mobile metadata/eyebrow labels are too small to scan comfortably.
- Keep animation subtle and consistent; ensure every interactive control has a visible keyboard-focus state and that dialogs manage initial focus, focus containment and focus restoration.

## Image audit and recommendations

| Section / use | Current concern | Recommended image treatment |
|---|---|---|
| Header and footer | Official legacy PNG is authentic but visually dated and contains its own tagline. | Keep the official mark until a brand-approved vector is available; preserve clear space and provide a high-resolution transparent/vector asset. No photo background needed. |
| Hero | Generic Unsplash study-group photo is not identifiable as Jaipur/Rajasthan. | Use a properly licensed, locally commissioned image of Indian students comparing options or speaking with an adviser. Show it as a distinct image panel, not a page-wide background. |
| Trust strip | No imagery required. | Use text and restrained icons; pair any numerical claim with a verifiable source. |
| College cards and detail dialog | Only 19 of 114 records have a campus image. Other cards use representative campus photos; the detail dialog currently describes a fallback as the named college’s campus. | Use an institution-specific, permissioned/licensed image when verified. Otherwise show a neutral “Campus image not verified” placeholder; never imply a representative photo depicts that college. |
| Rajasthan location band | This is the strongest local visual signal. | Keep the identifiable Jaipur architecture image, confirm the exact landmark and image rights, and use factual alt text/caption. |
| Course/exam cards | The eight pathways use generic Unsplash business, science, medical, law, finance and art imagery. | Either use consistent, simple icons/illustrations or commission/choose licensed images of Indian students in relevant settings. Avoid generic Western graduation imagery. |
| Faculty and counsellors | Three faculty profiles are fictional; two external counsellor portraits are not verified/partnered by Step In College. | Use initials/illustrations for demo entries. For public profiles, get consent, verify identity/credentials and image rights, and show the person’s current role and location. |
| News cards and featured article | Campus images include institutions outside Rajasthan and can be mistaken for the college/event in an article. | Use story-specific images with source/credit records. If none exists, use a clearly representative editorial illustration rather than an unrelated campus façade. |
| Sign-in dialog | Uses a University of Delhi campus image, which does not establish a Jaipur brand. | Use a locally relevant, licensed student image or a clean branded illustration; do not imply Delhi University affiliation. |
| Institution campaigns / case study | A named “ABC University” result is illustrative, without a verified client image or outcome. | Hide client branding/results until the institution has approved publication. Otherwise mark the artwork and result “Illustrative example” beside the visual. |
| How-it-works and closing CTA | No photos are needed to explain these steps. | Use the existing icon/number treatment; avoid adding broad photographic backgrounds. |

For every retained image, record its source, licence/permission, subject, attribution requirements and useful alt text. Prefer local optimised WebP/AVIF variants with responsive sizes; lazy-load below-the-fold images and prioritise the hero asset.

## Mobile and accessibility review

- **Responsive overflow:** Browser checks at 320, 375, 425 and 768 CSS pixels showed no document-width overflow.
- **Touch targets:** At 375 px, examples included a 36×36 px menu toggle and search button, a 25×25 px college-save button, and filter chips around 23 px high. Raise primary/icon controls to at least 44×44 px where practical; add spacing for small text links and chips.
- **Type size:** Increase mobile body copy to at least 16 px and metadata to at least 12–13 px. Avoid 7–10 px helper, eyebrow and card-detail text for content users need to act on.
- **Navigation:** The mobile menu is compact; fix the Courses anchor and ensure it closes after navigation. Keep tap spacing between neighboring chips and links.
- **Forms:** Use persistent labels (not placeholder-only guidance), appropriate `autocomplete`, clear error text, visible required-field indication, and a submission state that reflects whether the server actually received the request.
- **Dialogs:** Dialogs expose `role="dialog"`/`aria-modal`; confirm keyboard focus trapping/restoration and Escape-to-close consistently. The college-details modal should identify unavailable/representative imagery accurately.
- **Motion and contrast:** Preserve reduced-motion support. Check text contrast on gradient/photo panels and visible focus indicators against WCAG AA.

## SEO review

### Current state

- `frontend/index.html` has the generic title **“Step In College — Your future, in focus”** and description **“Discover colleges, connect with educators and find a path that fits you with Step In College.”**
- Article title/description updates happen client-side. Article state uses a query-string route rather than a dedicated crawlable path.
- No canonical URL, Open Graph/Twitter article metadata, structured data, sitemap or robots file was found in the reviewed frontend.
- The current H1 is brand-led rather than location/service-led; page content does not consistently target Jaipur/Rajasthan college discovery.

### Recommended homepage metadata

**Title:** `Colleges in Jaipur & Rajasthan | Step In College`  
**Description:** `Compare colleges in Jaipur and across Rajasthan, explore courses and admission routes, and find official scholarship and exam updates with Step In College.`

### SEO actions

1. Add unique, server/prerendered metadata for each college, article and category page. Prefer stable paths such as `/news/<slug>` over query-only article states.
2. Add canonical, Open Graph and Twitter metadata, `sitemap.xml`, and `robots.txt`; ensure article pages render useful content without depending on client-side interaction.
3. Add structured data only for facts actually shown and verified: `Organization`, `Article`, and appropriate `CollegeOrUniversity`/`EducationalOrganization` data. Do not create ranking, review or rating schema from demo data.
4. Use descriptive page titles and one clear H1 per page. Include phrases naturally—“colleges in Jaipur,” “colleges in Rajasthan,” “college admissions in Rajasthan,” “Jaipur universities,” “Rajasthan scholarships,” “engineering colleges in Jaipur,” and “MBA colleges in Jaipur”—only where the page genuinely covers them.
5. Add source/update dates to timely content and provide descriptive, accurate image alt text. Do not use generic campus alt text for a specific institution.
6. Review internal links, especially the broken header anchor, and add route-level pages rather than presenting every feature in one very long homepage.

## Production-release checklist

- [ ] Verify and source college facts; show status and last-checked date; remove unsupported rankings/admission claims.
- [ ] Remove or substantiate institution metrics and case-study results; show any illustrative label before a claim.
- [ ] Remove public Admin access and secure any real content-management workflows server-side.
- [ ] Connect enquiry, guidance, faculty, newsletter, chat and payment flows—or make every demo state unmistakable and disable misleading CTAs.
- [ ] Publish real privacy/terms pages and review consent, storage, retention and deletion handling for personal information.
- [ ] Fix the Courses anchor and test every header/footer link and form in an online and offline state.
- [ ] Replace unrelated/representative photos where they can imply a false campus or affiliation; verify image rights and credits.
- [ ] Publish current, sourced news and deadline alerts; remove seeded views/likes and unverified author claims.
- [ ] Add unique crawlable routes, metadata, canonical/social tags, structured data, sitemap and robots file.
- [ ] Increase mobile touch targets and text sizes; complete keyboard, screen-reader, focus, contrast and reduced-motion checks.
- [ ] Pin dependency versions rather than specifying `"latest"` in `frontend/package.json`; keep the lockfile reproducible.
- [ ] Address the previously observed Vite warning for a JavaScript chunk over 500 kB with route/feature code splitting and image optimisation; measure Core Web Vitals on a production build.
- [ ] Update `documentation/PROMPT_AUDIT.md` so project documentation matches the current source.

