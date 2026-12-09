# ASMJ Shoppe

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
