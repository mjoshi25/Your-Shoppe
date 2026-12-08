# ASMJ Shoppe — Remaining UI Coverage Update

## Source baseline
Continues from the user-provided Milestones 5–9 source archive.

## Scope
A shared presentation-only visual pass was added for existing pages that were not the primary focus of Milestones 2–9:
- Customer, vendor and admin dashboard cards and metrics
- Authentication and registration pages
- Profile/settings forms
- Notifications and alert lists
- Chat inbox, conversation and message composer
- Admin/vendor operational panels, tables, forms and advertising management
- Complaints, approvals, bookings and detail panels
- Jobs/employer/candidate pages and other marketplace directories
- Responsive table overflow, mobile stacking and reduced-motion support

## Compatibility safeguards
- No Java controllers, services, repositories, entities, database schemas, endpoints, authorization rules or business calculations were changed.
- Existing Thymeleaf templates, form actions, CSRF inputs, field names, route links and conditional expressions were retained.
- Changes are limited to shared CSS styling, stylesheet cache-busting references (`v=90`) and this note.

## Validation status
- ZIP integrity: to be checked after packaging.
- Maven build: not run in this environment.
- Browser/device visual testing: not run.
- Render production: not deployed.

## Local test checklist
1. Run `mvn clean package`.
2. Review login, registration and terms pages.
3. Review customer orders, wishlist, offers, alerts, complaints and settings.
4. Review vendor products, orders, inventory, customers, commissions, coupons, advertising and rental operations.
5. Review admin accounts, approvals, master data, products, orders, commissions, reports, advertising and rental driver accounts.
6. Review chat, notifications, jobs, services, emergency, directory and classified pages.
7. Test at desktop, tablet and mobile widths; confirm all tables remain horizontally accessible and all forms remain usable.
8. Do not deploy to Render until functional and visual regression testing passes.
