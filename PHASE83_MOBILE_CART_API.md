# Phase 83 — Mobile Cart API

## Storage
MongoDB `mobile_carts`, one cart per customer user ID. Cart stores product IDs and quantities only. Prices, product names and stock are always reloaded from the current product record.

## Endpoints
- `GET /api/mobile/cart`
- `POST /api/mobile/cart/items/{productId}?quantity=1`
- `PUT /api/mobile/cart/items/{productId}` JSON `{ "quantity": 2 }`
- `DELETE /api/mobile/cart/items/{productId}`
- `DELETE /api/mobile/cart`

All require Bearer JWT and an enabled ROLE_CUSTOMER account.

## Business rules
- Only ACTIVE products can be added/updated.
- Product vendor must be enabled, ROLE_VENDOR and APPROVED.
- Quantity 1–50 and must not exceed current available stock.
- One vendor per cart, matching website `/cart/add/{id}`.
- Prices are never accepted from client; response recalculates from Product.price.
- Cart is per customer and persists across Android sessions/devices.
- This phase does not reserve stock or create orders; checkout will revalidate and reserve/decrement stock through the marketplace order workflow.
