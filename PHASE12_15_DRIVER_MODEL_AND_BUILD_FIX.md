# Phase 12–15 driver model and build fixes

## Build fixes
- Added JJWT 0.12.6 API/implementation/Jackson dependencies required by MobileJwtService.
- Added UserAccountRepository.findAllByOrderByCreatedAtDesc() for AdminAccountController.
- Corrected the undefined customer audit variable in MobileRentalActionsController cash payment.
- Integrated MobileJwtAuthenticationFilter into the Spring Security chain.

## Driver model
- Added ROLE_DRIVER without reusing vendor/admin roles.
- Driver login identity remains in the existing `users` collection.
- Driver compliance/employer details are stored in `rental_driver_profiles`.
- Vehicle and booking records gain optional `assignedDriverUserId` / `driverUserId` references; existing documents remain valid because the new fields are optional.
- Admin provisions a driver account through `POST /api/mobile/rentals/admin/drivers`.
- Vendor assigns an approved driver to an owned vehicle through `POST /api/mobile/rentals/vendor/vehicles/{vehicleId}/driver`.
- Drivers can list assigned bookings and start/complete their assigned trips through `/api/mobile/rentals/driver/bookings`.

## Security and rollout
- Drivers receive only ROLE_DRIVER authorities; no vendor or admin access is granted.
- Admin-created driver credentials should be delivered securely and changed after first login.
- Existing rental records without driverUserId continue to work; they remain vendor-operated until assigned.
- Do not deploy until Maven compilation, API integration tests, and staging account/permission tests pass.
