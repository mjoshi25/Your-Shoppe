# Phase 81 — Mobile Product Catalogue API

## Endpoint
`GET /api/mobile/catalog/products`

Optional query parameters:
- `categoryId`: filters by category ID
- `q`: searches product name, description, category and subcategory

## Response
Returns `categories` and `products` arrays. Product results are limited to ACTIVE products and active categories. Only catalogue-safe fields are exposed; internal vendor/user identifiers and moderation fields are not returned.

## Security
The read-only catalogue endpoint is public to support browsing before sign-in. Authentication endpoints remain public as before; other `/api/mobile/**` endpoints continue to require Bearer JWT authentication. No website form-login routes or marketplace business rules are changed.

## Android
Use the matching ASMJ Shoppe Android Phase 4 package. Set `AppConfig.API_BASE_URL` to the HTTPS Render service URL.
