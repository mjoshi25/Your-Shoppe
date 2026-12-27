# Website phase 1–2: measured products and bulk discount preview

Base: ASMJ_Shoppe_Tutor_Connect_Study_Help_Direct_Answer_Fix.zip supplied earlier. This is not verified as the latest Render deployment.

Implemented:
- Product measurement unit (GRAM/MILLILITRE), integer base-unit stock, minimum quantity, increment and one optional vendor-configurable discount slab.
- Existing products remain piece-based when measurement unit is null.
- Vendor create/edit form supports the new settings. Price is per kg/litre for measured products.
- Server-side quote endpoint calculates subtotal, discount and total with BigDecimal.
- Product detail preview uses the server quote. Catalog and detail prevent incorrect legacy cart additions for measured products.
- Vendor list shows unit and stock labels.

Not implemented: measured checkout/cart/order/inventory decrement, multiple discount slabs, bill/payment chat, receipts, payment audit history, admin reporting or Android. Measured products cannot yet be purchased through the legacy cart; do not advertise this as production-ready ordering.

Validation: isolated javac pricing tests with a Product stub passed (2 L at ₹180 with 5% discount = ₹342, 500 ml = ₹90, invalid increment and excess stock rejected). Full Maven/Spring, Thymeleaf/browser, MongoDB and Render tests not run. Maven and wrapper unavailable in this environment.
