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

## Faculty marketplace setup

The faculty directory, faculty registration, role-protected faculty profile endpoints, consultation request/accept flow, persisted one-time student/faculty free trial, server-side 180-second timer, persisted chat messages, WebSocket delivery/read/typing events, student wallet, Razorpay order/signature verification, and 30%/70% earning split use the Spring API and MySQL. Flyway migrations V9–V11 add the marketplace schema and hide the known placeholder faculty profile. The screenshot profile remains in the database as suspended for audit; it is no longer public.

The local faculty dashboard is available after signing in with a faculty account. Admin endpoints require an `ADMIN` role. To grant an existing trusted account that role in MySQL Workbench, replace the email and run:

```sql
INSERT IGNORE INTO user_roles(user_id, role_id)
SELECT u.id, r.id
FROM users u JOIN roles r ON r.code = 'ADMIN'
WHERE u.email = LOWER('admin@example.com');
```

`.env.example` is a template only; Spring Boot does not automatically load it. Set `DB_URL`, `DB_USER`, `DB_PASSWORD`, `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`, `CONSULTATION_FREE_SECONDS`, and `PLATFORM_COMMISSION_PERCENT` in the shell or Windows user environment. Keep real payment secrets out of source control and chat. Checkout stays disabled unless all three Razorpay values are present. Configure the Razorpay webhook to `POST /api/v1/payments/razorpay/webhook` and subscribe to `payment.captured`.

Manual settlement requests and admin review endpoints are available at `/api/v1/faculty/earnings`, `/api/v1/faculty/settlements`, `/api/v1/admin/settlements`, and `/api/v1/admin/settlements/{id}/review`. The app records the transfer reference when an administrator marks a settlement paid; it does not collect or verify faculty bank details or send automatic payouts. Standard Razorpay Checkout does not perform the 70/30 marketplace split. No Razorpay credentials are configured in this workspace, so live or test payments have not been completed. Commission uses integer paise and assigns any fractional paise remainder to faculty. GST, gateway fees, refunds, and tax accounting are not included in settlement calculations yet.

## Current limitations

This change establishes the persistent consultation and payment foundation, but it is not a complete production marketplace. Automated backend coverage currently tests only commission arithmetic; end-to-end MySQL, WebSocket, checkout, settlement, and frontend tests remain to be written. Reviews, invoices, refund processing, payment reconciliation, bank-detail onboarding, detailed student wallet/history screens, configurable admin settings, full admin financial dashboards, profile resubmission, file attachments, email verification/password reset, and production-origin/WebSocket configuration are not implemented. Configure and security-review those paths before production use. Faculty pricing is snapshotted onto each consultation so later price edits do not change an active session.

The frontend still includes a local fallback dataset for college discovery when the API is unavailable. Faculty directory entries themselves are loaded from the API and only approved, non-suspended records are shown. College and course facts must be checked against authoritative sources before publication.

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
