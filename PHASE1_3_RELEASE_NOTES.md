# ASMJ Tutor Workspace — Phase 1.3

## Focus
Fix the broken/unformatted education-page header shown on `/admin/tutor-connect/settings` and establish a dedicated, responsive Tutor Workspace header for education screens.

## Changes
- Added `fragments/tutor-header.html`, a standalone education navigation fragment.
- Added `static/css/tutor-workspace-portal.css` with desktop, tablet and mobile navigation styles, accessible skip navigation and reduced-motion handling.
- Replaced the marketplace header fragment on Tutor Connect parent/student and admin pages where the shared header was used.
- Removed marketplace navigation (shopping, services, rentals, jobs, cart and vendor controls) from those education pages.
- Rebranded the Tutor Connect settings page as ASMJ Tutor Workspace administration.
- Kept existing Tutor Connect controllers, service logic, routes, form fields and persistence unchanged.

## Pages updated
- `/admin/tutor-connect/settings`
- `/admin/tutor-connect/applications`
- `/admin/tutor-connect/applications/{id}`
- `/tutor-connect/students`
- `/tutor-connect/enquiries`
- `/tutor-connect/enquiries/{id}`
- `/tutor-connect/apply`
- `/tutor-connect/tutors`

## Verification
- Confirmed all updated templates reference the new fragment and stylesheet.
- Confirmed the new CSS includes responsive breakpoints and reduced-motion support.
- Archive integrity and source-level checks are performed when packaging.
- Full Java 17/Maven build and browser testing still need to be run in the user's development environment; this package is not represented as production-tested.

## Deployment
Deploy this source as the standalone Tutor Workspace application/service. Do not overwrite the existing ASMJ Shoppe production service until the separate Tutor Workspace service and database configuration have been verified.
