# Phase 80 — ASMJ Shoppe Mobile API Foundation

This phase adds a separate JSON authentication surface for the native Android app. Existing Thymeleaf pages, form-login flow, registration service, MongoDB documents, and website routes remain in place.

## New endpoints

Base path: `/api/mobile/auth`

- `POST /login` — JSON email/password; returns a short-lived signed JWT and safe account fields.
- `POST /register` — registers `CUSTOMER` or `VENDOR` through the existing `RegistrationService`. Vendor registrations remain `PENDING` and require existing admin approval.
- `GET /me` — requires `Authorization: Bearer <accessToken>` and returns the current safe user profile.

## Required Render environment variables

- `MOBILE_JWT_SECRET`: unique random secret, at least 32 UTF-8 characters. Keep it only in Render Environment; never commit it.
- `MOBILE_JWT_EXPIRY_SECONDS`: optional; defaults to `3600` (one hour).

Do not deploy the mobile API until `MOBILE_JWT_SECRET` is configured. Without it, token signing intentionally fails closed. Rotating the secret invalidates all existing mobile access tokens.

## Login request

```http
POST /api/mobile/auth/login
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "your-password"
}
```

## Registration request (customer)

```json
{
  "fullName": "Example Customer",
  "email": "customer@example.com",
  "password": "ChooseAStrongPassword",
  "mobile": "9876543210",
  "role": "CUSTOMER",
  "termsAccepted": true,
  "referralCode": ""
}
```

## Registration request (vendor)

Use the same fields, with `role: VENDOR` and include `businessName`, `businessDescription`, `addressLine`, `city`, `state`, and `pinCode`. The existing registration service creates the vendor with `PENDING` status.

## Authenticated profile request

```http
GET /api/mobile/auth/me
Authorization: Bearer <accessToken>
```

## Security notes

- Existing web authentication remains session/form based.
- Mobile API requests use the Bearer token filter only under `/api/mobile/**`.
- CSRF is ignored only for `/api/mobile/**`; the existing website CSRF behavior is retained.
- Mobile login rejects admin accounts; admins continue using the web dashboard.
- Vendor approval and account-enabled state remain enforced by the existing account data and future vendor API authorization.
- This phase does not yet expose product, cart, checkout, order, or vendor-management endpoints.

## Build and rollout

Build with Java 17 and Maven in the normal project environment. Run the existing test suite. Deploy first to a separate Render staging service using the same MongoDB database only if you have confirmed the staging service should access that data; otherwise use a staging database. Do not deploy this ZIP directly to the production service without review and approval.
