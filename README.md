# ASMJ Shoppe – Tutor Connect Classroom Dashboard Update

## Included
- Redesigned `/tutor-connect/classroom` as a responsive learning dashboard.
- Added summary cards for active agreements, class sessions, learning items and submissions.
- Added agreement cards with learner, subject, monthly fee, schedule and classroom navigation.
- Added upcoming/recent class list with the existing authorised join route for online sessions.
- Added assignments/materials and learner submission/progress sections.
- Kept existing agreement detail workflows for scheduling, attendance, publishing assignments/tests/materials, submissions and grading.
- Controller now computes parent/tutor relationship flags from the signed-in user's own active agreements.

## Access control in this source
- Spring Security restricts the website classroom routes to `ROLE_CUSTOMER`.
- The controller additionally requires a customer account.
- `TutorClassroomService` filters active agreements to the signed-in account as parent or assigned tutor, and checks ownership again for agreement, session, task, attendance and submission operations.
- Vendor and Driver roles are not granted classroom access by the current security rules.
- A separate Admin classroom-management interface is not included in this update.

## Existing classroom behaviour retained
- Online sessions use the currently configured public Jitsi meeting URL flow.
- Home tuition sessions do not have a meeting URL.
- Recording remains unimplemented/disabled.

## Verification status
- Source edits completed and ZIP archive integrity checked.
- Maven build was not run because Maven is not installed in this environment.
- No live Render, MongoDB, browser, Jitsi or Android tests were performed.
- This package does not deploy or modify the production service.
