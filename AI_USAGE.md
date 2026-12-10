# AI usage

## Tools and models

- Grok 4.7 in Cursor planned the repository and wrote the implementation.
- Composer 2.5 creates the pull requests.
- Two Grok 4.6 reviews read the submission diff, and Grok 4.7 accepts or rejects their comments. That pass is recorded at the bottom of this file after it runs.

Instruction files committed with the repo: [AGENTS.md](AGENTS.md) and [.cursor/skills/catalogue-poc/SKILL.md](.cursor/skills/catalogue-poc/SKILL.md). The spec is [docs/spec.md](docs/spec.md).

## Prompts that shaped the solution

1. The brief: one client, one backend, no Fake Store calls from the client, a local run in under 10 minutes, no paid accounts, no committed secrets, and a written record of assumptions.
2. Home offline is only the five featured products in Room, with the banner "offline, showing saved data". Category, search, and product stay online-only. The enquiry form stays online-only.
3. Multi-module Android with an `api` contract and an `impl` module, Hilt, Compose previews, and a rate limit on the API router.
4. Stack the work on branches, and still leave one pull request into `main` open because that is what the brief grades.
5. Sample a red, white, black, and yellow retail palette. Do not copy logos.

## Mistakes caught

- The product screen used Coil before that module depended on it. The debug compile failed, and the dependency was added.
- Home view model tests read state before anything was subscribed, so the list was empty. The tests now collect on the test scheduler and advance it.
- The app could not see route constants because the impl modules depended on their api modules with `implementation`. They now export them with `api`.
- Compose's `testTagsAsResourceId` is experimental. The activity opts in so Maestro can tap stable ids.
- An offline Gradle run could not resolve the Android plugin. The real build used the network and succeeded.

## Time

| Phase | Rough time |
| --- | --- |
| Planning and reading the brief | 45 minutes |
| Building | about 2 hours |
| Testing | about 30 minutes, overlapping the end of the build |
| Reviewing | about 20 minutes |

## Review verdict

Two independent reviews read the tip, one for acceptance behaviour and one for secrets and mail. Applied:

- Mailpit SMTP no longer fails Node's certificate check, so an enquiry can reach the inbox.
- Fake Store fetches time out after 5 seconds and fall back to the snapshot.
- Cancelled loads are not treated as offline.
- The enquiry button ignores a second tap while a send is in flight.
- Product images are proxied by the API, so the app does not open fakestoreapi.com.
- Published ports bind to 127.0.0.1. Cleartext HTTP is debug-only. Home refetches when the screen resumes so a later failure can show the offline banner.

Left as written: a full HTTP-status map on the form, and an enquiry-specific rate-limit test. The generic error already avoids claiming the email was sent.

The brief's box is 2–3 hours. This submission is over that box. The extra time is the multi-module split, the home cache, Maestro flows, and the CI APK, which are called out in [DECISIONS.md](DECISIONS.md). The five acceptance criteria do not depend on those extras.
