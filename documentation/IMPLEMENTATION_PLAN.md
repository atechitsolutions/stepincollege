# Step In College: implementation plan

## Product foundation

The first public experience is mobile-first and supports college discovery, broad course exploration, expert discovery, location browsing, and a clear student journey. The current frontend is an interactive design foundation. It does not claim to submit enquiries, authenticate users, book experts, or charge payments until the corresponding backend services are connected.

## Delivery sequence

1. **Foundation** — React/Vite client, Spring Boot API, MySQL 8, Flyway, OpenAPI, environment-based configuration, security baseline, and deployment compose setup.
2. **Directory** — reviewed university, college, course and location records; searchable paginated APIs; college detail pages; source provenance and bulk import validation.
3. **Identity and enquiries** — verified email/phone flows, role-bound authorization, student accounts, enquiry persistence, assignment/status history, rate limiting, and email notifications.
4. **Faculty marketplace** — faculty application and document review, approved-only public profiles, availability, reviews, and student/faculty dashboards.
5. **Consultation** — persisted messaging via Spring WebSocket/STOMP, free-session server timer, explicit consent records, backend-created Razorpay orders, signature and webhook verification, idempotent ledger, refunds and payouts.
6. **Guidance and content** — counsellor scheduling, course roadmaps with reviewed sources, admin CMS drafts/previews/revisions, notifications and reports.
7. **Launch readiness** — journey and security testing, accessibility/performance review, monitoring, backups, privacy/terms/refund content, and operational runbooks.

## Initial relational model

Migration `V1__foundation.sql` establishes users, roles, student and faculty profiles, universities, colleges, course categories, courses, college-course offerings, and enquiries. It uses foreign keys, unique slugs, state/city and workflow indexes, soft-delete timestamps for directory and identity records, explicit verification states, and source URL fields. The next migrations should add faculty credentials and expertise, availability, chat sessions/messages/consents/billing blocks, bookings, payments/refunds/ledger/payouts, saved colleges/comparisons, notifications, CMS revisions, support, and audit logs.

## Data and service prerequisites

- College and course directory import must retain source and review status; no fabricated institutional facts or user reviews should be seeded.
- Real sign-in requires email/SMS provider configuration and production JWT key management.
- Real consultations require Razorpay credentials/webhook secret and approved faculty payout configuration.
- Uploads require a private S3/Cloudinary bucket with file scanning and access controls.
- Email and SMS templates require configured providers and consent-aware delivery.

## API boundaries

Use `/api/v1` and separate auth, directory, enquiries, faculty, consultation, payments, counselling, notifications, and admin modules. Services own validation, authorization, transactions, and audit events. Controllers expose DTOs only. Public directory endpoints return only reviewed content; faculty search returns approved profiles only. Payment state and billable time are derived on the server.

## Production safeguards

Use BCrypt/Argon2 password hashing, short-lived access tokens and refresh rotation, strict role checks on every protected API, safe CORS/CSRF policy, parameterized persistence, upload limits, rate limits, idempotency keys, webhook signature validation, secrets from environment/secret manager, database backups, and privacy-aware retention. Never store payment card data.
