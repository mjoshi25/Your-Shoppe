# Phase 1.2 — Education product isolation

## Implemented in this working copy

- Added `asmj.product.mode` with a dedicated `tutor-workspace` default for this fork.
- Added a Tutor Workspace security policy: only authentication, static assets, Tutor Connect web routes, Tutor Connect admin routes, and Tutor Connect mobile routes are reachable. All other marketplace endpoints are denied by default, including for authenticated users.
- Kept the original ASMJ Shoppe security policy available behind `ASMJ_PRODUCT_MODE=shoppe` for controlled development comparisons; do not use that mode in the Tutor Workspace deployment.
- Routed successful browser login through `/dashboard` to the Tutor Workspace dashboard router.
- Added a dedicated Tutor Workspace navigation fragment and switched Tutor Connect web/admin screens away from the ASMJ Shoppe marketplace header and navigation.
- Rebranded login and registration screens for education. Vendor registration UI is removed from the Tutor Workspace registration flow; customer registration now creates the existing parent/guardian account type.
- Retained existing Tutor Connect controllers, models, services, collections and route names to avoid breaking existing education workflows.

## Route policy

| Route group | Policy |
|---|---|
| `/`, `/tutor-workspace`, `/login`, `/register`, `/terms`, static assets | Public |
| `POST /register/customer` | Public with CSRF |
| `GET /tutor-connect/tutors` | Public directory |
| `/tutor-connect/apply`, document and registration-fee actions | Authenticated |
| Other `/tutor-connect/**` | `ROLE_CUSTOMER` |
| `/admin/tutor-connect/**` | `ROLE_ADMIN` |
| `/api/mobile/auth/login`, `/api/mobile/auth/register` | Public POST endpoints |
| `/api/mobile/tutor-connect/**` | `ROLE_CUSTOMER` |
| All other paths | Denied |

## Deliberately not done yet

- Java package namespace remains `com.asmj.marketplace` because authentication, user account, repository, file-upload and configuration dependencies are still shared with the upstream source. A broad package rename in this milestone would create avoidable migration risk.
- Marketplace Java classes, repositories, MongoDB models and templates remain in the source tree, but their HTTP endpoints are not exposed in Tutor Workspace mode. They will be removed only after dependency analysis and compile/regression tests.
- Existing `ROLE_CUSTOMER` is still the account role used by the legacy Tutor Connect parent/guardian and tutor workflows. A dedicated teacher/parent/student role migration is a later security design task.
- Tutor Connect mobile APIs currently use the legacy customer role. Android conversion is tracked separately.
- Jitsi meeting token/authentication hardening is not included in this isolation milestone. Child-facing classroom launch must not be enabled in production until that work is complete.

## Verification required

Run on the Java 17 development machine:

```bash
mvn clean test
mvn spring-boot:run
```

Then verify the route matrix in `PHASE1_2_TEST_CHECKLIST.md`. No Java 17/Maven build is claimed from the preparation environment.
