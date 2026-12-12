# ASMJ Tutor Workspace — Phase 1.4

## Scope delivered
- Added additive education role values: `ROLE_SUPER_ADMIN`, `ROLE_TEACHER`, `ROLE_PARENT`, `ROLE_STUDENT`.
- Existing `ROLE_CUSTOMER` accounts remain unchanged and are routed to the Parent workspace by default, unless they have a TutorProfile, in which case they are routed to the Teacher workspace.
- Added role-aware workspace routing and four independent dashboard templates.
- Added dashboard counts from existing tutor repositories (profiles, learner profiles, sessions, tasks and monthly bills).
- Added dashboard-specific responsive styling and navigation visibility for education roles.
- SUPER_ADMIN receives the ADMIN authority for existing protected admin pages.
- Existing education web endpoints accept the new education roles; controller/service ownership checks remain in place.

## Compatibility and safety
- No MongoDB user documents or role values are migrated or rewritten.
- Existing CUSTOMER accounts are not automatically converted to PARENT or TEACHER.
- Tutor applicants with an existing `tutor_profiles.userId` are identified as teachers for dashboard routing, while their stored login role remains unchanged.
- Independent student login is a role foundation only; student-specific enrolment/guardian authorization and onboarding remain follow-up work.
- Admin user creation and role assignment are not included in this milestone; they require dedicated validation, authorization, and audit workflow.
- The original ASMJ Shoppe source and production database are not modified.

## Verification still required
Run on Java 17 with Maven:

```bash
mvn clean test
```

Then test each role in staging. In particular verify existing tutor profile ownership and ensure student accounts cannot access parent-only data. This environment did not have Maven available, so no successful Maven build is claimed.
