# Benchmark

Re-run after a change. Record pass or fail in [benchmark-results.md](benchmark-results.md). A failed critical-path row is a defect, not a note.

## Critical path

1. `GET /api/products/featured` returns five products, in configured order, from the fixture when the live source fails.
2. `GET /api/categories/:category/products` returns `topRated` and `additional`. `topRated` length is at most 3. Every product belongs to that category. Ratings in `topRated` are greater than or equal to ratings in `additional`.
3. `GET /api/products/search?q=` with a known word returns only products whose title or description contains it, case-insensitive. An empty `q` is 400.
4. `GET /api/products/:id` returns one product. An unknown id is 404.
5. `POST /api/enquiries` with a valid body calls the mail sender once. An invalid email is 400 and does not send.
6. The Android home view model or repository shows stored products and the offline state when refresh throws.
7. The Android enquiry validator blocks blank name, invalid email, and blank message before the network.
8. Category and product error states expose a retry that can succeed on the next call.
9. `git grep` of the Android source finds no `fakestoreapi.com` host.
10. `git grep` finds no committed `.env` with real secrets and no `local.properties` in git. `.env.example` exists.

## Extra behaviour

11. Router rate limit returns 429 once the configured window is exceeded.
12. Coil image loader is built with a disk cache in the application class.
13. Home copy includes the exact banner text `offline, showing saved data`.
14. `.maestro/` contains flows for home, category, search, product, and enquiry.
15. GitHub Actions workflow assembles a debug APK and uploads it.

## How to run the automated rows

```bash
cd backend && npm test
./gradlew :feature:home:impl:testDebugUnitTest :feature:catalog:impl:testDebugUnitTest :feature:product:impl:testDebugUnitTest :feature:enquiry:impl:testDebugUnitTest :core:database:testDebugUnitTest :app:testDebugUnitTest
```

Rows 14 and 15 are file checks. Maestro execution is manual on an emulator and is recorded separately.
