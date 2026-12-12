# Migration and isolation notes

1. Keep the original ASMJ Shoppe repository and production service unchanged as rollback baseline.
2. Use this project copy as the Tutor Workspace working tree and publish it to a new repository after review.
3. Provision a separate MongoDB database and separate Render service. Never reuse the production Shoppe database URI for this application.
4. Existing user accounts are not automatically copied into the new database. Plan an explicit, reviewed migration for teacher/parent accounts and Tutor Connect records; do not copy passwords or private documents casually.
5. Existing role enum is marketplace-oriented (`ROLE_ADMIN`, `ROLE_VENDOR`, `ROLE_CUSTOMER`, `ROLE_DRIVER`). The current Tutor Connect code uses customer/parent identity for learner management. A proper teacher/parent/student authorization model must be designed and tested before exposing new dashboard routes.
6. Marketplace classes and templates are retained temporarily because package-level dependencies and shared authentication/configuration have not yet been fully separated. Remove them only after dependency mapping and tests prove that education workflows do not rely on them.
7. Existing Tutor Connect meeting URL generation needs a security review. Do not enable child-facing classroom launch in production until meeting access is authenticated and restricted to the authorised engagement/session participants.
8. The Android archive is a separate marketplace application. This Phase 1 web shell does not modify its package name, navigation, application ID or API contracts.
