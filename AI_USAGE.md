# AI usage

## Tools and models

- Grok 4.7 in Cursor planned the repository, wrote the implementation, opened the pull requests, and applied the review verdict.
- Composer 2.5 was the planned model for pull requests and test runs. It was not used. Those commands ran in the Grok 4.7 session.
- Two Grok 4.6 reviews read the submission diff. The same Grok 4.7 session decided which comments to apply. The clock, the models, and the pull request stack are in [docs/session-analysis.md](docs/session-analysis.md).

Instruction files committed with the repo: [AGENTS.md](AGENTS.md) and [.cursor/skills/catalogue-poc/SKILL.md](.cursor/skills/catalogue-poc/SKILL.md). The spec is [docs/spec.md](docs/spec.md).

## Prompts that shaped the solution

1. The brief: one client, one backend, no Fake Store calls from the client, a local run in under 10 minutes, no paid accounts, no committed secrets, and a written record of assumptions.
2. Home offline is only the five featured products in Room, with the banner "offline, showing saved data". Category, search, and product stay online-only. The enquiry form stays online-only.
3. Multi-module Android with an `api` contract and an `impl` module, Hilt, Compose previews, and a rate limit on the API router.
4. Stack the work on branches, and still leave one pull request into `main` open because that is what the brief grades.
5. Sample a red, white, black, and yellow retail palette. Do not copy logos. Replaced in the refinement pass by the Officeworks name and its navy, red, and green, still without logo files.
6. Refinement pass: review the UI against the brief, then fix the offline banner, image loading, navigation, product and enquiry layouts, add a local wish list, tablet layouts, and a CD release for the APK.

## Mistakes caught

- The product screen used Coil before that module depended on it. The debug compile failed, and the dependency was added.
- Home view model tests read state before anything was subscribed, so the list was empty. The tests now collect on the test scheduler and advance it.
- The app could not see route constants because the impl modules depended on their api modules with `implementation`. They now export them with `api`.
- Compose's `testTagsAsResourceId` is experimental. The activity opts in so Maestro can tap stable ids.
- An offline Gradle run could not resolve the Android plugin. The real build used the network and succeeded.
- The offline banner showed on every launch, because cached data was labelled offline before the network answered. Cached and offline are now separate states.
- Most images showed as broken. Fake Store's image host takes 7 to 30 seconds, the API gave up after 5, and image requests used up the page rate limit. The API now caches the product list and images, waits longer, and gives images their own limit.
- Category chips disappeared on home because the grid kept the first product in view when headers were inserted above it.
- A Maestro step that hid the keyboard pressed Back and left the enquiry screen. It now scrolls to the submit button instead.
- On a fresh tablet emulator, Gboard's stylus prompt covered the search field and failed a flow. That was the emulator, not the app.

## Time

The clock is in [docs/session-analysis.md](docs/session-analysis.md). Short version: 15 minutes to read the email at 11:00, about an hour of morning scope questions, then about 50 minutes from the 10:25 PM restart through the emulator. Together that is about 2 hours, inside the brief's 2–3 hour box. A line written during the build that said "about 2 hours building" was a guess and is withdrawn.

## Review verdict

Two independent reviews read the tip, one for acceptance behaviour and one for secrets and mail. Applied:

- Mailpit SMTP no longer fails Node's certificate check, so an enquiry can reach the inbox.
- Fake Store fetches time out after 5 seconds and fall back to the snapshot.
- Cancelled loads are not treated as offline.
- The enquiry button ignores a second tap while a send is in flight.
- Product images are proxied by the API, so the app does not open fakestoreapi.com.
- Published ports bind to 127.0.0.1. Cleartext HTTP is debug-only. Home refetches when the screen resumes so a later failure can show the offline banner.

Left as written: a full HTTP-status map on the form, and an enquiry-specific rate-limit test. The generic error already avoids claiming the email was sent.

The brief's box is 2–3 hours. The elapsed sessions are about 2 hours, so this is inside the box. The multi-module split, home cache, Maestro flows, and CI APK are still called out in [DECISIONS.md](DECISIONS.md), because they are extras on the five acceptance criteria even though they fit in the clock.
