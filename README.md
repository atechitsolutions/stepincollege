# STEP IN COLLEGE

## Start on Windows

Install Node.js 20+, Maven 3.9+, and MySQL 8. Create the `stepincollege` database and grant the `stepincollege` user access, then run `START-WINDOWS.bat`. It starts a Vite frontend and Spring Boot API connected to MySQL at `localhost:3306`. The frontend includes a 114-record local fallback directory. The `local` profile seeds its directory from the supplied CSV. Students can create accounts and sign in with email and password; passwords are PBKDF2-HMAC-SHA-256-hashed and the API issues revocable, HTTP-only sessions. New passwords must be at least 10 characters. College enquiry submission uses the API and requires a matching institution record in the database.

To add a reviewed directory record during local development, POST JSON to `http://localhost:8080/api/v1/admin/import/colleges` (this endpoint exists only in the `local` profile):

```json
{"name":"Reviewed institution name","slug":"reviewed-institution-name","institutionType":"University","ownership":"GOVERNMENT","city":"Jaipur","district":"Jaipur","state":"Rajasthan","officialWebsite":"https://official.example","sourceUrl":"https://official.example/about"}
```

This inserts a `REVIEWED` record. Public API search only displays records marked `VERIFIED`; production admin approval is not implemented.

## Production database

MySQL 8 schema is managed by Flyway in `backend/src/main/resources/db/migration`. The default connection uses `jdbc:mysql://localhost:3306/stepincollege` with user `stepincollege`. Override these values with `DB_URL`, `DB_USER`, and `DB_PASSWORD` when needed. `docker-compose.yml` can start MySQL if Docker is installed.

## Scope status

Implemented: responsive college discovery frontend, 114-record local fallback dataset (73 Jaipur-area records), college detail and enquiry form, email/password student registration and login backed by the API, PBKDF2-HMAC-SHA-256 password hashing, revocable server-side sessions, professional pathway cards with step lists and links to official exam authorities, a four-field one-to-one guidance request, faculty profile submission/review interface, and a local admin panel for browser-local college/course/faculty/request management. Course and faculty changes are stored in browser local storage; institution overrides are also stored in the browser.

Demo-only: faculty profiles and administrator actions are not backed by user accounts or server authorization. The chat timer and messages run only in the current browser; no faculty is contacted. The three-minute free period and 15-minute price display are a prototype and do not charge money. Guidance requests are stored locally and do not reach a counsellor. The existing college enquiry form posts to the API.

Not implemented or connected: email verification, password reset, sign-in rate limits, student role enforcement on protected data, secure admin or faculty accounts, persistent production CRUD/import/export, real-time chat, scheduling/video, payment gateway or settlement, SMS/OTP, uploads, CMS, notifications, payment ledger/refunds and full production security operations. Do not use the local admin panel with real student or faculty personal data. Directory and course facts must be verified with official sources before publication.

## Run individually

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

API health: `http://localhost:8080/api/v1/health`. Frontend: `http://localhost:5173`.
