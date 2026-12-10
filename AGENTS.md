# Agent rules for this repository

Read this before changing the catalogue proof of concept.

- The Android app must not call fakestoreapi.com. Product HTTP belongs in the Node API, behind `ProductSource`.
- Do not commit secrets, `.env`, or `local.properties`. Change example files when a new variable is required.
- Keep feature contracts in the `api` module and Compose, Hilt, and I/O in the `impl` module.
- Enquiry is online-only. Do not claim an email was sent unless the API returned success.
- Category, search, and product are online-only. Only home may show saved featured products, and then it must show the banner `offline, showing saved data`.
- Do not copy third-party logos into the theme.
- Prefer a small change that keeps the five acceptance criteria true over a new feature.
- Record a behaviour change in DECISIONS.md when it is an assumption, a cut, or a new boundary.
