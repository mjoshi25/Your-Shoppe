# Website phases 7–8: storefront navigation and release readiness

- Public navigation has one shopping-first link row. Legacy public menus are consolidated under More services; role-specific workspace menus remain.
- Homepage removes the duplicate category strip, retains product category tiles and product rails, moves secondary modules into a collapsed disclosure, and places seller invitation before secondary content.
- Privacy link remains in header, mobile drawer, registration and footer.
- Category shortcuts use the existing public catalogue filters.

## Deployment verification
1. Run Maven tests and compile against the actual production source.
2. Verify desktop at 1024, 1280 and 1440 pixels, and mobile at 375 and 768 pixels.
3. Verify drawer opens, closes, focus is usable, and all workspace links remain available.
4. Verify catalogue category filters and product detail/cart/checkout flows.
5. Verify registration privacy checkbox is required and privacy link opens.
6. Verify payment proof authorization and atomic inventory updates before production use.

This change does not implement Android or replace the existing payment/stock security review.
