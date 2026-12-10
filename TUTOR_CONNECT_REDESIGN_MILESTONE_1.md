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
