## Vendor approval enforcement follow-up
- Public homepage results require active products and currently approved, enabled vendor accounts.
- Eligibility reads the users collection with explicit role, approval and enabled criteria; individual products are checked against their current vendor account.
- Cart additions, checkout display and order placement recheck eligibility. Existing product records are retained.
- Previous visibility patch was not live-verified; confirm Render build and test pending/approved/disabled vendors against production data.

## Vendor approval visibility correction
- Corrected the public product repository query return type to Page, matching homepage, mobile and AI callers.
- Previous patch contained a compile-time List/Page mismatch and must not be treated as a deployable build.
- Public results still require ACTIVE products belonging to enabled, approved vendors. No records are deleted.
- Live deployment and approval-state regression testing remain pending.

## Latest update — Public vendor approval gate
- Homepage, public catalog, product detail, measurement quote, mobile catalog and AI product search restrict products to approved, enabled vendor accounts and active products.
- Existing product records are retained. Previously published products become visible again only when their vendor is eligible.
- Pending: compile and test live approval transitions and checkout race conditions.

# ASMJ Shoppe


## Latest update — Shops and navigation overlap
- Shops directory now distinguishes paid advertised shops from approved sellers with active, available products.
- Public seller storefront shows only public product information and preserves the existing paid advertisement approval workflow.
- Category links use readable category names instead of raw database IDs.
- Desktop category strip scrolls independently so More services stays visible; mobile category links remain in the drawer.
- Live deployment, database results and browser interaction still require verification.

## Latest update — Same-shop continue shopping
- Continue shopping and seller links open the current vendor storefront; empty carts use the general catalog.
- Cross-vendor additions require explicit replacement confirmation; stock is rechecked before replacing the cart.
- Confirmed replacement and manual clearing remove cart-specific coupon and delivery quote state.
- Cart quantity updates cannot insert unrelated products.
- Pending verification: Maven compilation and browser testing.

## Latest update — Catalog subcategory dropdown
- Product catalog renders all active subcategories of the selected admin category on the server, in alphabetical order.
- Changing categories reloads the same active subcategories in alphabetical order.
- Inactive subcategories remain hidden; no new grocery subcategories are assumed or seeded.
- Live MongoDB data and browser testing remain pending.

## Common documentation and release history

This README is the single Markdown file for this repository. Add new release notes, fixes, deployment notes and pending items to the relevant section here; do not create separate phase or release-note Markdown files.

### Latest update — category search and navigation

- Public category navigation and homepage categories use active Admin Category Management entries.
- Product filtering uses vendor-assigned category IDs, with exact category-name fallback for older records without IDs.
- Search within a category remains restricted to that category; valid subcategories are scoped to the selected category.
- Global search covers products, not shops; navigation labels should reflect that scope.
- Validation reported for the update: ZIP integrity, HTML parsing and catalog JavaScript syntax. Maven compilation, Render deployment and live MongoDB/browser testing remain pending.

### Earlier documentation

The original README follows, then the previous standalone Markdown documents are preserved under their original filenames as sections. Historical notes may describe earlier behavior or incomplete work; they are not proof of the current implementation or production readiness.


Spring Boot 3.5 / Java 17 / Thymeleaf / MongoDB Atlas marketplace application. The project includes shopping, vehicle rentals and other marketplace services, with web and Android clients sharing backend APIs.

## Development setup

- Java: 17
- Maven: 3.9.x recommended
- Database: MongoDB Atlas (or a compatible MongoDB instance)
- Build: `mvn clean package`
- Run locally: `mvn spring-boot:run`

Configure secrets and environment-specific values outside source control. Review `.env.example` and `src/main/resources/application.properties` before running. Never commit production credentials, JWT secrets, payment credentials or private document URLs.

## Deployment safety

- The supplied source is a development copy of the latest repository archive provided for this work.
- Do not deploy directly to the production Render service until local build, regression tests and explicit release approval are complete.
- Preserve the existing database and collection data. New collections should be additive.
- Keep browser CSRF protection enabled. Mobile bearer-token endpoints use their existing dedicated security configuration.

## Existing platform principles

- Keep one Spring Boot backend and one MongoDB database for ASMJ Shoppe web and Android clients.
- Reuse existing authentication and account infrastructure; do not create a second identity system.
- Keep role permissions enforced on the server, not only hidden in the UI.
- Preserve existing shopping, vendor, rental, driver, admin, advertising, commission and complaint workflows when extending the platform.
- Store money as integer minor units (paise for INR) and record currency, transaction references, timestamps and audit history.
- Never mark a payment successful based only on a client-side callback. Verify payment-partner webhooks server-side.

## ASMJ Tutor Connect – approved business requirements

Tutor Connect is a new teaching marketplace module within ASMJ Shoppe, available through both the website and Android application using the shared backend.

### Business model

1. Teachers pay an Admin-configurable registration fee. Registration validity is configurable.
2. ASMJ charges an Admin-configurable percentage commission on eligible monthly tuition fees.
3. Parents can pay monthly tuition either:
   - Online through an appropriately authorised payment partner and its supported marketplace settlement arrangement; or
   - Directly to the teacher by UPI, cash or bank transfer.
4. For direct payments, the teacher declares the amount received, the parent can confirm or dispute it, and ASMJ records a separate commission receivable from the teacher. A declaration or screenshot alone must not be treated as conclusive proof.
5. For online payments, payment success must be verified from the payment partner's server-side notification/API. The partner must support the required marketplace collection and settlement arrangement.
6. Registration fees and tuition commissions are separate financial obligations. Paying the registration fee does not settle future monthly commission.
7. No paid lead-unlocking or compulsory coin system is part of the approved model.
8. Teaching modes include home tutoring and online tutoring.

### Financial controls

- Registration fee, validity, default monthly commission, due day, grace period and supported payment methods are configurable by Admin.
- Commission rates must be snapshotted on accepted tutor-student agreements/billing periods. Changing a default must not rewrite historical invoices or settled transactions.
- Support partial payments, refunds, reversals, disputed declarations, commission adjustments and reconciliation.
- Maintain separate ledgers/records for registration fees, tuition invoices, tuition payments, commission receivables, commission payments, partner fees, refunds and settlements.
- Do not implement an independent escrow or payment aggregation service. Use a suitable authorised payment partner and obtain legal/compliance review for the actual funds flow.
- A disputed commission must be reviewable and must not automatically be treated as deliberate non-payment.

### Safety and compliance design

- Require Admin tutor approval before public discoverability by default.
- Track identity verification separately from qualification verification; do not show a verified badge until the relevant checks are completed.
- Design parent/guardian accounts and consent controls for underage learners.
- Minimise student data, restrict tutor access to assigned students, protect teaching documents, log access and support applicable retention/deletion requests.
- Provide reporting, grievance, cancellation, refund and dispute processes.
- Obtain Indian legal and CA review for applicable DPDP requirements, consumer/e-commerce obligations, RBI payment-partner/funds-flow requirements, GST, invoicing and tutor contractual arrangements before launch. Technical implementation does not itself certify legal compliance.

## Tutor Connect implementation status

### Foundation checkpoint included in this source

- Additive MongoDB settings document: `tutor_connect_settings`.
- Admin settings page: `/admin/tutor-connect/settings`.
- Admin-only access is inherited from the existing `/admin/**` security rule.
- Configurable registration fee (stored in paise), registration validity, default monthly commission, due day, grace period, online/direct payment toggles, tutor approval requirement, qualification verification requirement and policy version.
- Validation prevents negative registration fees, invalid percentage/dates, and disabling both payment methods.
- Settings default to disabled so the module is not publicly activated by this foundation checkpoint.

### Not yet implemented

Tutor onboarding, registration-fee payment integration, student/parent profiles and consent capture, tutor discovery, enquiries, tutor-student agreements, monthly invoices, online payment-partner integration, direct-payment declaration/parent confirmation, commission invoicing and collection, online classroom, attendance, assignments, reviews, complaints, Android screens and full Admin operations remain future implementation phases. Do not describe these as available until built and tested.

## Tutor Connect planned phases

1. Foundation, roles/permissions, master data and financial configuration.
2. Tutor onboarding, registration fee workflow, identity and qualification verification.
3. Student/parent onboarding and guardian consent.
4. Tutor profiles, discovery, filters and matching.
5. Enquiries, proposals, chat and demo bookings.
6. Tutor-student agreements, schedules, fees and terms acceptance.
7. Monthly billing and both tuition payment routes.
8. Commission statements, direct commission collection, partner reconciliation and settlements.
9. Online classroom, video integration, whiteboard and file sharing.
10. Attendance, assignments, tests and progress reports.
11. Admin operations, safety, complaints, refunds, audit and compliance reporting.
12. Android integration, cross-platform testing and production launch readiness.

## Release checklist

- Run `mvn clean package` with Java 17.
- Test existing customer, vendor, admin and driver workflows.
- Test homepage, product catalogue, cart, checkout and rental flows.
- Test mobile API login and protected API behavior.
- Test new Tutor Connect Admin settings, validation, CSRF and persistence against a non-production database.
- Confirm no secrets or production data are included in the archive.
- Complete legal, tax and payment-partner review before enabling Tutor Connect or collecting payments.
- Obtain explicit approval before deploying to production.

## Tutor Connect — Phase 2: Tutor onboarding and verification

Implemented in this milestone:
- Tutor application profiles are stored separately from `users`; applying as a tutor does not change an existing customer's marketplace login role.
- Authenticated users can create a tutor profile with personal details, subjects, grades, home/online teaching modes, languages and location.
- Identity and qualification documents can be uploaded to the configured Cloudinary document folder. Upload is not treated as verification.
- Registration fee is captured as a paise amount on initial profile creation. A tutor can declare UPI, bank-transfer or cash payment; a declaration or screenshot is not proof of receipt.
- Admin can inspect applications, independently verify the fee, verify/reject identity and qualification documents, and approve, reject or request changes.
- Tutor approval is blocked until the applicable fee is verified and identity/required qualification documents are verified.
- Registration validity is set on approval using the configured validity period.
- The application remains unavailable while Tutor Connect is disabled. Admin review routes are protected by the existing `/admin/**` security rule; applicant routes require authentication.

Important boundaries:
- This milestone does not integrate a payment gateway for the registration fee. The current fee declaration is a manual reconciliation workflow; Admin must verify receipt against actual bank/UPI/cash records before marking paid.
- No public tutor discovery, parent/student profiles, booking, monthly tuition collection, commission ledger, mobile API or Android screens are included yet.
- The uploaded document links are private application data by workflow, but the current Cloudinary upload helper returns a secure URL. Before production, confirm Cloudinary access controls / signed delivery and retention policies for identity documents. Do not treat this milestone as a legal or regulatory compliance certification.
- A new tutor profile is linked to the existing account ID and email; it does not introduce a separate `ROLE_TUTOR` or disrupt existing customer/vendor roles.

Testing status for this ZIP: archive integrity and source-level inspection only. Maven compilation, unit/integration tests, MongoDB persistence, Cloudinary upload, browser rendering and end-to-end workflows have not been run in this environment. Run `mvn clean test` and manually test with a non-production account before deployment.


## UI reference merge – 9 December 2026

The homepage and shared stylesheet are taken from the uploaded Remaining UI Redesign reference. The Phase 2 Tutor Connect backend, templates, admin settings and application-review workflows are retained from the Tutor Connect Phase 2 source. Tutor Connect is linked from Learning and Explore all, and from the homepage Learning card. Its application route is `/tutor-connect/apply`; the module remains subject to the existing Admin enablement setting. This merge does not implement Tutor Connect Phases 3–12.

### Tutor Connect settings UI
The Tutor Connect financial/compliance settings page uses the shared ASMJ Shoppe header and navigation and the marketplace admin panel/form styling. The settings fields, CSRF protection, paise conversion and module-disabled default are retained.


## Tutor Connect — Phases 3 and 4 implementation

### Phase 3: Parent/student profiles and guardian consent

- Added `tutor_student_profiles`, separate from marketplace user accounts and tutor profiles.
- Parent/guardian ownership is enforced using the authenticated customer account ID; student records cannot be read, edited or deleted by another account.
- Parent-managed learner profile fields are minimised: display name, age band, grade, subjects, learning mode, city and PIN code. No student phone number, email or exact date of birth is collected.
- A guardian relationship and affirmative consent checkbox are required before saving. The consent version and acceptance timestamp are recorded.
- Parent can add, edit and delete their learner profiles.
- Student management routes require `ROLE_CUSTOMER`.

### Phase 4: Tutor discovery and matching filters

- Added `/tutor-connect/tutors` with filters for subject, grade, home/online mode, city and PIN code.
- Directory results are restricted to Admin-approved tutors with a current registration validity date and verified identity. Qualification verification is also required when the Admin setting requires it.
- Public tutor cards do not expose tutor email, mobile number, street address or document URLs.
- The directory is read-only and available only while Tutor Connect is enabled.
- Added navigation entries for Find a tutor and Parent/student profiles under Learning and Explore all.

### Phase 3–4 boundaries and outstanding items

