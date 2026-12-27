# Website phase 3–5 implementation
Base: previous generated phase 1–2 ZIP, not verified as latest deployment. Android unchanged.

- Measured cart uses integer base units (g/ml), supports fractional kg/litre via base units, server-side price, bulk discount, coupon eligible subtotal and order item snapshots. Existing stock deduction/restock uses base units.
- Existing payment proof, UTR, vendor verification and payment ledger are reused. Vendor can send itemized bill notification to order chat after acceptance. Bill PDF and verified-payment receipt PDF are available to order participants/admin.
- Privacy version and timestamp stored on website registration. Website registration requires agreement; legacy mobile registration is unchanged and does not record privacy acceptance. Policy is a draft for business/legal review, not legal certification.
- Landing/menu backup included separately. Existing modules retained.
- Not full production validation. Full Maven, Thymeleaf, browser, Atlas and Render tests required. Concurrent stock reservation remains non-atomic in existing checkout; do not treat as oversell-safe. Existing direct Cloudinary proof URLs remain subject to existing access controls; no private media migration.

Production blockers: test full checkout and PDF rendering against the deployed dependency versions. Existing stock updates are not atomic and can oversell under concurrent checkouts. Existing payment evidence uses the configured Cloudinary upload mechanism; verify access restrictions before exposing sensitive proofs. Website privacy policy is not a substitute for legal review or a published business contact/retention schedule.
