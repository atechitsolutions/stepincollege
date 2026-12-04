# Master prompt audit

Audit date: 2026-12-04. This records the actual source state, not the aspirational product brief.

## Implemented and build-checked

- Responsive React/Vite public homepage retaining the approved visual direction and reduced-motion CSS.
- Spring Boot 3 / Java API, Maven build, Spring Data JPA/Hibernate, Bean Validation, and local H2 profile.
- MySQL 8/Flyway foundation migration and environment-based connection settings.
- API health and metadata endpoints.
- Paginated/searchable college API. User-supplied rows are explicitly labelled unverified in the UI; they are not represented as verified institutional facts.
- Validated enquiry creation with generated reference IDs and a duplicate-submission time window.
- Local-only institution import endpoint requiring source URL fields; it is not a production admin workflow.
- Frontend college directory now reads from the API and shows an empty state instead of invented listings.
- Frontend enquiry form posts to the API. Build succeeds with Vite after `npm install`.
- No fabricated faculty cards or hardcoded directory counts remain on the homepage.
- Loaded all 73 records from the user's Jaipur CSV into the local H2 profile, preserving rank, exam, course, area, and data-note fields.
- Added the supplied 30-institution NIRF 2025 overall list, preserving rank, state, exam, courses, and data notes. The local seed now combines 103 records and supports an All India filter.
- Added campus image/credit fields. Five matching Wikimedia Commons campus photos are assigned under their listed licenses; remaining entries show that a campus photo is pending.

## Partial foundations

- The migration contains users/roles, student/faculty profiles, universities, colleges, courses, college offerings, and enquiries. It does not yet implement the full entity list in the prompt.
- Directory filters cover only name/state/city/type in the API. University pages, full college detail content, verified fees/accreditation/admissions, and CSV/Excel import/export are absent.
- Responsive visual foundation and SEO description exist, but there is no full metadata routing, sitemap/robots/structured data, SSR/prerendering, or measured Core Web Vitals work.
- Career category cards are navigation/design cues only; course detail, official source review, roadmap editing, and counsellor booking are absent.

## Not implemented

- Authentication, email/mobile verification, OTP, JWT/refresh flow, password reset, role authorization, and account suspension.
- Student, faculty, counsellor, college-partner, staff, and administrator dashboards.
- Secure admin CRUD/approval, bulk data tools, user management, analytics, CMS drafts/publishing/revisions, and audit log UI.
- Faculty application/document verification, public faculty marketplace, availability, reviews, and earnings.
- Real-time chat, chat history, consent records, server-authoritative free timer, 15-minute billing blocks, reporting/blocking, and disconnection recovery.
- Razorpay orders/signature/webhooks, idempotent ledger, refunds, commissions, settlements, and payouts.
- Counsellor profiles, availability, bookings, rescheduling/cancellation, and actual video/audio service.
- Persistent notifications, email/SMS delivery, support tickets, uploads/media scanning, Redis, and operational monitoring/backups.
- Required automated frontend/backend/security/payment/chat journey test suites.
- OpenAPI/Swagger documentation.

## External prerequisites

- A reviewed source dataset is needed before publishing institutional or course facts.
- Razorpay, email/SMS, storage, and video providers require accounts and secrets before those integrations can be exercised.
- MySQL production behavior still needs a configured MySQL 8 instance and migration verification. The successful local run used an in-memory H2 database, which resets at restart.

## Current run check

- Frontend production build: passed after dependencies were installed.
- Backend Maven package: passed after dependencies were available.
- Updated Spring Boot local startup on port 8081: passed; API returned 73 supplied records and the two image URLs. The existing port 8080 service is an older process and must be restarted to load this update.
- End-to-end browser/API enquiry journey and MySQL migration: not yet verified.

The application is not production-ready or complete relative to the master prompt. These outstanding items need implementation in phases; credentials and reviewed directory data cannot be fabricated to mark them complete.