- The current consent record is a technical consent capture, not a substitute for a reviewed privacy notice, child-safety policy, guardian-verification process or legal review.
- Guardian identity/authority is self-declared in this milestone; stronger verification and operational safeguards remain necessary before production.
- Tutor search uses exact subject/grade/mode matching and city/PIN filters; it does not yet implement geospatial radius, ranking, availability calendars, recommendations or enquiry/contact workflows.
- No student/tutor chat, booking, demo, contract, billing or payment workflow is included in Phases 3–4.
- Phases 5–12 remain unimplemented in this package.

### Testing status for Phases 3–4

- Source-level checks and ZIP integrity only. Maven compilation, MongoDB integration, authorization tests, consent workflow browser tests and end-to-end tutor discovery tests have not been run in this environment. Run `mvn clean test` with Java 17 and test using separate parent accounts in a non-production environment.


## Tutor Connect — Phases 5–6 (implemented source scope)

This milestone adds parent-to-tutor enquiries, participant-only conversation threads, parent-requested demo scheduling, tutor tuition proposals, and parent acceptance of a tuition agreement. Engagement records are stored in MongoDB in `tutor_engagements`; messages are embedded in the engagement record. Parent and tutor access is checked against the authenticated account ID. Enquiries require a learner profile owned by the parent with the current guardian-consent version.

The agreement records monthly tuition in paise, start date, schedule, terms, and the monthly commission rate/amount snapshot at the point the parent accepts the tutor proposal. The snapshot is not recalculated if the Admin setting changes later. This milestone does not collect tuition payments, create commission invoices/ledger entries, verify demo attendance, send external notifications, or integrate video meetings; those belong to later milestones.

### New routes
- `GET /tutor-connect/enquiries` — participant's enquiry list.
- `POST /tutor-connect/enquiries` — parent creates an enquiry from the tutor directory.
- `GET /tutor-connect/enquiries/{id}` — participant-only conversation and agreement view.
- `POST /tutor-connect/enquiries/{id}/messages` — participant-only message.
- `POST /tutor-connect/enquiries/{id}/demo` — parent requests a demo time.
- `POST /tutor-connect/enquiries/{id}/agreement` — tutor proposes monthly tuition terms.
- `POST /tutor-connect/enquiries/{id}/accept` — parent accepts the proposal.

Both parent and tutor accounts currently use the existing customer account role; tutor identity is resolved through the approved Tutor Connect profile. All actions are protected by authenticated routes, participant ownership checks, and CSRF tokens in the forms. Keep Tutor Connect disabled until the full workflow, authorization and persistence tests are completed.

## Tutor Connect — Phases 7–8: monthly billing and commission workflow

### Implemented source scope

- Added `tutor_monthly_bills` records keyed by active agreement and billing month, with a unique compound index to prevent duplicate monthly invoices for the same agreement/period.
- A parent can issue a monthly bill from the active agreement. The invoice snapshots the agreement's monthly tuition amount and commission rate/amount; it does not use later Admin rate changes.
- Tutor can declare the amount actually received by direct UPI, bank transfer or cash and provide a UTR/reference or cash declaration note. A declaration is explicitly pending and is not treated as proof of receipt.
- Parent must confirm or dispute each declaration. Confirmed partial payments accumulate against the monthly bill; commission obligation is recalculated on cumulative confirmed receipts using the original agreement commission snapshot. Disputes do not create a commission obligation for the disputed amount.
- Tutor can submit a commission payment reference. The commission remains `AWAITING_ADMIN_VERIFICATION` until Admin checks the actual ASMJ receipt and verifies it. A rejected declaration returns to payable status.
- All amounts are stored in integer paise. Percentage calculation uses decimal arithmetic and HALF_UP rounding.
- Parent/tutor access is checked against the bill's participant account IDs. Admin commission review is protected by the existing `/admin/**` security rule.

### Routes

- `GET /tutor-connect/billing` — parent and tutor billing workspace.
- `POST /tutor-connect/agreements/{id}/issue-bill` — issue an idempotent monthly bill from an active agreement.
- `POST /tutor-connect/billing/{id}/declare-receipt` — tutor declares direct tuition receipt.
- `POST /tutor-connect/billing/{id}/confirm` — parent confirms or disputes the declaration.
- `POST /tutor-connect/billing/{id}/commission-paid` — tutor declares commission remittance.
- `GET /admin/tutor-connect/commissions` — Admin review of commission remittance declarations.
- `POST /admin/tutor-connect/commissions/{id}/verify` — Admin verifies or rejects actual receipt.

### Explicit limitations — do not treat these as complete payment integrations

- Online tuition checkout is NOT integrated. The online action is deliberately blocked with an explanatory message until an approved marketplace payment partner is selected, configured and integrated. No fake payment success, payment capture, split settlement or escrow is implemented.
- Direct-payment declarations and parent confirmation are an auditable workflow, not independent bank verification. Operational dispute handling and evidence review are still needed.
- Commission is tracked as a bill-level cumulative obligation. A full immutable transaction-level ledger, refund/reversal entries, chargebacks, settlement reconciliation files, tax invoices/GST treatment, reminders and aging/overdue enforcement remain pending.
- Partial receipts are accumulated in the bill, but the current milestone stores only the latest declaration fields rather than a separate immutable installment history. Add a dedicated payment-event ledger before production.
- Billing period issuance is initiated by the parent from an active agreement; scheduled automatic invoice generation is not included.
- Payment-partner webhook signature verification, idempotency, partner settlement reconciliation and provider-specific sandbox/live testing are not included.

### Testing status

Source-level inspection and archive integrity only. Maven compilation, MongoDB unique-index behavior, controller security tests, Thymeleaf rendering, payment partner callbacks and end-to-end parent/tutor/admin workflows have not been run in this environment. Run `mvn clean test` with Java 17 and verify using separate non-production parent, tutor and admin accounts. Do not enable production payments or deploy until the payment partner and legal/tax review are complete.

## Tutor Connect — Phases 9–10: classroom and learning management

### Phase 9 source scope
- Added agreement-scoped class session scheduling for active tutor-parent agreements.
- Sessions capture title, description, start time, duration, mode and (for online classes) a validated HTTPS meeting-provider URL.
- Parent and assigned tutor can view their sessions; only the assigned tutor can schedule sessions or mark attendance.
- Online meeting links open the external provider in a new tab. Native video conferencing, recording, whiteboard, screen sharing and provider webhooks are not included; they require a selected provider and credentials.

### Phase 10 source scope
- Added tutor-published assignments, tests/assessments and learning-material entries.
- Parents can submit text responses for assignments/tests; only the assigned tutor can grade and provide feedback.
- Attendance states: PRESENT, ABSENT, LATE and EXCUSED.
- Maximum marks and awarded marks are validated; submissions are linked to the active agreement and learner profile.
- Learning resource links are HTTPS-only. File uploads, automatic quiz engine, report-card exports, notifications and analytics dashboards remain future work.

### Access and safety boundaries
- Classroom endpoints require an authenticated customer account; service-layer checks require the account to be the parent or tutor on the active agreement.
- Only the assigned tutor can schedule sessions, mark attendance, publish work and grade submissions.
- Only the linked parent account can submit learner work.
- Student contact details are not added to classroom records.

### Validation notes
- ZIP archive integrity is checked when packaging. Maven compilation, MongoDB integration, browser rendering, real meeting-provider sessions and end-to-end role testing must be completed in the user's Java 17 test environment before deployment.


## Tutor Connect Phases 11–12 status

Phase 11 adds confidential agreement-participant safety report submission and an Admin review/status workflow. Admin routes are protected by the existing `/admin/**` ADMIN rule; customer portal safety routes are protected by CUSTOMER authorization. Reports are linked to accepted agreements and visible to the reporter and Admin. This is an initial case-intake workflow, not a complete safeguarding or emergency-response programme.

Phase 12 readiness notes: the existing web application and shared backend remain the integration baseline. Android UI/API integration, device testing, payment partner onboarding, live classroom provider, independent security testing, and legal/CA review remain required before production. No production deployment is performed by this package.


## Tutor Connect onboarding UI and document review patch (2026-12-09)

- Tutor application and Admin tutor application pages now use the shared ASMJ Shoppe header and responsive marketplace styling.
- Tutor document cards display the stored filename, upload status, and a link to open an uploaded identity/qualification file; missing files are explicitly shown.
- Admin review shows the document filename, open link, or a missing-document warning. Document verification controls are hidden when the corresponding URL is absent.
- Server-side verification now rejects attempts to verify a missing document, and tutor approval requires the identity URL plus its VERIFIED status and, when configured, the qualification URL plus its VERIFIED status.
- Existing Cloudinary upload endpoints and stored TutorProfile URL/name fields are retained.
- Build note: Maven was not installed in the editing environment, so no Maven compilation or application integration test was run. Deploy only to a staging environment first and test both uploads, open links, verification, and approval.
- Privacy note: this patch retains the existing Cloudinary `uploadDocument` behavior and does not convert identity/qualification files to authenticated/private delivery. Before accepting real identity documents in production, configure a private authenticated delivery approach with access-controlled, short-lived viewing links and review retention/deletion controls.


## Tutor Connect booking actions (website + mobile API)

The tutor directory now provides separate parent actions to send an enquiry, request a demo class, or submit a tuition booking request. Demo and booking requests create a private parent-tutor engagement and redirect to its detail page. The engagement page shows demo status, booking schedule/status, tutor proposal and parent acceptance. The mobile REST facade exposes the corresponding booking-request endpoint; this repository archive does not contain the Android application source, so Android UI changes are not included here.

Booking requests are requests only: no payment is collected at request time. The tutor must submit the monthly fee and agreement proposal, and the parent must accept it before the engagement becomes active. The current weekly schedule conflict check is an application-level check, not an atomic reservation lock; concurrent requests should be protected with a transactional/unique-slot strategy before high-volume production use.

## Tutor Connect online classroom update
- Tutor-confirmed online demo requests receive a unique Jitsi room URL. Parent and tutor can join from the protected enquiry page after signing in.
- Online class sessions scheduled by the assigned tutor receive a unique Jitsi room URL automatically. Parent and tutor join through participant-checked application routes.
- Jitsi recording is not enabled or implemented.
- Jitsi public-domain rooms are random, unguessable room names; the application checks participant access before redirecting, but the public Jitsi room itself is not authenticated with Jitsi JWT. Treat the room URL as a bearer secret and do not share it outside the booked participants. Production should use a secured Jitsi deployment/JWT authentication before sensitive sessions.
- No live Jitsi, MongoDB, browser, Maven or Android device test was performed in this source package.


## Tutor Connect booking, agreement and billing UI update (10 Dec 2026)

- Redesigned the Tutor Connect enquiry detail page with responsive sections for enquiry overview, demo requests, tuition booking requests, private messages and agreement terms.
- Added tutor-only accept/decline actions for a pending tuition booking request. Acceptance checks for a conflicting active class slot; it does not activate tuition or collect payment. The tutor must still send a tuition agreement proposal and the parent/guardian must accept it.
- Displays a pending tuition agreement proposal to both tutor and parent/guardian, with the accept action shown only to the parent/guardian. Active agreement details are visible to both parties.
- Redesigned the monthly tuition and commission page with clearer parent/tutor sections, payment states, empty states and responsive tables.
- Online payment collection remains unavailable until an approved marketplace payment partner is configured. Public meet.jit.si remains the current demo/classroom provider; self-hosted Jitsi is not included in this update.

Verification: source-level review and ZIP integrity check only. Maven compilation, automated tests, browser testing, MongoDB integration, and live Render verification were not run in this environment. Deploy to staging and test with one parent account and one approved tutor account before production.


## Consolidated historical release notes and guides


### ADMIN_PICKUP_PILOT.md

Pickup-only checkout defaults on; set MARKETPLACE_DELIVERY_ENABLED=true and restart to enable delivery. Reports add pickup request count, order value, average, vendor demand and pending payments. Raw evidence URLs removed from payment CSV. Existing admin order management retained. Existing public Cloudinary evidence URLs are not secured by this change; review and migrate before real evidence use. Full Maven and browser tests not performed.


### ASMJ_SHOPPE_PHASE_2_8_GLOBAL_NOTIFICATION_RELIABILITY_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 2.8 Global Notification Reliability

## Scope
This phase builds on Phase 2.7 and improves the shared notification experience across the application, rather than only Tutor Connect.

## Changes
- Added an authenticated web unread-count endpoint: `GET /notifications/unread-count`.
- Updated the shared header bell to always show a count (including zero) and refresh it every 30 seconds while the page is visible.
- Added visibility-change refresh and safe handling of transient network failures.
- Added authenticated Android notification endpoints:
  - `GET /api/mobile/notifications`
  - `GET /api/mobile/notifications/unread-count`
  - `POST /api/mobile/notifications/{id}/read`
  - `POST /api/mobile/notifications/read-all`
- Mobile endpoints return only notifications belonging to the authenticated account.
- Existing notification storage, records, and existing notification-producing call sites are preserved.

## Important scope boundary
This phase improves notification count refresh and mobile access to notifications. It does not magically create notifications for every business event. Each module's business actions still need explicit event-to-notification integration and role/recipient verification. The existing code contains notification call sites for orders, approvals, complaints, vendor application chat, rental actions, emergency requests, and advertising; other workflows require a separate event coverage audit and integration.

