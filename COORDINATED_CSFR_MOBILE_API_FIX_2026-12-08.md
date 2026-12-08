# Coordinated CSRF and Mobile API Response Fix — 2026-12-08

## Changes

1. `CurrentUserAdvice.java`
   - Resolves the deferred Spring Security CSRF token during MVC model preparation, before Thymeleaf renders the view.
   - This is intended to prevent `home.html` from triggering session creation while the response is already committed.
   - Browser CSRF tokens remain enabled; the homepage contact form still submits its token.

2. `SecurityConfig.java`
   - Exempts `/api/mobile/**` from browser CSRF checks because these endpoints use bearer JWT authentication rather than cookie/session authentication.
   - Keeps CSRF protection enabled for browser/Thymeleaf forms.
   - Preserves the public POST permission for `/api/mobile/auth/login` and `/api/mobile/auth/register`.
   - Returns HTTP 401 for unauthenticated protected mobile API requests instead of redirecting mobile clients to the HTML login page.

## Deployment and verification

This patch is based on the uploaded `Your-Shoppe-main-github.zip` source. It has not been compiled or tested against the live Render service in this environment.

After applying it, run a Maven build and deploy to a staging service first. Verify:

- `GET /` renders successfully and the contact form includes a CSRF token.
- `POST /contact-queries` rejects a missing/invalid CSRF token and accepts a valid token.
- `POST /api/mobile/auth/login` reaches the mobile login controller without a CSRF token and returns JSON for valid/invalid credentials.
- A request to a protected `/api/mobile/**` endpoint without a bearer token returns HTTP 401, not a 302 redirect or HTML login page.
- A valid vendor JWT can access only vendor-authorized mobile endpoints; customer, driver and admin restrictions remain enforced.

Do not disable CSRF globally. Do not deploy to production until the staging checks pass and deployment is approved.
