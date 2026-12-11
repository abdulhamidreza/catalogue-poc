---
name: catalogue-poc
description: >-
  Build or change the catalogue proof of concept (Android Compose client and
  Node TypeScript API). Use when editing catalogue screens, the product API,
  enquiry email, offline home cache, Docker Compose, Maestro flows, or the
  assessment docs DECISIONS.md and AI_USAGE.md.
---

# Catalogue proof of concept

## Boundaries

- Product data is loaded only by the Node API. The Android client calls that API. Never add a Fake Store URL to the app.
- `ProductSource` is the product boundary. `MailSender` is the email boundary. Routes depend on those interfaces.
- Feature Gradle modules split into `api` (route and repository contract) and `impl` (Compose, ViewModel, Hilt).
- Configuration goes in `backend/.env.example` and `local.properties.example`. Do not commit secrets.

## Behaviour that must stay true

- Home shows the five ids in `FEATURED_PRODUCT_IDS`, in that order.
- A category response has `topRated` (at most three, highest rating first) and `additional` (the rest).
- Search runs on the button press and matches title or description, case-insensitive.
- A valid enquiry emails the sales inbox once and the UI shows `Thank you`.
- Home shows Room data first, and shows the banner `offline, showing saved data` only when the refresh fails. Category, search, product, and enquiry stay online-only and show an error with retry.
- The wish list is Room only and never calls the network.
- Coil disk cache is on so featured images survive offline.
- Screens adapt to phone and tablet widths with `isWideLayout()`, `readableWidth()`, and `ProductGridCells`.
- Colours come from `:core:design` tokens. No logo files.

## Assessment files

If a change alters an assumption or drops a behaviour, update `DECISIONS.md`. If it changes how the reviewer runs the project, update `README.md`.