## Validation
- Source ZIP structure checked.
- POM XML checked.
- Java source syntax was not compiled in this environment.
- Maven tests, authenticated API tests, browser polling tests, Android integration tests, and Render deployment tests remain pending.


### ASMJ_SHOPPE_PHASE_2_9_GLOBAL_NOTIFICATION_EVENT_COVERAGE_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 2.9 Global Notification Event Coverage

## Base
Built on Phase 2.8 Global Notification Reliability. Preserves the existing MongoDB notification collection, web notification list, bell polling, and Android notification APIs.

## Event integrations added
### Tutor Connect
- New parent enquiry -> tutor
- Enquiry messages -> other participant
- Demo request -> tutor
- Demo accept/decline -> parent
- Tuition booking request -> tutor
- Booking accept/decline -> parent
- Tutor proposal -> parent
- Parent acceptance -> tutor
- Tutor application submission -> admins
- Tutor application decision -> tutor
- Tutor registration fee verification -> tutor
- Tuition bill issued -> tutor
- Tutor direct-payment declaration -> parent
- Parent confirmation/dispute -> tutor; dispute also alerts admins
- Tutor commission payment declaration -> admins
- Commission verification outcome -> tutor
- New class session -> parent
- New assignment/test/material -> parent
- Learner submission -> tutor
- Grading result -> parent

### Product chat
- New buyer product enquiry -> vendor
- New chat message -> other participant
- Existing conversation access checks remain in place; notification open routes to the secured conversation page.

### Services marketplace
- Service provider application -> admins
- New service booking -> provider
- Provider accept/reject -> customer
- Service started -> customer
- Completion awaiting customer confirmation -> customer
- Customer confirms completion -> provider
- Customer cancellation -> provider
- Customer payment submission -> provider
- Provider payment verification -> customer
- Service complaint -> admins
- Complaint resolution -> customer
- Provider/listing moderation outcome -> provider

## Notification navigation
- Added category filters for the new event families.
- Added safe notification-open destinations for product chat, service bookings, service-provider moderation, Tutor Connect enquiries, tuition bills, and classroom updates.
- Admin Tutor Connect bill notifications open the admin tuition billing tracker.
- The secured destination controllers continue to enforce ownership/role checks.

## Platform coverage carried forward
Existing integrations retained for marketplace orders, order complaints, approval centre, vendor application chat, rental bookings/vehicles/drivers, emergency requests, advertising campaigns, and shop advertisements.

## Known remaining coverage gaps
This phase does not claim that every possible event in every controller now emits a notification. The following areas still need a dedicated event-by-event audit and role-based staging tests before declaring 100% coverage: product review moderation, coupon lifecycle, inventory/stock alerts, wishlist/price alerts, some vendor account/profile status changes, refunds/returns, course/event booking flows, service review/commission changes, and any new events added later.

## Validation status
- Source archive extracted and repackaged.
- ZIP integrity check passed.
- Maven POM XML parsed successfully.
- Edited Java files have balanced braces and targeted source checks.
- Maven compile/tests not run because Maven is unavailable in this environment.
- Browser, MongoDB integration, Android app integration, and Render smoke tests remain pending.


### CHECKOUT_SLOT_VALIDATION.md

Server validates vendor-configured slot start/end in Asia/Kolkata before saving. Existing tomorrow-only booking window retained. Checkout explains the rule. Test pickup and delivery with past dates, forged POST, wrong weekday, malformed slot and valid future slot before deployment. No Maven or browser testing performed.


### GEMINI_AI_PHASE_1_2_RELEASE_NOTES.md

# ASMJ Shoppe Gemini AI – Phases 1–2 (Website foundation + customer product search)

## Scope implemented
- Added a server-side Gemini configuration under `app.ai.gemini`.
- Added `GEMINI_AI_ENABLED`, `GEMINI_API_KEY`, `GEMINI_MODEL`, `GEMINI_BASE_URL`, `GEMINI_AI_MAX_RESULTS`, and `GEMINI_AI_MAX_PROMPT_CHARS` environment settings.
- Added a customer-facing AI Shopping Assistant page at `/ai/shop-assistant` and linked it from the homepage discovery shortcuts.
- Added `POST /api/ai/shop-search`.
- Gemini is used only to interpret a natural-language request into search terms and optional price/category filters.
- The backend performs the actual search against the existing MongoDB `products` collection through `ProductRepository`.
- Only `ProductStatus.ACTIVE` listings are eligible. Pending, rejected, and archived listings are never returned.
- Product result details and links are built from actual ASMJ Shoppe `Product` records; the assistant does not create product records or fabricate catalog results.
- If Gemini is disabled, unconfigured, or unavailable, a local query parser is used and the marketplace database search still works.
- The API key is used only by the backend and is not sent to browser code.
- The browser request sends the normal Spring Security CSRF token; existing browser CSRF protection remains enabled.

