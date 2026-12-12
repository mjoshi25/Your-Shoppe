# Phase 1.2 — Manual verification checklist

Use a dedicated Tutor Workspace test database and test accounts. Do not use the live ASMJ Shoppe database.

## Public and authentication

- [ ] `GET /` and `GET /tutor-workspace` display the ASMJ Tutor Workspace homepage.
- [ ] `GET /login` and `GET /register` display education-branded screens.
- [ ] Parent/guardian registration via `POST /register/customer` succeeds with valid terms acceptance.
- [ ] Vendor registration is not offered in the UI and `POST /register/vendor` is denied.
- [ ] Login redirects to `/tutor-workspace/dashboard`.

## Education routes

- [ ] Anonymous `GET /tutor-connect/tutors` can view the public directory.
- [ ] Anonymous access to learner profiles, enquiries, classroom, billing and safety is denied/redirected to login.
- [ ] Authenticated parent/guardian can access authorised Tutor Connect workflows.
- [ ] Authenticated admin can access `/admin/tutor-connect/**`.
- [ ] Non-admin cannot access `/admin/tutor-connect/**`.
- [ ] Tutor Connect pages show Tutor Workspace navigation, with no Shop, Rentals, Careers, Vendor or marketplace admin menus.

## Marketplace isolation

Using an authenticated account, verify that each route is denied in Tutor Workspace mode:

- [ ] `/products`
- [ ] `/cart`
- [ ] `/rentals`
- [ ] `/shops`
- [ ] `/jobs`
- [ ] `/vendor/dashboard`
- [ ] `/admin/dashboard`
- [ ] `/admin/products`
- [ ] `/api/mobile/catalog/products`
- [ ] `/api/mobile/rentals/vehicles`

## Mobile and regression

- [ ] Mobile login and registration endpoints respond as expected.
- [ ] `/api/mobile/tutor-connect/**` requires a valid authenticated token and permitted role.
- [ ] Existing Tutor Connect enrolment, booking, agreement, classroom, assignment, attendance and billing workflows still work.
- [ ] CSRF remains enabled for browser forms.
- [ ] No production data or existing ASMJ Shoppe deployment was modified.
