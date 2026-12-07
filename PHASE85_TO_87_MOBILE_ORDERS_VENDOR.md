# Mobile Order APIs — Combined Phases 8–10

The `mobile.orders` package exposes JWT-protected order APIs over the existing marketplace order model.

Endpoints:
- `GET /api/mobile/orders` — customer-owned or vendor-owned orders, based on authenticated role.
- `GET /api/mobile/orders/{id}` — detail, only for the order's customer or vendor.
- `POST /api/mobile/orders/{id}/upi-proof` — multipart UTR, amount and payment screenshot; accepted UPI orders only.
- `POST /api/mobile/orders/{id}/status?status=...` — vendor lifecycle transitions, with payment and fulfilment guards.
- `POST /api/mobile/orders/{id}/upi-review?decision=VERIFIED|REJECTED&note=...` — vendor UPI evidence review.

The implementation reuses `marketplace_orders`, existing users, Cloudinary uploads, notification, audit, commission, stock movement and coupon usage services. Customer/vendor access is checked server-side; clients cannot select another user's order.
