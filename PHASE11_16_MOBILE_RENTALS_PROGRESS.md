# ASMJ Shoppe — Phases 11–16: Single-backend vehicle rental integration

## Architecture decision
ASMJ Shoppe remains the only backend and MongoDB application for both marketplace shopping and vehicle rentals. The separate ASMJ Ride backend is not part of this release. Existing rental records remain in `rental_vehicles`, `rental_bookings`, `rental_settings`, and the existing marketplace category collection.

## Phase 11 — completed in this source package (API foundation)
- Added `MobileRentalController` under `/api/mobile/rentals`.
- `GET /categories` returns active RENTAL master categories and subcategories.
- `GET /vehicles` returns approved, eligible vehicles using the existing eligibility rules.
- `GET /customer/bookings` returns the authenticated customer's own bookings.
- `GET /vendor/vehicles` and `/vendor/bookings` return only the authenticated approved vendor's own records.
- Public vehicle cards deliberately omit vehicle registration number, driver mobile, licence number and other private operational fields.
- Added route-level authorization for customer and approved vendor endpoints.
- No MongoDB schema or collection migration was introduced.

## Phases 12–16 — not represented as completed
These remain implementation work for the next source increment and must be completed before the user begins end-to-end testing:
- Phase 12: Android rental discovery screens, Google Maps SDK/Places autocomplete and map pin selection. The Android Maps key must be supplied through a secure build configuration and restricted in Google Cloud.
- Phase 13: mobile quote and booking-create APIs, owner quote acceptance, payment selection/proof, booking history/detail and notifications. Reuse existing `RentalController` validation and `GoogleRoutesService`; do not duplicate fare calculations.
- Phase 14: vendor vehicle onboarding/editing, owner decisions, start/end odometer, trip lifecycle and driver assignment/tracking APIs. The current Shoppe implementation stores driver details on the vehicle and does not yet provide a full separate driver account/assignment workflow.
- Phase 15: complete role-aware customer/vendor/driver/admin navigation, editable profile/photo, server-backed settings and notification destinations. Existing Android navigation foundation has some menu placeholders; do not describe them as completed actions.
- Phase 16: integration tests for role access, booking overlap, expired documents, invalid coordinates/PINs, fare calculations, payment proof, odometer sequence, mobile/web parity and regression of shopping checkout.

## Verification
- Static source inspection completed for existing rental controllers, entities, repositories and security matchers.
- Maven packaging could not be run in this environment because Maven is not installed (`mvn: command not found`).
- No Gradle build or Android device test is claimed.
- Do not deploy this source to production until it has been built and tested in staging.

## Testing API contracts
- `GET /api/mobile/rentals/categories` — public.
- `GET /api/mobile/rentals/vehicles` — public; approved and eligible vehicles only.
- `GET /api/mobile/rentals/customer/bookings` — authenticated `ROLE_CUSTOMER`.
- `GET /api/mobile/rentals/vendor/vehicles` — authenticated, enabled, approved `ROLE_VENDOR`.
- `GET /api/mobile/rentals/vendor/bookings` — authenticated, enabled, approved `ROLE_VENDOR`.

All mobile calls should use the same Shoppe HTTPS base URL and the existing bearer token from Shoppe login. Never put server-side Google Routes credentials in the Android app.
