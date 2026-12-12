# ASMJ Tutor Workspace

Standalone education-product working copy derived from the uploaded Your-Shoppe source archive. This copy is intentionally separate from the original ASMJ Shoppe source and production deployment.

## Technology

- Java 17
- Spring Boot 3.5.7
- Spring MVC + Thymeleaf
- Spring Security
- MongoDB Atlas
- Existing Tutor Connect domain and API implementation
- Existing Android application is maintained separately and is not yet converted in this milestone

## Run locally

1. Install JDK 17 and Maven 3.9+.
2. Set `MONGODB_URI` to a dedicated Tutor Workspace MongoDB database. Do not point this application at the live ASMJ Shoppe database.
3. Configure required application secrets using environment variables from `.env.example` and the deployment configuration.
4. Run `mvn clean test` and then `mvn spring-boot:run`.
5. Open `http://localhost:8080/`.

The local fallback MongoDB database is `asmj_tutor_workspace`. The product-specific landing page is available at `/` and `/tutor-workspace`.

## Important migration status

This is the Phase 1 product-shell and isolation working copy, not yet a fully stripped production application. The source still contains upstream marketplace controllers, services, templates and data models because several shared security, account, upload and configuration dependencies need to be mapped before safe removal. Do not deploy this copy against the live marketplace database. See `PHASE1_STATUS.md` and `MIGRATION_NOTES.md`.

## Existing education entry points

The existing Tutor Connect workflows remain available through their current routes, including `/tutor-connect/tutors`, `/tutor-connect/apply`, `/tutor-connect/students`, `/tutor-connect/enquiries`, `/tutor-connect/classroom` and `/tutor-connect/billing`. Their existing authorization checks remain in place; further role-specific workspace consolidation is scheduled for subsequent Phase 1 tasks.

## Phase 1.4 — role-specific dashboards
See `PHASE1_4_ROLE_DASHBOARDS.md` for role compatibility, dashboard routing, and required staging checks.
