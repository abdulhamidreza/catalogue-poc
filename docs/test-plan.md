# Test plan

Critical path first. UI flows are local. CI does not boot an emulator.

## Backend (Vitest, CI)

- Featured endpoint returns the configured five ids in order, and reports `source`.
- Unknown featured id is skipped rather than failing the whole page.
- Category response splits top rated and additional, highest rating first.
- Search matches title and description, ignores case, and rejects an empty term.
- Enquiry rejects invalid bodies and, when valid, calls `MailSender` once with the sales inbox and the product title.
- When the live source throws, the fixture source is used and `source` is `fixture`.
- The third request in a window of two is HTTP 429. Image requests use their own limit.
- A live product list is reused, shared between concurrent callers, and refreshed in the background.
- The image cache shares one upstream request, sends a browser-like User-Agent, and backs off after a failure. A failed image returns the placeholder with `no-store`.

## Android unit (JVM, CI)

- Home repository emits network data and writes it through the featured store.
- Home repository emits the stored five as refreshing first, and the offline flag only after the network throws.
- Home repository emits an error when the network throws and the store is empty.
- Home view model refetches on later resumes and keeps categories and the banner on screen while it refreshes.
- Category and product view models expose error and recover when retry succeeds. Blank searches are ignored.
- Enquiry validation reports every invalid field at once, and does not call the API.
- Product Save toggles the wish list. The wish list repository saves, lists, and removes.

## Room

A unit test maps a product through the entity and back. The offline policy is tested against a fake store so CI does not need a device. The Room database is the production store behind that same interface.

## Maestro (local)

`.maestro/` covers home, category, search (including no results), product, enquiry with validation errors and success, tab navigation, and saving and removing a wish list item. Preconditions: emulator, debug app installed, `docker compose up`. Run it on a phone and on a tablet emulator.

## Benchmark

[benchmark.md](benchmark.md) is the checklist an agent re-runs after implementation. Results go to [benchmark-results.md](benchmark-results.md).

## Not automated

Mailpit's web UI is checked by opening http://localhost:8025 after the enquiry test or the Maestro flow. CI asserts the mail port was called. It does not start Mailpit.
