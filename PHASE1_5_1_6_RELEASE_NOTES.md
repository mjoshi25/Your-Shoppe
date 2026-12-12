# ASMJ Tutor Workspace — Phase 1.5 and 1.6

## Phase 1.5 — Account management
- Added education-only administrator account manager at `/admin/tutor-workspace/users`.
- Supports create, role update and activate/deactivate for Teacher, Parent and Student.
- Marketplace roles, ADMIN and SUPER_ADMIN cannot be assigned from this screen.
- Admin and super-admin accounts are protected from role changes and deactivation in this screen.
- Passwords are BCrypt encoded; minimum 10 characters and maximum 72 UTF-8 bytes.
- All create, role-change and enable/disable actions are written to the existing audit service.
- User management routes are protected for ADMIN and SUPER_ADMIN.

## Phase 1.6 — Access-control and regression foundation
- Added controller unit tests for password hashing, education-only role assignment, role escalation rejection and self-deactivation protection.
- Existing student profile model remains guardian-owned; no migration or automatic student login linkage is performed.
- Existing parent/customer compatibility is retained.
- No production database data is modified by this source change.

## Product branding
- Updated the application-wide UI brand text to ASMJ Tutor Workspace.
- Updated the login experience to education-focused messaging and replaced the shopping visual with a learning visual.
- Added a dedicated ASMJ Tutor Workspace SVG logo and used it in the Tutor Workspace header.
- Existing internal Java package names and historic database collection names are deliberately unchanged to avoid breaking persisted data and APIs.

## Verification required on developer machine
Run with Java 17 and Maven:
```bash
mvn clean test
```
Then test these staging accounts: SUPER_ADMIN, ADMIN, TEACHER, legacy CUSTOMER/Parent, and STUDENT. Verify cross-account access is denied, parent can only access linked learner profiles, and disabled users cannot sign in.

## Known limitation
The existing student record is a parent-managed profile, not a separately linked independent login identity. This release allows a Student account role foundation but does not automatically link a login account to a learner profile. Implement explicit guardian-approved linkage before enabling independent student login in production.

## Standalone route isolation
- Education pages use the dedicated `fragments/tutor-layout` and Tutor Workspace header, not the legacy marketplace layout.
- Unrelated marketplace web routes are denied in the standalone web security chain; education routes and static assets remain available.
- Legacy marketplace source packages are retained in the archive for safe staged removal; their UI routes are not part of this product release.