## Render configuration
Set these environment variables in the website Render service:
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<server-side Gemini API key>`
- `GEMINI_MODEL=gemini-2.5-flash` (changeable without a code edit)

Optional:
- `GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1beta`
- `GEMINI_AI_MAX_RESULTS=12`
- `GEMINI_AI_MAX_PROMPT_CHARS=1200`

Keep `GEMINI_API_KEY` secret. Do not add it to source control, browser JavaScript, Android resources, or public configuration.

## Important scope boundary
This release implements customer product discovery only. Rental, service, Tutor Connect, vendor, admin, conversation history, and Android AI flows are not yet included. They should be added in their respective phases using their existing marketplace discovery services and eligibility rules. The AI does not search Google, external stores, or public shopping websites.

## Validation status
The source archive was inspected and the implementation was added. Automated Maven compilation/tests could not be run in this environment because Maven is not installed and the repository does not include `mvnw`. Run `mvn test` locally or in the Render build pipeline before production deployment.


### GEMINI_AI_PHASE_3_TO_5_INTELLIGENT_SEARCH.md

# ASMJ Shoppe Gemini AI – Phases 3–5

## Included
- Expanded Gemini structured intent extraction for PRODUCT vs RENTAL, keywords, INR budget, vehicle seating capacity, category, ISO pickup/return dates and explicitly mentioned city.
- Deterministic local fallback for common phrases and ISO dates when Gemini is disabled or unavailable.
- Product results remain restricted to ACTIVE ASMJ Shoppe products.
- Rental results remain restricted to APPROVED vehicles that pass the existing licence/insurance eligibility check.
- Rental search can filter by minimum seating capacity and base-fare budget.
- When pickup/return dates are supplied, vehicles with overlapping CONFIRMED or IN_PROGRESS bookings are excluded. Booking confirmation still revalidates availability in the existing booking workflow.
- Search results include concise follow-up prompts and clear location limitations.
- AI assistant page shows location/follow-up guidance and an improved example prompt.

## Important data limitation
The current RentalVehicle model does not contain a verified vehicle base-city/location field. Pickup and drop locations exist on RentalBooking, not on the vehicle listing. Therefore this release does not pretend to filter vehicles by city. If a city is present in a request, the assistant explains that pickup location must be confirmed with the owner. Add a verified base-city field and vendor listing UI in a separately planned data migration before enabling city-based vehicle filtering.

## Budget meaning
Rental budget filtering currently compares the requested maximum against the listing's base fare only. The final rental estimate still depends on route distance and owner confirmation. The AI assistant labels this as indicative and does not claim a final quote.

## Deployment configuration
Existing Gemini settings are unchanged:
- GEMINI_AI_ENABLED
- GEMINI_API_KEY
- GEMINI_MODEL
- GEMINI_BASE_URL

## Validation
ZIP integrity and source-level consistency checks were performed. Maven compilation and automated tests were not run in this environment because Maven is unavailable. Run `mvn clean test` before deploying.


### GEMINI_AI_RENTAL_SEARCH_AND_LAYOUT_FIX.md

# Gemini AI marketplace search – rental coverage and layout fix

## What changed
- Added rental-vehicle intent routing to the AI marketplace search endpoint.
- Vehicle requests search the existing `rental_vehicles` collection through `RentalVehicleRepository`.
- Results are restricted to `APPROVED` vehicles that pass the existing `RentalVehicle.isEligible()` validation (including valid driver licence and insurance dates).
- Vehicle results link to the existing `/rentals/{id}/book` route; product searches continue to use the existing active-product repository query.
- Search response now identifies `PRODUCT` or `RENTAL` results and keeps both result collections explicit.
- Reworked the AI assistant page into a centered, responsive layout with separate product and rental browsing links, result cards, and mobile-friendly actions.
- Added public security matchers for the AI page and its search endpoint.
- Gemini API credentials remain server-side in environment variables.

## Configuration
- `GEMINI_AI_ENABLED=false` by default
- `GEMINI_API_KEY` (server-side Render environment variable)
- `GEMINI_MODEL=gemini-2.5-flash` by default

## Validation notes
- Source was integrated against the latest uploaded `Your-Shoppe-main (2)(4).zip` repository.
- Repository/API wiring and route names were checked against that source.
- Maven is not installed in this execution environment, so `mvn test` and a full compile could not be run here. Run `mvn test` before deploying.
- Test on a staging deployment with at least one approved rental vehicle whose driver licence and insurance validity dates are current. A listing marked APPROVED but failing `isEligible()` is intentionally excluded from customer search and booking.


## AI search entry-point restoration
- Restored a persistent “✨ AI Search” link in the shared marketplace navigation.
- Restored an “AI marketplace search” tile in the homepage quick links.
- Both links navigate to the existing `/ai/shop-assistant` route; no AI search backend behavior or permissions were changed.


### IMMERSIVE_SHOPPING_PHASE_1_2_RELEASE_NOTES.md

# ASMJ Shoppe — Immersive Shopping Experience
## Phases 1 & 2 release notes

Base: ASMJ Shoppe Phase 2.9 Global Notification Event Coverage source.

### Phase 1 — Shared visual foundation
- Added `static/css/immersive-experience.css` with reusable ASMJ Shoppe immersive design tokens for color, surfaces, borders, radii, shadows and typography hierarchy.
- Applied a consistent premium visual treatment to shared headers, search, navigation menus, form controls, panels, dashboards, cards and footers.
- Added touch-friendly interaction styling, visible keyboard focus, reduced-motion support and responsive overflow safeguards.
- Loaded the shared stylesheet from the common layout fragment so pages using the shared layout inherit the design system.

### Phase 2 — Store entrance and homepage navigation
- Refined the homepage hero into a branded storefront entrance with layered lighting, decorative architectural rings and a welcome/store-open identity strip.
- Improved the hero typography, CTA treatment and product showcase hover behavior.
- Refined primary department shortcuts into a floating department navigation surface.
- Added consistent category tile and product rail hover/scroll behavior.
- Preserved existing Thymeleaf routes, model attributes, product data, advertising slots, forms and security/CSRF behavior.
- Added the shared stylesheet explicitly to the homepage because it uses a standalone document rather than the shared layout head.

### Mobile and accessibility
- Added mobile-specific storefront spacing, compact welcome strip and touch-oriented layouts.
- Included `prefers-reduced-motion` handling and keyboard focus styling.
- Existing mobile navigation drawer and its JavaScript were not replaced.

### Not changed
- No controller, service, repository, database schema, API, authentication, authorization, payment, order, vendor commission, Tutor Connect, rental or deployment logic was intentionally changed.

### Validation
- ZIP integrity and POM XML validation performed after packaging.
- Template edits were checked for expected stylesheet and class references.
- Maven compile, browser testing, mobile device testing, MongoDB integration and Render deployment were not run in this environment. Please validate these before production deployment.


### MARKETPLACE_PHASE_7_8.md

# Website phases 7–8: storefront navigation and release readiness

- Public navigation has one shopping-first link row. Legacy public menus are consolidated under More services; role-specific workspace menus remain.
- Homepage removes the duplicate category strip, retains product category tiles and product rails, moves secondary modules into a collapsed disclosure, and places seller invitation before secondary content.
- Privacy link remains in header, mobile drawer, registration and footer.
- Category shortcuts use the existing public catalogue filters.

## Deployment verification
1. Run Maven tests and compile against the actual production source.
2. Verify desktop at 1024, 1280 and 1440 pixels, and mobile at 375 and 768 pixels.
3. Verify drawer opens, closes, focus is usable, and all workspace links remain available.
4. Verify catalogue category filters and product detail/cart/checkout flows.
5. Verify registration privacy checkbox is required and privacy link opens.
6. Verify payment proof authorization and atomic inventory updates before production use.

This change does not implement Android or replace the existing payment/stock security review.


### MEASURED_PRODUCT_WEBSITE_PHASE_1_2.md

# Website phase 1–2: measured products and bulk discount preview

Base: ASMJ_Shoppe_Tutor_Connect_Study_Help_Direct_Answer_Fix.zip supplied earlier. This is not verified as the latest Render deployment.

Implemented:
- Product measurement unit (GRAM/MILLILITRE), integer base-unit stock, minimum quantity, increment and one optional vendor-configurable discount slab.
- Existing products remain piece-based when measurement unit is null.
- Vendor create/edit form supports the new settings. Price is per kg/litre for measured products.
- Server-side quote endpoint calculates subtotal, discount and total with BigDecimal.
- Product detail preview uses the server quote. Catalog and detail prevent incorrect legacy cart additions for measured products.
- Vendor list shows unit and stock labels.

Not implemented: measured checkout/cart/order/inventory decrement, multiple discount slabs, bill/payment chat, receipts, payment audit history, admin reporting or Android. Measured products cannot yet be purchased through the legacy cart; do not advertise this as production-ready ordering.

Validation: isolated javac pricing tests with a Product stub passed (2 L at ₹180 with 5% discount = ₹342, 500 ml = ₹90, invalid increment and excess stock rejected). Full Maven/Spring, Thymeleaf/browser, MongoDB and Render tests not run. Maven and wrapper unavailable in this environment.


### PHASES_3_5_RELEASE_NOTES.md

# ASMJ Shoppe – Immersive Shopping Experience: Phases 3–5

## Phase 3 – Product discovery and product details
- Refined catalogue heading, search panel, result header and product-card presentation.
- Added consistent product imagery surfaces, hover feedback and responsive product grid.
- Refined product detail image, information panel, price, purchase panel and review section.

## Phase 4 – Cart and checkout
- Refined cart item and summary surfaces, empty-cart experience and checkout hierarchy.
- Improved checkout step indicator, fulfilment/payment choice presentation and sticky desktop summary.
- Kept existing forms, field names, actions, validation and payment choices unchanged.

## Phase 5 – Order confirmation journey, tracking and customer orders
- Refined order tracking summary and timeline presentation.
- Improved customer order cards, status presentation and action wrapping.
- Existing order status history, invoices, cancellation/review/payment actions remain rendered by existing templates.

## Implementation notes
- Added one dedicated stylesheet: `static/css/immersive-shopping-phases-3-5.css`.
- Loaded it only on the six relevant customer journey templates.
- No controller, service, repository, database, API, authentication, payment or order business-rule changes.
- No existing routes or Thymeleaf data bindings were intentionally changed.

## Validation status
- ZIP integrity verified.
- Maven compilation/tests not run in this environment.
- Browser/mobile testing and Render deployment remain pending.
- After deployment, hard-refresh the browser (Ctrl+F5) to fetch stylesheet version v1.


### PHASES_6_8_RELEASE_NOTES.md

# ASMJ Shoppe – Immersive Shopping Experience: Phases 6–8

## Phase 6 – Vendor workspace
- Applied a consistent workspace visual system to vendor pages: products, orders, inventory, fulfilment, customers, commissions, advertising, coupons, reviews, complaints, rewards and rental management.
- Improved workspace headings, panels, tables, forms, actions, status labels and responsive layouts.

## Phase 7 – Admin workspace
- Applied the same visual language to admin management pages, including approvals, vendors, products, orders, commissions, reports, accounts, complaints, advertising, rental and Tutor Connect administration.
- Kept administrative controls and role restrictions in existing templates.

## Phase 8 – Tutor Connect, rentals and services
- Extended the shared design layer through the common layout to Tutor Connect pages.
- Applied workspace styling to rental and service provider/customer pages.
- Preserved existing module-specific layouts, Jitsi integration, booking workflows and business rules.

## Implementation
- Added `static/css/immersive-workspaces-phases-6-8.css`.
- Linked it through the shared layout and standalone vendor/admin/rental/service pages.
- No Java controllers, services, repositories, database models, API contracts, security rules, payment rules, or booking rules intentionally changed.
- CSS uses responsive breakpoints and reduced-motion support.

## Validation
- ZIP integrity and stylesheet references checked.
- Maven compilation/tests not run.
- Role-based browser testing, mobile testing, and Render deployment remain pending.
- Hard-refresh after deployment (Ctrl+F5).


### PHASE_11_SHOPPING_FIRST_HOMEPAGE_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 11 Shopping-First Homepage

## Implemented
- Reworked the homepage discovery flow to put product shopping and category discovery ahead of the broader super-app directory.
- Added a visual "Shop by interest" navigation row for daily essentials, electronics, fashion, home/kitchen, stationery, local services, vehicle rentals and Tutor Connect.
- Added a real-data "Products under ₹499" shelf. The section only appears when active products priced at or below ₹499 exist; it does not invent discounts or crossed-out MRP.
- Added a "Recently added products" shelf using active product listings.
- Product cards link to the existing product detail route and show the real listing image, category, seller and price.
- Added bounded pageable product retrieval for the homepage (12 latest active listings; up to 40 latest active listings scanned for the under-₹499 shelf).
- Preserved existing global navigation/search, AI marketplace search, advertising slots, local promotion PIN filter, super-app discovery, services categories, contact form and seller CTA.
- Added responsive horizontal product rails and category tiles for desktop, tablet and mobile.
- Removed duplicate winter stylesheet inclusion and bumped homepage CSS cache version.

## Guardrails
- No fabricated ratings, discount percentages, stock promises, delivery estimates or bestseller claims.
- Only ACTIVE products are shown.
- Existing product detail and catalogue routes are reused.
- No database schema or Android API changes.

## Validation
- Static source checks and POM XML parsing passed.
- ZIP integrity verified after packaging.
- Maven compilation, browser testing, image loading, mobile device testing and live database checks were not run in this environment. Run `mvn clean test` and test homepage rendering with active products and with an empty catalogue before deployment.


### PHASE_12_HOMEPAGE_LAYOUT_FIX_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 12 Homepage Layout and Duplication Fix

## Changes
- Simplified the primary quick-links bar to three distinct entry points: Shop products, Discover shops, and AI marketplace search.
- Restricted "Shop by interest" to shopping-oriented product categories; removed repeated links to Local services, Vehicle rentals and Tutor Connect. Those destinations remain available in the Explore ASMJ Shoppe section.
- Renamed the separate services panel to "Popular service categories" and clarified its purpose as category-level service shortcuts.
- Corrected desktop width behavior for the primary quick links and service-category section, using centered responsive widths and explicit box sizing.
- Changed category tile layout to auto-fit the available number of shopping categories.
- Added tablet/mobile layout rules for the quick links, shopping category strip and service tiles.
- Bumped homepage CSS cache version to v93 so browsers request the updated styles.

## Preserved
- Existing service category routes, rentals, Tutor Connect, AI search, product shelves, advertising placements, contact form, seller CTA and marketplace navigation.
- Existing controllers, repository queries, product data and APIs unchanged.

## Validation
- Static checks confirm no service/rental/tutor links remain duplicated in the quick-links and shopping-category sections.
- Responsive CSS and POM XML checks passed.
- Maven compilation and browser/device testing were not run. Deploy and hard-refresh the homepage (Ctrl+F5) to verify the CSS update.


### PHASE_13_CATEGORY_NAVIGATION_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 13: Working Product Category Navigation

## Fix
- The five homepage "Shop by interest" tiles now link to category-specific product results instead of the unfiltered `/products` catalogue.
- Added semantic category filters to the existing public product catalogue route:
  - Daily essentials: grocery, food, essentials, household and personal-care terms.
  - Electronics: electronics, mobile, computer, accessories and gadget terms.
  - Fashion: clothing, apparel, footwear and related terms.
  - Home & kitchen: home, kitchen, furniture, decor and appliance terms.
  - Stationery: stationery, books, notebooks, office and school-supply terms.
- Matching uses the product's existing category name, subcategory, product name and description, and only includes ACTIVE products.
- Existing exact `categoryId`, subcategory and text-search filters remain supported.
- The catalogue heading now identifies the selected homepage category and displays a category-specific empty state when no matching products are currently listed.
- No database schema, new collection, API contract or Android changes.

## Important behavior
- Category labels are semantic groups, not newly created admin master-data categories. Products are matched using their existing listing fields.
- If a seller's category metadata is missing or uses unrelated wording, a product may not appear under the semantic tile; admin-managed category-ID mapping can be added later if required.

## Validation
- Static source assertions and POM XML parsing passed.
- ZIP integrity verified.
- Maven compilation, MongoDB integration tests and browser click-through tests were not run. Test each homepage tile against representative ACTIVE listings before deployment.


### PHASE_14_SELECTED_CATEGORY_DISPLAY_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 14: Preserve Selected Category in Catalogue

## Fix
- The category dropdown now displays the selected homepage category (for example, Fashion) instead of continuing to display "All categories".
- The semantic category key is retained as a hidden query parameter when the customer submits a product search, so the selected category remains active after searching.
- If the customer manually changes the category dropdown to an admin-managed category, the homepage semantic category parameter is cleared to avoid unexpectedly combining two category filters.
- Existing category ID selection, subcategory loading and text search behavior are preserved.
- Added a server-side display label for the five homepage semantic category keys.
- Bumped catalogue CSS version to v94.

## Validation
- Static checks verify selected-category display, query preservation, and clearing semantic category on manual category change.
- POM XML parsed and ZIP integrity verified.
- Maven compilation and browser testing were not run. Verify the Fashion tile, type a search term, submit, and confirm the dropdown still shows Fashion and results remain filtered.


### PHASE_15_AI_VEHICLE_SEARCH_IMPROVEMENT_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 15: AI Vehicle Search Intent and Empty-State Improvement

## AI search matching
- Expanded generic travel/request wording ignored by vehicle listing text matching: "travel", "travelling/traveling", "trip", "journey", "going", "take", and similar conversational terms no longer become mandatory words in a vehicle listing description.
- This allows a request such as "need a vehicle to travel" to behave like a broad vehicle request, returning all eligible approved vehicles unless the customer specifies a real constraint such as car/SUV/bike, seating, budget, category or dates.
- Existing approval, eligibility, confirmed/in-progress booking overlap, seat, fare and category filters remain in place.

## Search result experience
- Fixed the contradictory empty-result screen shown in the supplied screenshot.
- When no matching listings are returned, the page now shows a clear empty state and a relevant Browse rental vehicles / Browse products link.
- Follow-up prompts (such as asking for pickup/return dates) are now displayed only when there are actual matching listings to continue with.
- Location caveat remains visible when the customer supplies a city because current vehicle listings do not expose a verified base-city field.

## Preserved
- Existing `/api/ai/shop-search` endpoint, response contract, Gemini interpreter, listing URLs and Android APIs.
- No database schema or collection changes.

## Validation
- Static source checks and POM XML parsing passed; ZIP integrity verified.
- Maven compilation, Gemini API testing, MongoDB integration testing and browser tests were not run.
- Before deployment run `mvn clean test`; test "need a vehicle to travel", "need a car", "need a 7-seater SUV under ₹3000", and a request with no eligible listings.


### PHASE_16_AI_SEARCH_DUPLICATE_SET_FIX_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 16: AI Vehicle Search Runtime Exception Fix

## Root cause
- `MarketplaceShopSearchService.matchesVehicle()` constructed a `Set.of(...)` stop-word set containing the string `transport` twice.
- Java immutable `Set.of` throws `IllegalArgumentException: duplicate element` when any value is repeated, which caused `/api/ai/shop-search` to fail for vehicle searches.

## Fix
- Removed the duplicate `transport` entry while retaining the original generic transport stop-word.
- Preserved travel-intent stop words (`travel`, `travelling`, `traveling`, `trip`, `journey`, `going`, `get`, `take`) introduced in Phase 15.
- Preserved vehicle matching behavior: generic vehicle requests can return all eligible approved vehicles; specific vehicle terms and existing seat, budget, category and booking-overlap checks remain active.

## Validation
- Checked all `Set.of(...)` literal groups in `MarketplaceShopSearchService` for duplicate string entries; none remain.
- Confirmed the travel-intent terms and generic-vehicle fallback remain present.
- POM XML parsed and ZIP integrity verified.
- Maven compilation, live Gemini requests and MongoDB integration tests were not run. Run `mvn clean test` before deployment and retest `/api/ai/shop-search` with "need a vehicle to travel".


### PHASE_17_AI_VEHICLE_ASSIST_INTENT_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 17: AI Vehicle Search Conversational Intent Fix

## Issue observed
The customer searched "assist me on vehicle", but the AI returned no matching rental vehicles. The phrase contains conversational words that are not vehicle types and should not be treated as listing keywords.

## Changes
- Added vehicle-search term normalization to ignore conversational filler such as assist, assistance, help, support, guide, on, about and regarding.
- Kept meaningful vehicle type words such as sedan, SUV, car, bike, van and bus as matching constraints.
- Applied the normalization after Gemini interpretation as well as when the local fallback parser is used.
- Expanded local fallback keyword cleanup to remove common assistance phrases and prepositions.
- Added JUnit tests for "assist me on vehicle", "help me find a vehicle to travel", "need a vehicle for a trip", and retention of sedan/SUV keywords.
- Existing approved/eligible vehicle checks, seating, price, category and booking-overlap filters remain unchanged.

## Validation
- Static checks confirm the normalizer is used and test cases are present.
- No duplicate string literals remain in Set.of groups in the touched service.
- POM XML parsed and ZIP integrity verified.
- Maven tests were not executed in this environment. Run `mvn clean test` before deployment.


### PHASE_18_AI_DESTINATION_KEYWORD_FIX_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 18: AI Vehicle Destination Search Fix

## Issue
A request such as "help me find a vehicle to travel to Bangalore" returned no results because the destination city could leak into Gemini's `keywords` and be treated as a required word in the vehicle listing description.

## Changes
- Vehicle search now removes the separately interpreted `location` from matching keywords before filtering listings.
- Added a defensive cleanup for trailing destination phrases such as "to Bangalore", "in Bhubaneswar" or "near Cuttack" if the city is accidentally included in Gemini's keywords.
- Extended the local fallback interpreter to recognize "to <city>" as a destination, while excluding common travel verbs such as "travel" and "going" from being mistaken for cities.
- Added JUnit cases for city names present in the location field and city names leaked into the keywords.
- The city is still not used as a vehicle base-city filter because the current rental vehicle listing model has no verified base-city field. The location remains a pickup/destination note for the user to confirm with the vehicle owner.
- Existing vehicle subtype, seats, price, approval, eligibility and booking-overlap filters are preserved.

## Validation
- Static assertions, duplicate Set.of checks and POM XML parsing passed.
- ZIP integrity verified.
- Maven/JUnit execution and live Gemini/Render testing were not run. Run `mvn clean test` and test "help me find a vehicle to travel to Bangalore", "need a vehicle to travel", and "need a sedan in Bhubaneswar".


### PHASE_1_2_VISUAL_CORRECTION_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 1 & 2 Visual Correction

## Feedback addressed
- Corrected the homepage section width and alignment system so the shopping, marketplace discovery, popular services, and how-it-works sections share a consistent centered content width.
- Explicitly corrected the Popular service categories section geometry, heading alignment, and full-width category grid.
- Increased visual distinction between homepage sections using consistent storefront surfaces, spacing, card treatment, and responsive layouts.
- Refined Shop by interest category tiles and product rails.
- Added tablet and mobile breakpoints for service categories and homepage sections.
- Bumped the immersive stylesheet cache version to v2.

## Scope and preservation
- CSS and homepage stylesheet reference only; no controller, service, repository, database, API, payment, security, or business-rule changes.
- Existing routes and Thymeleaf data bindings are preserved.

## Validation
- ZIP integrity verified.
- Maven compilation and live browser/device tests were not run. Deploy to staging and hard-refresh (Ctrl+F5) to verify the rendered result.


### PHASE_2_UNIFIED_DASHBOARD_NOTES.md

# ASMJ Shoppe — Phase 2 Unified Dashboard Foundation

## Scope
Website-only dashboard foundation. Android source and mobile APIs are unchanged.

## Changes
- Added a shared role-aware workspace command bar to the existing dashboard template.
- Added notification and account-settings shortcuts using existing `/notifications` and `/settings` routes.
- Added role-specific quick navigation for customer, approved vendor, and admin workspaces.
- Added dashboard role/subtitle model attributes to the existing dashboard controller handlers.
- Added responsive dashboard foundation styling, including compact mobile navigation, cards, hover states, and reduced-motion handling.
- Preserved existing role redirects, vendor approval checks, dashboard metrics, module links, forms, and business workflows.

## Database/API impact
- No MongoDB schema or collection changes.
- No new API endpoints.
- No Android changes.

## Verification performed
- Confirmed the source archive is readable and the referenced notification/settings routes exist in the source.
- Confirmed the dashboard template contains all three role-specific quick-navigation branches.
- Confirmed the Maven project descriptor remains present.

## Not verified
- Maven compilation and automated tests were not run because Maven and a Maven wrapper are not available in this environment.
- Live browser rendering, role-by-role login, and Render deployment have not been performed.

## Suggested local validation (Windows)
From the `Your-Shoppe` project directory:

```powershell
mvn clean test
mvn spring-boot:run
```

Then sign in separately as customer, approved vendor, and admin. Confirm the correct role chip and quick links appear, notifications and settings open, and all existing dashboard actions still work.


### PHASE_5_ADMIN_DASHBOARD_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 5 Admin Dashboard

## Delivered
- Expanded the shared admin dashboard with cross-marketplace operational metrics.
- Added pending service-provider and service-listing counts, plus active service-booking workflow count.
- Added rental vehicle approval queue and rental booking total.
- Added tutor applications awaiting admin review.
- Added pending/submitted advertising payment and shop-ad review indicators.
- Added unresolved complaint count and a recent unresolved complaint list.
- Retained existing vendor onboarding, marketplace order/product/review metrics and existing admin navigation.

## Implementation
- Reuses existing repositories and MongoDB documents; no new collection or schema migration.
- Existing admin pages remain the action destinations; dashboard cards are summary/navigation only.
- Complaint preview is ordered by creation time descending.
- No production data or deployment configuration was changed.

## Verification status
- Maven POM XML parsing and static source/template binding checks passed.
- ZIP integrity check passed.
- Maven compilation and browser/live deployment tests were not run in this environment.
- Some dashboard counts use repository `findAll()` and in-memory filtering; consider dedicated count queries/pagination in the later performance phase as data volume grows.


### PHASE_6_UNIFIED_NOTIFICATIONS_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 6 Unified Notifications

## Delivered
- Added category filters to the notifications page for orders, approvals, complaints, rental activity, advertising, shop advertisements, driver updates and emergency requests.
- Added a visible notification category label to each item.
- Added a clear empty state for filtered categories and a link back to all notifications.
- Preserved the authenticated header notification bell and unread badge (the existing CurrentUserAdvice already supplies the count for signed-in users).
- Extended secure notification destinations for rental bookings, rental vehicles, rental driver profiles and shop advertisements. Existing ownership checks remain mandatory.
- Added visible success, error and informational feedback to the notifications page.
- Corrected Mark all as read so it processes every unread notification for the user, not only the latest 100.
- Added a repository query for all unread notifications. Existing notification documents remain unchanged.

## Security
- Notification records are fetched by recipient user ID.
- Opening a notification first verifies that the signed-in user owns the notification.
- Linked order, complaint, approval, campaign, rental and advertisement records are checked against the current user's role and ownership before redirecting.
- Driver trip details are directed to the existing driver app workflow; no nonexistent website driver page is linked.

## Scope and limitations
- Existing target types with no website action page remain informational and return to the notifications list.
- The page continues to show the latest 100 notifications, matching the existing repository contract.
- No new MongoDB collections or schema migrations.
- No changes to Android app APIs or deployment configuration.

## Verification
- Static source/template binding checks and POM XML parsing passed.
- ZIP integrity check passed.
- Maven compilation and browser/live deployment testing were not run because Maven is unavailable in this environment.


### PHASE_7_UNIFIED_SEARCH_RELEASE_NOTES.md

# ASMJ Shoppe – Phase 7 Unified Marketplace Search

## AI vehicle-search relevance fix
- Fixed generic vehicle requests such as "need a vehicle" so the word "vehicle" is treated as rental intent rather than a literal subtype that must appear in every listing.
- Generic vehicle requests now return all eligible, approved vehicle listings (subject to existing seating, base-fare, category, and booking-date filters).
- Added synonym groups for common vehicle wording:
  - Car / automobile / auto / sedan / SUV / hatchback
  - Bike / motorbike / motorcycle / scooter / two-wheeler
  - Taxi / cab, van / minivan, bus / coach
- Removed common conversational filler and rental-action words from vehicle text matching so phrases such as "I need a car", "hire a car", and "looking for a bike" do not become overly restrictive.
- Kept the existing approval and eligibility checks, confirmed/in-progress booking overlap exclusion, price/seating/category filters, result limits, result DTOs, and booking URLs unchanged.
- Updated the Gemini interpretation guidance to explicitly classify generic vehicle/transport requests as RENTAL.

## Existing search behavior preserved
- Existing `/api/ai/shop-search` endpoint and `/ai/shop-assistant` page are unchanged.
- Product search still uses ACTIVE products.
- Rental search still uses APPROVED vehicles that pass `RentalVehicle.isEligible()`.
- No database schema, collection, migration, API response shape, or Android UI changes.

## Validation
- Source archive integrity checked before extraction.
- Java source-level checks and POM XML parsing performed.
- Maven compilation and live Gemini/staging tests were not run in this environment. Run `mvn clean test` in the project before deployment and verify with real approved, eligible rental listings.


### PHASE_8_9_ANALYTICS_SECURITY_RELEASE_NOTES.md

# ASMJ Shoppe – Phases 8 & 9: Analytics, Reporting, Security & Performance

## Phase 8 – Dashboard analytics and reporting
- Expanded the existing admin Marketplace Reports page with daily verified completed-sales trend, order-status breakdown, and payment-method breakdown.
- Preserved existing date filtering, sales, receipts/refunds, commission, vendor, product, and CSV export metrics.
- Sales trend is grouped by order creation date in Asia/Kolkata, and uses the same verified/completed sales inclusion rule as the existing completed sales metric.
- Added explicit explanatory copy so admins can distinguish order-date sales from vendor-recorded payment/refund transaction dates.
- Retained the existing admin-only report routes and existing CSV export formats.

## Phase 9 – Security, performance and usability
- Replaced report-wide order `findAll` + in-memory date filtering with a date-bounded Mongo repository query.
- Replaced report-wide commission ledger loading with a bounded week-start date query.
- Standardized report date boundaries to Asia/Kolkata to avoid server timezone drift.
- Limited report and CSV export windows to 366 days; invalid/reversed/oversized export requests return HTTP 400.
- Retained role protection for `/admin/**` (ADMIN only), CSRF for browser forms, and existing security headers.
- Retained CSV formula-injection mitigation and CSV quoting/UTF-8 BOM.
- No database schema, collection, API response, mobile API, or Android UI changes.

## Validation and deployment notes
- Source-level assertions, repository/controller wiring checks, POM XML parse, and ZIP integrity check performed.
- Maven compilation, MongoDB integration tests, browser accessibility checks, and live deployment tests were not run in this environment.
- Before deployment run `mvn clean test`, then verify `/admin/reports` as ADMIN and confirm non-admin accounts receive access denied. Test both CSV exports with short and oversized date ranges.


### PRODUCT_MARKETPLACE_DASHBOARDS.md

Customer and vendor dashboard templates reorganized for shopping. Existing routes and metrics retained. Additional services/rentals remain available in collapsible sections. Admin dashboard unchanged. Browser, Maven and Render verification not performed.


### RESUME_PHASE_1_TO_3_RELEASE_NOTES.md

# ASMJ Shoppe Resume Builder — Phases 1–3

Base: latest supplied `Your-Shoppe-main (3)(1).zip` repository.

## Phase 1 — Resume foundation
- Added MongoDB `career_resumes` collection via `ResumeProfile` and `ResumeProfileRepository`.
- Added authenticated resume list, create, edit and delete routes under `/careers/resumes`.
- Every read, update and delete is scoped to the authenticated principal email; the owner is assigned server-side on create.
- Added Careers menu links. Anonymous users are sent through the protected create route so Spring Security can retain the requested destination.

## Phase 2 — Guided profile and templates
- Added Classic, Modern, Creative and Fresher template choices.
- Added personal, education, experience, skills, projects, certifications, achievements and languages fields.
- Added optional JPG/PNG/WEBP photograph upload (5 MB limit inherited from the existing Cloudinary image service), stored in the `asmj-marketplace/resumes` folder.
- Freshers can leave experience blank and use education/projects first.

## Phase 3 — Gemini writing assistance
- Added `ResumeAiService` using the existing Gemini configuration (`GEMINI_AI_ENABLED`, `GEMINI_API_KEY`, `GEMINI_MODEL`).
- Supports improvement of headline, summary, experience, skills and projects after the resume has been saved once.
- Prompt explicitly prohibits invented employers, dates, qualifications, metrics, achievements, certifications or skills.
- Original user content is preserved if Gemini is unavailable; user must review the generated suggestion.

## Routes
- `GET /careers/resumes`
- `GET /careers/resumes/new`
- `POST /careers/resumes`
- `GET /careers/resumes/{id}/edit`
- `POST /careers/resumes/{id}`
- `POST /careers/resumes/{id}/ai-improve`
- `POST /careers/resumes/{id}/delete`

## Configuration
No new environment variable is required. Gemini must already be configured in Render. Photograph upload requires the existing Cloudinary environment variables.

## Scope boundary
PDF/DOCX export, live rendered resume preview, job-description tailoring, resume versioning and Android integration are not part of Phases 1–3; they can be delivered in later phases.

## Validation
ZIP integrity and source-level checks were performed. Maven compilation/tests were not run in the build environment because Maven is unavailable; run `mvn clean test` before deploying.


### RESUME_PHASE_4_TO_5_RELEASE_NOTES.md

# ASMJ Shoppe Resume Builder — Phases 4–5

Base: supplied ASMJ Shoppe Resume Builder Phases 1–3 package.

## Phase 4 — Live preview
- Added owner-protected preview route `/careers/resumes/{id}/preview`.
- Preview renders the saved resume using its selected template family and optional profile photograph.
- Added responsive preview actions and browser print support.

## Phase 5 — Export
- Added PDF download using OpenHTMLtoPDF.
- Added editable DOCX download using Apache POI.
- Exports are generated from the authenticated owner's saved resume only.
- PDF output uses a self-contained print template and does not fetch remote images; profile photograph appears in the browser preview but is omitted from generated PDF/DOCX in this release.

## New routes
- `GET /careers/resumes/{id}/preview`
- `GET /careers/resumes/{id}/download.pdf`
- `GET /careers/resumes/{id}/download.docx`

## Dependencies
- `com.openhtmltopdf:openhtmltopdf-pdfbox:1.0.10`
- `org.apache.poi:poi-ooxml:5.4.1`

## Security
All preview/export routes load the resume through `findByIdAndOwnerEmail`; a user cannot export another user's resume by changing the URL.

## Validation
ZIP integrity and source-level checks completed. Maven compilation/tests were not run in this environment. Run `mvn clean test` before deployment.


### SAME_DAY_SLOT_RULE.md

Same-day pickup and delivery are allowed. Slot end must be at least one hour after current Asia/Kolkata time; already-started slots are allowed if they meet that cutoff. Server remains authoritative. Future dates, weekday and capacity checks retained. Full Maven/browser testing not performed.


### TUTOR_CONNECT_AI_LEARNING_HISTORY_RELEASE_NOTES.md

# ASMJ Shoppe Tutor Connect – AI Learning History Enhancement

## Implemented
- Added MongoDB-backed parent-owned learning conversations.
- Saved learner, subject, question, AI answer, title and timestamps.
- Added searchable learning history on the AI Study Help page.
- Added conversation transcript reopening and contextual follow-up questions.
- Follow-up requests include recent saved conversation context (up to the latest eight turns).
- Added parent-owned conversation deletion.
- Enforced guardian ownership and current learner consent before AI requests.
- Uploaded image bytes are not persisted; image question text and answer are saved.

## Preserved
- Existing Gemini integration and AI safety prompt.
- Existing learner profile and guardian consent checks.
- Existing camera capture and image upload.
- Existing Tutor Connect routes outside the Study Help page.

## Files added
- `TutorAiLearningConversation.java`
- `TutorAiLearningConversationRepository.java`
- `TutorAiLearningHistoryService.java`

## Files updated
- `TutorStudyHelpService.java`
- `TutorConnectPortalController.java`
- `templates/tutor/study-help.html`

## Validation status
- ZIP integrity and source-level structural checks only.
- Maven compilation/tests not run.
- MongoDB, Gemini, browser, Android and Render tests remain pending.


### TUTOR_CONNECT_AI_STUDY_HELP_CONSOLIDATED_FIX.md

# Tutor Connect AI Study Help – Consolidated Layout and Teaching Fix

Based on the uploaded `ASMJ_Shoppe_Tutor_Connect_Approved_Chat_Design(1).zip`.

## Root causes addressed

1. The chat was still constrained by Bootstrap's `.container` max-width. The Study Help page now overrides that width responsively, up to 1280px on desktop.
2. The previous Markdown renderer was double-escaped: its regular expressions were matching literal backslashes rather than Markdown markers, and its newline splitting was incorrect. The renderer has been corrected and exercised against a sample answer containing headings, bold text, lists, and inline dollar-delimited math.
3. Gemini's prior prompt allowed broad conversational/story-style answers and did not require a predictable teaching structure. It now requests concise, age-appropriate explanations with a short objective, numbered steps, a standalone final answer, and a short practice question (except simple factual follow-ups).
4. Gemini math output is normalized to plain school notation. Inline/display dollar delimiters and common TeX wrappers/commands are removed or converted to readable arithmetic symbols.

## Preserved

- Existing Study Help route and form POST flow.
- Saved conversation IDs and same-chat follow-ups.
- Guardian/learner ownership and consent checks.
- Image upload and camera capture fields/controls.
- Existing learning history persistence and context retrieval.
- Existing site header/navigation and shared layout.

## Validation performed

- ZIP integrity check passed.
- All three inline JavaScript blocks passed `node --check`.
- Markdown renderer smoke test passed for heading, bold, list, and `$15$` normalization.
- Extracted Java math-normalization method compiled with `javac` and passed inline-dollar and TeX-array smoke tests.

## Not performed

- Full Maven/Spring Boot compilation (Maven and Maven wrapper are not available in this environment).
- Live Gemini API test.
- Browser visual test against Render, mobile device test, MongoDB test, or production deployment.

Deploy to a staging/Render preview first and test the same existing conversation with a new arithmetic question and a follow-up.


### TUTOR_CONNECT_AI_STUDY_HELP_FORMATTING_FOLLOWUP.md

# Tutor Connect Study Help – Formatting Follow-up

This update is based on the user's latest Render screenshot after the consolidated layout repair.

## Screenshot findings
- The chat now fills the central page width; the earlier half-screen layout problem is materially improved.
- AI responses still appear as a single unformatted paragraph. The model emitted a heading and section labels inline rather than on separate lines.
- The AI declined the user's explicit request for a table. This was caused by the previous system prompt explicitly prohibiting Markdown tables.

## Corrections in this update
- Prompt now requires headings, each step, calculations, final answer and practice question to be separated by line breaks.
- Explicit table requests must be honoured with a Markdown table; multiplication tables use Number, Calculation and Answer columns.
- The browser Markdown renderer now supports pipe-delimited Markdown tables and formats them as responsive HTML tables.
- Renderer separates common inline section labels (What we need to find, Step N, Final Answer, Try it) so legacy/poorly line-broken answers are more readable.
- Added styling for readable, horizontally scrollable tables on small screens.

## Preserved
- Existing conversation persistence and follow-up workflow.
- Existing guardian/learner ownership and consent validation.
- Existing camera and image upload flow.
- Existing site navigation and the previously corrected chat layout.

## Validation
- All three inline JavaScript blocks pass `node --check`.
- Renderer smoke test passed for heading, section label, Markdown table, and final answer.
- Standalone Java math-normalizer compilation/smoke test passed.
- ZIP integrity passed.

## Not performed
Full Maven/Spring compilation, live Gemini request, browser/Render deployment test, Android test, and MongoDB integration test remain unverified.


### TUTOR_CONNECT_CLASSROOM_UI_UPDATE.md

# Tutor Connect classroom UI update

## Changes
- Redesigned the classroom overview and agreement classroom detail pages with responsive cards, clearer hierarchy and mobile-friendly actions.
- Scheduled sessions now show an explicit formatted weekday, date and 12-hour start time (for example: Saturday, 19 Dec 2026 · 05:00 PM).
- The overview provides a visible Join online class action for online sessions with a meeting URL.
- The agreement detail retains scheduling, attendance, whiteboard, learning work and submission workflows.
- Join action continues through the authenticated ASMJ Shoppe join endpoint; it does not expose the raw Jitsi URL in page markup.
- No changes to Jitsi recording policy or booking/agreement business rules.

## Verification
- Source ZIP structure retained.
- Maven compilation was not run because Maven is unavailable in the build environment.
- Deploy to a test environment and verify using both the assigned tutor and parent/student accounts.


### TUTOR_CONNECT_PHASE_1_STUDY_HELP_NAVIGATION_RELEASE_NOTES.md

# ASMJ Shoppe – Tutor Connect Phase 1: Study Help Navigation Foundation

## Scope completed
- Removed the general marketplace "AI Search" entry from the shared desktop navigation.
- Replaced it with a customer-only "Study Help" entry pointing to `/tutor-connect/study-help`.
- Replaced the homepage AI marketplace search shortcut with a customer-only Study Help shortcut. Anonymous visitors see a "Find a tutor" shortcut instead.
- Added an AI Study Help entry inside the existing Tutor Connect navigation and Explore All menu.
- Added the protected Tutor Connect Study Help landing page with a responsive introduction to planned study support: questions, explanations, practice/revision and image-based homework.
- Connected the page to existing Tutor Connect destinations: classroom, learner profiles and tutor directory.
- Study Help route requires `ROLE_CUSTOMER` and uses the existing Tutor Connect enabled/disabled setting.
- The page clearly states that AI question-answering is not enabled yet; no fake AI response or nonfunctional chat box is shown.

## Marketplace AI retirement
- The old `/ai/shop-assistant` browser page now redirects to `/products`, so general shoppers are returned to normal catalogue search.
- The existing `/api/ai/shop-search` endpoint and response contract are retained for compatibility; no mobile/API contract was removed.
- No marketplace search database, rental logic, Tutor Connect API or Android implementation was changed.

## Next Tutor Connect phases
1. AI question-answering with class/subject-aware explanations.
2. Image capture and homework upload.
3. Persistent conversations and learning history.
4. Practice quizzes and progress.
5. Parent/teacher review and classroom integration.
6. Android Study Help experience.
7. Safety, consent, usage limits and release testing.

## Validation
- Static checks confirm removal of the marketplace AI navigation links, Study Help route exposure, customer-role protection, and legacy API preservation.
- POM XML parsed successfully; ZIP integrity verified.
- Maven compilation, browser testing and live deployment tests were not run. Run `mvn clean test` and verify customer, vendor and anonymous navigation after deployment.


### TUTOR_CONNECT_PHASE_2_1_AI_DIAGNOSTICS_IMAGE_QUESTIONS_RELEASE_NOTES.md

# Tutor Connect Study Help – Phase 2.1

## Included
- Added diagnostic Gemini error handling for HTTP 400/401/403/404/429/5xx responses.
- Server logs now record the Gemini HTTP status and a bounded, sanitized response body; API keys are not logged.
- Parent-facing messages distinguish likely model/request configuration, authentication/access, quota/rate-limit and temporary provider failures.
- Added optional image upload to the existing Study Help question form.
- Supports JPG, PNG and WebP images up to 5 MB, with mobile camera capture hint and existing gallery/file selection.
- Gemini receives the image as inline image data together with the learner's question; image-only submissions are supported.
- Retains authenticated parent account, learner ownership and current guardian-consent checks.
- Does not persist the question, answer or uploaded image as Learning History in this phase.

## Render configuration
Existing application defaults supply the Gemini base URL. No `GEMINI_BASE_URL` variable is required unless the endpoint is intentionally overridden.

Expected environment variables:
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<secret key>`
- `GEMINI_MODEL=gemini-2.5-flash` (or a model currently enabled for the API key)

## Testing
ZIP integrity and source/static checks performed. Maven compilation and live Gemini image/text requests were not run in this environment. After deployment, test a text-only question, a clear textbook image, an unsupported image type, an image over 5 MB, and inspect Render logs for any returned Gemini HTTP status.
\n\nPhase 2.2 correction: default Gemini model updated to gemini-3.5-flash-lite following the provider's HTTP 404 notice. Image UI now presents separate Take a photo (camera capture) and Choose an image (gallery/file picker) actions; backend accepts either upload field and sends image data to Gemini.\n


### TUTOR_CONNECT_PHASE_2_3_STUDY_HELP_ADMIN_DISPLAY_CAMERA_FIX_RELEASE_NOTES.md

# Tutor Connect Phase 2.3 – Study Help display, admin toggle and camera policy

- AI explanation text normalizes common LaTeX math delimiters and operators to reduce visible dollar-sign markup.
- Camera capture permission is allowed for same-origin pages by the browser Permissions-Policy header.
- Separate camera-capture and gallery/file selection actions remain available; camera capture depends on device/browser support.
- Added persistent `aiStudyHelpEnabled` to Tutor Connect global settings, default OFF.
- Admin can enable/disable AI Study Help at `/admin/tutor-connect/settings`.
- Customer navigation links are displayed only when Tutor Connect and AI Study Help are enabled.
- Study Help GET and POST routes enforce the admin toggle as well as existing customer/parent, learner ownership and guardian-consent checks.
- Gemini model remains `gemini-3.5-flash-lite`.

Validation: POM XML parsing, targeted source assertions and ZIP integrity checked. Maven compilation and live device/browser/Gemini tests were not run.


### TUTOR_CONNECT_PHASE_2_4_STUDY_HELP_EMAIL_ALLOWLIST_RELEASE_NOTES.md

# Phase 2.4 – Admin-managed AI Study Help email access

- Added a persistent email allowlist to global Tutor Connect settings.
- Admin can add registered Customer/Parent email IDs, separated by commas, semicolons or new lines.
- Emails are trimmed, lowercased, deduplicated and validated on save.
- Study Help menu is visible only to authenticated Customer accounts whose email is allowlisted, while Tutor Connect and AI Study Help master switches are enabled.
- Both Study Help page GET and question POST enforce the same allowlist; hiding the menu alone is not treated as security.
- Removing an email revokes access on the next request.
- Existing student ownership and guardian consent checks remain in place.

Validation: POM XML parsing, targeted static checks and ZIP integrity checked. Maven compilation and live role/login testing were not run.


### TUTOR_CONNECT_PHASE_2_5_LIVE_CAMERA_CAPTURE_FIX_RELEASE_NOTES.md

# Phase 2.5 – True live camera capture

- Replaced the file-input capture hint with browser getUserMedia live camera access.
- Open camera starts a live preview inside Study Help; Capture photo snapshots the video to JPEG and attaches it to the existing multipart cameraImage field.
- Gallery/file selection remains a separate control.
- Camera stream is stopped after capture, on close, and when navigating away.
- Shows actionable errors for unsupported browser, insecure context, denied permission and unavailable camera.
- Requires HTTPS and browser camera permission.
- Existing server-side upload, learner ownership and guardian consent checks remain in place.

Validation: POM XML parsing, targeted static checks and ZIP integrity checked. Maven compilation and real-device camera testing were not run.


### TUTOR_CONNECT_PHASE_2_6_STANDALONE_STUDY_HELP_NAVIGATION_RELEASE_NOTES.md

# Tutor Connect Phase 2.6 – Standalone AI Study Help Navigation

## Purpose
AI Study Help is an independent Tutor Connect learning facility. It must not require a student to enter or join a classroom.

## Changes
- Kept AI Study Help as its own top-level navigation destination, separate from Classroom & Learning.
- Added AI Study Help to the Tutor Connect section of the Learning navigation dropdown.
- Added the admin-allowlist visibility condition to the homepage Study Help quick link. Non-allowlisted customers no longer see a link that would lead to an access-denied/closed screen.
- Preserved the registered customer/parent email allowlist, admin enable switch, learner ownership checks, consent checks, Gemini integration, image upload and live-camera capture implementation from Phase 2.5.
- Did not change classroom routes, classroom workflows, or tutor/student booking rules.

## Access behaviour
- An authorised, signed-in Customer/Parent sees AI Study Help in the Tutor Connect navigation and homepage quick links.
- A customer not included in the admin email allowlist does not see those links and remains blocked by the server-side access checks.
- AI Study Help remains usable independently of active tuition agreements or classroom membership, subject to existing learner-profile and consent requirements.

## Validation
- Template source changes inspected and targeted text checks passed.
- POM XML structure retained unchanged.
- Maven compilation and browser/device testing were not run in this environment.


### TUTOR_CONNECT_PHASE_2_7_FEES_PAYMENTS_WORKSPACE_RELEASE_NOTES.md

# Tutor Connect Phase 2.7 — Fees & Payments Workspace

## Scope
- Promotes the existing tuition billing page as a dedicated **Fees & Payments** workspace.
- Renames the authenticated customer navigation item from Tuition billing to Fees & Payments.
- Adds payment-tracker summary counts for parent bills, tutor bills, parent actions awaiting confirmation, and tutor declarations awaiting parent confirmation.
- Clarifies the separate parent/guardian and tutor/teacher payment tracker sections.
- Adds quick navigation back to Classroom and Bookings & Agreements.
- Adds an Admin-only, read-only tuition payment tracker showing the latest 500 monthly bills, received amounts, payment statuses, references/notes, disputes and commission status.
- Separates the Admin tuition payment tracker from the existing commission verification queue.

## Existing workflows preserved
- Parent issues monthly bills from active agreements.
- Tutor declares direct tuition receipts with UTR/bank reference or cash/bank-transfer note.
- Parent confirms or disputes the tutor's declaration.
- Tutor commission becomes payable from confirmed receipts.
- Tutor declares commission payment and Admin verifies it.
- Existing mobile billing API endpoints and MongoDB bill model are unchanged.

## Payment integration status
Online checkout is not implemented by this phase. The existing service intentionally blocks online payment initiation until a payment partner is configured. No payment is collected by this change.

## Validation
- Source ZIP structure and targeted static checks: performed.
- Maven compilation and application startup: not run in this environment.
- Render deployment and role-based browser testing: pending.


### TUTOR_CONNECT_PHASE_2_AI_STUDY_HELP_RELEASE_NOTES.md

# Tutor Connect – Phase 2: AI Study Help

## Delivered
- Added a working Study Help question form to `/tutor-connect/study-help`.
- Parent/customer selects a learner profile and subject, then asks a question (3–1,200 characters).
- Added `TutorStudyHelpService`, which uses the existing server-side Gemini configuration and model settings.
- Prompt is tailored to the learner's recorded grade and age band, with child-friendly, step-by-step explanations and a check-for-understanding prompt.
- Added parent ownership and current guardian-consent validation before any learner context is sent to Gemini.
- Restricted both the Study Help page and all its sub-routes to `ROLE_CUSTOMER`.
- AI response is rendered as text (not HTML) and includes a reminder for parent/teacher review.
- Clear messages are shown when Gemini is disabled, unavailable, or returns no answer.

## Configuration
Set these Render environment variables (keep the API key server-side):
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<your Gemini API key>`
- `GEMINI_MODEL=gemini-2.5-flash` (or another model enabled for your key)

The existing `GEMINI_BASE_URL` default is retained. Never put the key in HTML, JavaScript, browser storage, or Android configuration.

## Scope / limitations
- This phase answers one question per form submission; it does not save conversation history.
- Image upload/camera capture, quizzes, and persistent Learning History are not part of this phase.
- The existing marketplace AI search API and its contract are unchanged.
- A parent/guardian should supervise use and review important answers. AI output may be incorrect.

## Verification
- ZIP integrity, POM XML, source-level route/security checks and template checks were run when packaging.
- Maven compile/tests and live Gemini/Render tests were not run in this environment. Deploy to a staging service first and test with a customer/parent account that has a current-consent learner profile.


### TUTOR_CONNECT_PHASE_8_9_AND_MENU_RELEASE_NOTES.md

# Tutor Connect Phases 8–9 and direct menu navigation

## Included in this source update
- Added `tutor_saved_lessons` MongoDB document and repository.
- Added participant-authorized lesson snapshot save/read endpoints and a saved-lessons list page.
- Added a Save lesson / Saved lessons action area to the whiteboard page.
- Promoted Tutor Connect actions into a dedicated first-level website navigation menu: Find a tutor, Demo & tuition requests, My classes / Join classroom, My learners, Tuition payments, Become a tutor.
- Android customer menu now exposes Find a Tutor, Demo & Tuition Requests, and My Classes / Join Classroom as separate top-level menu items.

## Important limitations requiring verification
- The current whiteboard page must expose its current board JSON to the snapshot button. The helper checks `data-board-json` or `window.tutorWhiteboardGetState`; if neither exists it reports that it cannot snapshot. Wire the existing board state serializer to `window.tutorWhiteboardGetState` before relying on Save lesson.
- Snapshot read endpoint returns the board JSON; loading that snapshot back into the live board UI requires the whiteboard client to consume the returned JSON. The archive page intentionally does not silently overwrite the live board.
- Android whiteboard is not a native canvas implementation in this increment; Android menu shortcuts open the existing authenticated web workflows.
- Full PDF lesson export, native Android drawing, WebSocket synchronization and full equation/graph/geometry suite remain follow-up work.

## Security
- Lesson save/read endpoints call the existing classroom participant check and persist tutor/parent IDs.
- No public access is added. Existing Jitsi integration and recording-disabled policy are unchanged.


### TUTOR_CONNECT_REDESIGN_MILESTONE_1.md

# ASMJ Tutor Connect redesign — Milestone 1

## Scope
Modern, responsive workflow refinements for the website, with existing Spring MVC routes, Thymeleaf model attributes, security checks, MongoDB documents, booking rules, agreement flow, and Jitsi join controller retained.

## Changes
- Reframed the enquiry list as **My Bookings & Requests**, with clear parent and tutor sections.
- Improved the booking request form hierarchy and primary action styling.
- Updated classroom language to **My Classroom** / **Join classroom**.
- Applied a cleaner blue, low-clutter visual treatment to the enquiry detail workflow.
- Preserved existing server-rendered form actions and CSRF fields.

## Files
- `src/main/resources/templates/tutor/enquiries.html`
- `src/main/resources/templates/tutor/enquiry-detail.html`
- `src/main/resources/templates/tutor/classroom.html`
- `src/main/resources/templates/tutor/classroom-detail.html`

## Validation
Full Maven compile/test could not be run in this environment because Maven is not installed. No production deployment was performed.


### TUTOR_CONNECT_STUDY_HELP_ANSWER_PRESENTATION_FIX.md

# Tutor Connect Study Help – Answer Presentation Correction

Built from the latest deployed-source candidate uploaded by the user:
`ASMJ_Shoppe_Tutor_Connect_Study_Help_Consolidated_Workspace_Repair.zip`.

## What the latest screenshot revealed
- Chat history and the two-column workspace are now visible and working visually.
- AI responses still display literal Markdown heading/bold markers and collapse the title, explanation, steps and final answer into a single paragraph.
- The client renderer had a label-matching collision: its generic `Answer:` rule matched the word “Answer” inside `**Final Answer:**`, splitting the bold label in the middle. This caused the final-answer label to appear as raw text.
- The renderer also split text at number-plus-period patterns, which could break ordinary arithmetic such as “5.” in the middle of a sentence.

## Corrections
- Replaced the Study Help response renderer with a deterministic line-aware renderer.
- Split headings and known instructional labels even when Gemini returns them inline in one line.
- Correctly recognize `**Final Answer:**` and `**Try it:**` without splitting the label.
- Render each Step N as a separate visual block.
- Render title, What we need to find, Step 1/2, Final Answer and Try it as distinct elements.
- Removed unsafe generic splitting at any number followed by a period.
- Kept safe text escaping before inserting formatted HTML.
- Kept Markdown list and table rendering.
- Updated Gemini prompt to show the exact required structure and insist on separate lines and real Markdown tables.

## Validation
- ZIP integrity passed.
- Both inline JavaScript blocks pass `node --check`.
- Renderer smoke test passed against the exact screenshot-style response:
  `### 10 Multiplication Table What we need to find: ... Step 1: ... Step 2: ... **Final Answer:** 50 **Try it:** ...`
- Smoke output contains distinct heading, section, step, final-answer and practice-question HTML blocks.

## Not performed
- Full Maven/Spring Boot compilation.
- Live Gemini API test.
- Browser visual test, MongoDB integration test or Render deployment test.


### TUTOR_CONNECT_STUDY_HELP_CONSOLIDATED_WORKSPACE_REPAIR.md

# Tutor Connect Study Help – Consolidated Workspace Repair

Built from the user's uploaded `ASMJ_Shoppe_Tutor_Connect_Study_Help_Formatting_Followup(1).zip`.

## Root causes found
1. The learning-history panel was explicitly hidden by the Study Help CSS and was conditionally omitted whenever a conversation was open. This made history disappear exactly when users needed to switch chats.
2. The page markup had an incorrectly closed outer section around the history panel. The chat panel was effectively outside the intended Thymeleaf layout fragment, creating unreliable page structure and spacing.
3. The chat card used a fixed viewport height and a flex-growing transcript. With short conversations this created a large blank area between the answer and composer.
4. Gemini sometimes returned section labels inline in a single paragraph. The previous renderer split labels into lines but still collected ordinary lines into the same paragraph, so steps remained visually joined.

## Consolidated changes
- Rebuilt Study Help into one valid Thymeleaf layout fragment.
- Added a persistent left-side chat-history panel, visible while a conversation is open.
- Added search across saved conversation title, subject and learner.
- Added active-chat highlighting and New Chat controls.
- Kept existing conversation links and same-chat follow-up POST workflow.
- Replaced the fixed-height chat canvas with content-driven height; the transcript scrolls only after reaching a sensible maximum height.
- Positioned the composer immediately after the transcript instead of at the bottom of an artificially tall empty card.
- Removed the large hero, feature cards, and unnecessary top spacing from this page.
- Added a compact horizontal history strip on mobile.
- Rebuilt response rendering so titles, What we need to find, Step N, Final Answer and Try it become separate visual blocks even if Gemini puts them inline.
- Kept Markdown lists and real Markdown tables supported.
- Added server-side normalization so common section markers are separated before saving.
- Preserved guardian/learner consent validation, ownership checks, camera capture, image upload, and existing MongoDB conversation history.

## Validation performed
- ZIP integrity passed.
- HTML parsed successfully; one main content region and balanced section structure confirmed.
- Both inline JavaScript blocks passed `node --check`.
- Renderer smoke test passed for inline headings, section labels, separate steps, final answer and Try it.
- Markdown table renderer smoke test passed.
- Java formatting helpers compiled with `javac` and passed a formatting smoke test.

## Not performed
- Full Maven/Spring Boot compilation (Maven and Maven wrapper are not available here).
- Live Gemini API test.
- Browser visual test against Render.
- MongoDB integration test or production deployment test.
- Android test.

## Deployment note
Use this ZIP as a full source replacement for the previous Study Help formatting follow-up build. Deploy to a staging/preview environment first. Test: open an older conversation, switch to another item from history, start a new chat, submit a multi-step question, ask a follow-up, and request a Markdown table.


### TUTOR_CONNECT_STUDY_HELP_DIRECT_ANSWER_FIX.md

# Tutor Connect Study Help – Direct Answer Behaviour

Built from the latest user-provided Request Intent Fix source ZIP.

## User requirement clarified
The desired default is a direct, natural answer to the learner's question. The user does not want routine answers wrapped in labels such as "Step 1", "Step 2", "What we need to find", "Final Answer", or "Try it", nor raw Markdown/LaTeX symbols.

## Changes
- Replaced the forced lesson template with a direct-answer-first Gemini prompt.
- Default response: one or two short, natural paragraphs in age-appropriate language.
- No unsolicited step labels, headings, quizzes, practice questions or worksheet structure.
- Use steps only when explicitly requested or genuinely needed for a multi-stage solution.
- Stories and other writing tasks are answered in the requested form.
- Tables/lists are used when requested.
- Frontend renderer strips common Markdown heading/bold/code markers and unwanted "Step N"/section labels from existing stored responses before display.
- Markdown tables remain supported.
- Existing chat history, conversation persistence, same-chat follow-up, consent checks, and image upload/camera controls are retained.

## Validation
- ZIP integrity checked.
- Both inline JavaScript blocks pass `node --check`.
- Renderer smoke test confirms heading/bold/Step/Final Answer markers are removed and the answer is displayed as natural text.
- Full Maven/Spring compilation, live Gemini test, MongoDB integration, browser test and Render deployment have not been performed.

## Deployment
Use as a complete replacement for the previous Request Intent Fix ZIP. Test a simple factual question, a simple arithmetic question, a story request, and a question that explicitly asks for steps.


### TUTOR_CONNECT_STUDY_HELP_REQUEST_INTENT_FIX.md

# Tutor Connect Study Help – Request Intent and Creative Writing Fix

Based on the latest source package `ASMJ_Shoppe_Tutor_Connect_Study_Help_Answer_Presentation_Fix.zip`.

## Issue identified
The previous Gemini system prompt contained a blanket instruction: "Never write a story, speech, essay or single long paragraph." It also required a fixed step-by-step lesson structure for every request. This directly caused the refusal and irrelevant vocabulary exercise shown in the user's screenshot.

## Correction
The Study Help prompt now classifies the learner's request and chooses a suitable response style:
- Stories, poems, letters, essays, dialogues and other safe writing tasks are completed directly in the requested format.
- A story request receives an actual age-appropriate story with a beginning, middle and ending, not a refusal or a substitute vocabulary exercise.
- Factual explanations use clear headings and short sections.
- Maths uses separate calculations and brief explanations.
- Explicit table requests produce Markdown tables.
- Short-answer requests remain short.
- No unsolicited quiz or practice question is appended to creative-writing responses.
- Child-safety protections remain in place without rejecting harmless schoolwork.

## Validation
- ZIP integrity checked.
- Source inspection confirms the blanket story/essay prohibition has been removed and the creative-writing routing instructions are present.
- Full Maven/Spring compilation, Gemini API test, browser test and Render deployment have not been run in this environment.

## Deployment
Use this as a full replacement for the previous Answer Presentation Fix package. After deployment, test a story request ("Please write a story on a cow"), a factual question, a maths question and an explicit table request.


### TUTOR_WHITEBOARD_PHASE_1_GUIDE.md

# ASMJ Tutor Connect Whiteboard – Phase 1

## Current integration
- Existing Jitsi meeting creation and join flow is preserved.
- Each scheduled online class now has an authenticated whiteboard page.
- Whiteboard state is stored in MongoDB collection `tutor_whiteboard_states`.
- The assigned tutor can draw, erase, undo, clear, and enable/disable student drawing.
- Parent/student account can view the board and draw only when the assigned tutor enables permission.
- Access is checked against the existing TutorClassSession participant IDs on every page/API request.
- Jitsi remains in its existing meeting URL and opens separately from the whiteboard page.

## Teacher quick guide
1. Sign in with the assigned tutor account.
2. Open Tutor Connect → Classroom → the active agreement.
3. Find the scheduled online class and select **Open whiteboard**.
4. Open **Join online class** in another tab for Jitsi video/audio.
5. Use Pen, Colour and Width to write. Use Eraser, Undo or Clear board as needed.
6. Enable **Allow student to write and draw** when learners should annotate.
7. Select Save now; strokes also save after each completed drawing stroke.

## Student quick guide
1. Sign in with the linked parent/student account.
2. Open the same classroom agreement and select Open whiteboard.
3. The board updates automatically while the page is open.
4. Drawing is read-only until the teacher enables student drawing.

## Current limitations / next work
- This is a first web whiteboard foundation, not a full collaborative whiteboard suite.
- Synchronisation currently polls the backend (about every 1.2 seconds); it is not a WebSocket stream.
- Concurrent drawing by multiple people can overwrite a recent snapshot; use teacher-led drawing for this phase.
- No PDF/image/worksheet import, mathematical symbols, text boxes, shape tools, multi-page boards, or PDF export yet.
- Android native whiteboard integration is not included in this website patch. Android repository review found no existing Jitsi SDK integration; mobile integration should be implemented as a separate Android phase after deciding whether to open the secured web board in a WebView or add a native canvas.
- Recording remains unchanged and disabled as previously specified.


### TUTOR_WHITEBOARD_PHASE_3_4_RELEASE_NOTES.md

# ASMJ Tutor Connect Whiteboard — Phases 3 & 4

## Phase 3 — live shared board
- Existing authenticated classroom page and participant check remain in place.
- Board state is polled every 800 ms while the classroom is open, so tutor/parent windows receive remote updates without requiring a separate WebSocket service.
- Saves include the last observed board timestamp. The server rejects stale writes with HTTP 409 instead of silently overwriting another participant's newer board.
- Tutor-only permission control for student drawing remains enforced server-side.
- Jitsi remains a separate video meeting; recording remains disabled.

## Phase 4 — lesson materials and equation support
- Assigned tutor can upload a PDF worksheet (maximum 8 MB) through the authenticated session endpoint.
- PDF is stored through the existing Cloudinary document upload service; the shared worksheet URL/name are stored in the session's whiteboard state and shown to the class participants.
- Added equation/text annotation tool for expressions such as `2x + 5 = 15`.
- Added board export using browser print dialog; choose “Save as PDF”. This exports the visible canvas as a PDF page.
- Existing pen, eraser, colour, width, undo, clear, save, and student drawing permission are retained.

## Endpoints
- GET `/api/tutor-connect/classroom/sessions/{id}/whiteboard`
- PUT `/api/tutor-connect/classroom/sessions/{id}/whiteboard` (includes `expectedUpdatedAt`)
- POST `/api/tutor-connect/classroom/sessions/{id}/whiteboard/permissions`
- POST `/api/tutor-connect/classroom/sessions/{id}/whiteboard/worksheet` (multipart `file`, tutor only)

## Deployment requirements
- Existing MongoDB and Cloudinary configuration must be available in Render.
- No new Maven dependency or new environment variable is introduced.
- The Android source is included unchanged. The shared REST endpoints can be used by a later native Android whiteboard client; this release does not claim native Android canvas implementation.

## Verification status
- Source-level edits and ZIP packaging only. Maven build and live Render testing were not available in this environment; run `mvn -B -DskipTests package` before deployment and verify upload, two-window synchronization, stale-save conflict, and PDF export in a test classroom.


### WEBSITE_PHASE_3_5_RELEASE_NOTES.md

# Website phase 3–5 implementation
Base: previous generated phase 1–2 ZIP, not verified as latest deployment. Android unchanged.

- Measured cart uses integer base units (g/ml), supports fractional kg/litre via base units, server-side price, bulk discount, coupon eligible subtotal and order item snapshots. Existing stock deduction/restock uses base units.
- Existing payment proof, UTR, vendor verification and payment ledger are reused. Vendor can send itemized bill notification to order chat after acceptance. Bill PDF and verified-payment receipt PDF are available to order participants/admin.
- Privacy version and timestamp stored on website registration. Website registration requires agreement; legacy mobile registration is unchanged and does not record privacy acceptance. Policy is a draft for business/legal review, not legal certification.
- Landing/menu backup included separately. Existing modules retained.
- Not full production validation. Full Maven, Thymeleaf, browser, Atlas and Render tests required. Concurrent stock reservation remains non-atomic in existing checkout; do not treat as oversell-safe. Existing direct Cloudinary proof URLs remain subject to existing access controls; no private media migration.

Production blockers: test full checkout and PDF rendering against the deployed dependency versions. Existing stock updates are not atomic and can oversell under concurrent checkouts. Existing payment evidence uses the configured Cloudinary upload mechanism; verify access restrictions before exposing sensitive proofs. Website privacy policy is not a substitute for legal review or a published business contact/retention schedule.


### WHITEBOARD_AND_SURESH_SEED_RELEASE.md

# ASMJ Shoppe – Whiteboard Toolbar & Suresh Demo Stores

## Whiteboard toolbar
The classroom whiteboard template now includes:
- Freehand pen and eraser
- Line, arrow, rectangle, ellipse/circle and triangle tools
- Optional grid overlay
- Function graph presets: y=x, y=x², y=2x+1, sin(x), cos(x), √x
- Equation text annotation
- Undo, clear, manual save, current-page image/PDF print

New content is serialized into the existing `boardJson` as `shapes`, `graph`, and `grid`, while retaining `strokes` and `annotations` for backward compatibility. Existing GET/PUT whiteboard APIs remain in use.

## Demo store seeding (opt-in)
The new `SureshMarketplaceSeeder` is disabled by default. Configure Render environment variables:
- `APP_SEED_SURESH_STORES_CREATE=true`
- `APP_SEED_SURESH_STORES_PASSWORD=12345678`

The password is encoded using the application's configured `PasswordEncoder`. The seeder creates these accounts if absent:
- `suresh.clothes@asmj.co.in`
- `suresh.vegetables@asmj.co.in`
- `suresh.allinone@asmj.co.in`

It creates vendor profiles and sample products idempotently using a stable seed key. Existing accounts are not overwritten or have their password/approval status changed. New vendor accounts are created as `PENDING`; new products are `PENDING` to respect the existing admin approval workflow. Admin approval is required before they become public/available for orders.

Products use existing marketplace category master data. The seeder adds the required demo subcategories to the matching active master categories only when missing. If a required active parent category is absent, products in that category are skipped and logged.

The seed password is intentionally not stored in source control. Disable seeding after the initial run by setting `APP_SEED_SURESH_STORES_CREATE=false` or removing the environment variables. Do not leave the shared demo password on public production accounts; change it before exposing the accounts to real users.

## Validation
- ZIP archive integrity checked.
- Source/template changes inspected.
- Maven build and browser/device tests were not run in this environment.
- Test on staging: tutor draws each shape, plots each graph preset, saves, refreshes, and confirms student view; test Clear Board with graph and shapes.
- Approve vendor accounts and products through existing admin workflows before expecting them to appear publicly.


### WHITEBOARD_PHASE_2_TEACHER_GUIDE.md

# ASMJ Tutor Connect Whiteboard – Phase 2 guide

## Phase 1 build correction
Fixed the Java string literal in TutorWhiteboardState.java. The default JSON is now the valid Java literal `"{\\"strokes\\":[]}"`.

## Phase 2 tools added
- Pen, eraser, colour and line width.
- Text annotation (short text prompt).
- Rectangle, circle, line and arrow tools.
- Undo and clear current page.
- Multiple pages with previous/next/add page controls.
- Download current page as PNG.
- Manual save and automatic save after a completed drawing action.
- Existing teacher-controlled student drawing permission remains.

## Teacher use
1. Sign in with the assigned tutor account.
2. Open Tutor Connect → Classroom → the relevant agreement/session.
3. Choose Open whiteboard. Open Join online class separately for Jitsi audio/video.
4. Choose Pen, Text, Rectangle, Circle, Line or Arrow.
5. Set colour and width before drawing.
6. Use Add page to create a new board page.
7. Use Download PNG to save the currently visible page.
8. Enable student drawing only when ready for student participation.

## Student use
- Open the same class whiteboard from the linked parent/student account.
- View pages and follow teacher annotations.
- Drawing becomes available only when the teacher enables it.

## Important limitations
- Synchronisation still uses polling, not WebSockets; simultaneous drawing can overwrite another participant's latest snapshot.
- Worksheet/PDF upload, mathematical equation editor, image annotation, PDF export of all pages, and Android native integration are not included in this phase.
- The Android project is included unchanged. Its Jitsi/native whiteboard runtime integration remains future work.
- Class access is authenticated; each controller request checks membership using the existing TutorClassroomService.
- Recording remains disabled.


### WHITEBOARD_SHAPES_GRAPH_UPDATE.md

# Whiteboard drawing tools update

Added client-side rectangle, ellipse/circle, line, arrow and triangle tools, a toggleable grid, and graph presets (x, x^2, 2x+1, sin(x), cos(x), sqrt(x)). Shapes and graph point data are serialized with the existing board JSON and restored by polling. Existing API routes and participant checks are unchanged.

Limitations: graphing currently offers a safe preset list rather than arbitrary expression parsing; grid visibility is a local display aid. This update does not add WebSocket transport or native Android canvas rendering. Multi-page PDF export and a full symbolic equation editor remain separate work. Test in both tutor and student sessions before production use.

## Product review compilation correction
- Fixed malformed product eligibility predicate in ProductReviewController.
- Active eligible products and archived products remain reviewable by customers with qualifying orders.
- Maven compilation not executed locally.

## Shop pickup details
- Checkout displays the registered vendor pickup address; new pickup orders require a complete address and six-digit PIN.
- New orders snapshot the shop name, address, contact and coordinates. Customer My Orders, tracking and printable invoice show pickup details. Directions use Google Maps without a new API key.
- Existing pickup orders fall back to the current vendor profile when the original snapshot is missing; this cannot reconstruct a historical address.
- READY_FOR_PICKUP sends an in-app notification directing the customer to My Orders.
- Browser-printable invoice is updated; no separate PDF generation was added. Mobile app/API was not changed.


## Customer shopping and history update
- Customer dashboard now displays product search, latest eligible products, recently viewed products and order activity without expanding a panel.
- Customer history routes: /customer/history/orders, /customer/history/chats and /customer/history/payments. Existing order and chat workflows are retained.
- Payment history shows recorded transactions and fallback order payment status for legacy/unrecorded orders; it is not a bank statement.
- Product recommendations use existing approved-vendor eligibility. History is account-scoped; guest chats are not migrated.
