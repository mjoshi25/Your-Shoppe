# Phase 82 — Manage Accounts and Mobile Product Details

## Admin account management
- Adds `/admin/accounts` with customer/vendor filters, search, status and registration source.
- Customers registered through Android are marked `ANDROID`; website registration defaults to `WEBSITE`.
- Legacy records without source are shown as `LEGACY / UNKNOWN`.
- Customer detail page exposes account/profile fields and terms acceptance metadata, never password/hash.
- Customer activate/deactivate action requires an admin-provided reason and writes an audit event.
- Vendor detail/approval/suspension continues through the existing `/admin/vendors` workflow.

## Android product details
- Adds `GET /api/mobile/catalog/products/{id}`.
- Only ACTIVE products under active categories are returned.
- Includes public product details and vendor shop fulfilment summary.
- Android catalogue cards now open a product detail screen.
- Cart/checkout are not yet included; next phase.

## Safety
- No user password or password hash is exposed to admin UI or mobile responses.
- No customer account is deleted.
- Vendor suspension remains managed by the existing vendor management service.
- Existing web registration remains compatible; older records are handled as legacy source.
