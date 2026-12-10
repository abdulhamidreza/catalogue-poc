# AI usage

Updated again at the end of the build with the real time split, the prompts that mattered, and the mistakes that were caught. The notes below are the direction given before code.

## Tools and models

- Grok 4.7 in Cursor for planning and implementation.
- Composer 2.5 for pull request creation, test runs, and other mechanical steps when that split is cheaper.
- Grok 4.6 for two independent reviews of the submission diff.
- Grok 4.7 again as the orchestrator that accepts or rejects review comments.

Instruction files in the repo: [AGENTS.md](AGENTS.md) and [.cursor/skills/catalogue-poc/SKILL.md](.cursor/skills/catalogue-poc/SKILL.md). The spec is [docs/spec.md](docs/spec.md).

## Prompts that shaped the solution

1. The brief itself: one client, one backend, no direct Fake Store calls from the client, local run in under 10 minutes, no paid accounts, no committed secrets, and a written record of assumptions.
2. Home offline is only the five featured products in Room, with the banner "offline, showing saved data". Category, search, and product stay online-only. Enquiry stays online-only.
3. Multi-module Android with an `api` contract and an `impl` module, Hilt, Compose previews, and a rate limit on the API router.
4. Stack the work on branches, and still leave one pull request into `main` open because that is what the brief grades.
5. Sample a red, white, black, and yellow retail palette. Do not copy logos.

## Mistakes caught

Filled in after tests and review. See the final section of this file on the submission branch.

## Time

| Phase | Rough time |
| --- | --- |
| Planning and reading the brief | 45 minutes, before implementation |
| Building | filled in on submission |
| Testing | filled in on submission |
| Reviewing | filled in on submission |

The brief's box is 2–3 hours. Going over is recorded here rather than hidden.
