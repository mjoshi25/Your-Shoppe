# ASMJ Tutor Workspace — Phase 1 status

## Completed in this working copy

- Created a separate project copy from the supplied web archive; original uploaded archive is unchanged.
- Excluded `.git`, generated `target`, IDE metadata and local machine configuration from the working copy.
- Added a dedicated ASMJ Tutor Workspace landing page at `/` and `/tutor-workspace`.
- Added responsive education-focused visual design, role-specific workspace entry cards and reduced-motion support.
- Removed the previous marketplace homepage mapping from `DashboardController` to avoid a duplicate root route.
- Added `/tutor-workspace` to the anonymous landing-page security allowlist.
- Updated Maven artifact metadata and Spring application name to ASMJ Tutor Workspace.
- Changed the local MongoDB fallback database name to `asmj_tutor_workspace`.
- Changed new tutor onboarding document and fee-proof uploads to product-specific Cloudinary folders.
- Preserved existing Tutor Connect controllers, APIs, models, services and authorization rules.

## Not yet complete — do not interpret as finished

- Physical removal of non-education marketplace controllers, services, repositories, models and templates from the source tree (HTTP endpoints are isolated/denied in Tutor Workspace mode).
- Role-aware teacher, student, parent and admin dashboards backed by real education data.
- Independent teacher/student account and permission model reconciliation.
- Migration of existing Tutor Connect records into a dedicated production database.
- Android product conversion and role-based navigation.
- Jitsi room authentication hardening and classroom security verification.
- Java 17 Maven build, automated tests and browser/mobile regression tests.

## Validation

Static source checks confirmed that only the new Tutor Workspace controller maps `/`, and that `/tutor-workspace` is in the public landing-page allowlist. The execution environment has OpenJDK 21 and no Maven executable; a Java 17/Maven build could not be run here. Run `mvn clean test` on the target Java 17 development machine before proceeding to deployment.
- Added a transitional authenticated workspace router: administrators enter Tutor Connect administration; customer-role accounts enter the existing classroom/learning area. Teacher-versus-parent landing separation is not inferred from the current shared role and remains a follow-up design item.
- Phase 1.2: added a dedicated Tutor Workspace security allowlist with deny-by-default behavior for all non-education routes; added Tutor Workspace navigation fragments for education screens; rebranded login/registration and removed vendor registration from the standalone UI.
- Updated the Render service name and bootstrap administrator display name for a separately provisioned Tutor Workspace service.
