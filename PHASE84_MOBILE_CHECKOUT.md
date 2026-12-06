# Phase 84 — Native Android Checkout

## APIs
- GET `/api/mobile/checkout` — customer defaults, shop configuration, delivery/pickup slots, subtotal.
- POST `/api/mobile/checkout/delivery-quote` — server-side Google Routes driving distance preview.
- POST `/api/mobile/checkout/place-order` — validates and creates marketplace order.

## Checkout rules
- Active customer account and approved/enabled vendor required.
- One vendor per order; product active state and stock rechecked.
- Vendor commission overdue check retained.
- Delivery/pickup availability validated against vendor profile.
- Delivery PIN code must be in vendor serviceable PIN list.
- Distance charge uses server-side Google Routes API and vendor's free-distance/rate settings; server recalculates at order placement and never trusts client quote/amount.
- Vendor-configured day/time slot and capacity revalidated.
- COD and UPI supported. UPI ID must be configured by vendor; customer must wait for vendor acceptance before paying directly.
- Subtotal, delivery charge and total calculated server-side; client cannot set prices.
- Order saved in existing `marketplace_orders`, stock decremented and stock movement recorded, vendor notified, audit event recorded, cart deleted.
- Uses existing order lifecycle and data model, so web vendor/customer order dashboards see Android orders.

## Deliberate scope notes
- This phase does not yet add mobile coupon entry; existing coupon support is planned for a later Android phase.
- Distance-based delivery currently requires customer latitude/longitude fields. A native map pin selector / Places autocomplete can be added as a follow-up UI improvement; backend routing uses the existing Google Routes API.
- Checkout screen is built with native Android views and polished section/card styling; broader catalogue-wide design system polish can continue alongside subsequent phases.
