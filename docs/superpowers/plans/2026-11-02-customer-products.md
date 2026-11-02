# Customer products

Goal: Connect the existing product list and product detail GET APIs to customer pages.

Use React, the existing manual pathname router, API wrapper, and store header/footer. Keep admin behavior. Render only DANG_BAN products for customers. Show API fields without inventing prices or cart variants.

- Add /san-pham and /san-pham/:id routes and customer components.
- Fetch product lists and detail independently with stale-request protection, loading, retry, empty and unavailable states.
- Add client-side search/category filtering, image gallery and accessible links.
- Connect header search, catalog navigation and a homepage collection link.
- Verify build, lint, API states, customer navigation and mobile layout.

Validation: production build and diff whitespace check pass. Existing lint warnings remain in auth, cart and admin files; new storefront code has no warnings. Browser checks cover real API empty state and isolated fixtures for list/detail navigation, stopped products, search, categories, gallery, loading, retry and query deep links at 1440, 768 and 390 pixels. Existing header/footer retain visual audit findings (small text, decorative elements); no site-wide redesign was performed.
