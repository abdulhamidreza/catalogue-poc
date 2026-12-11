# Catalogue PoC

A small product catalogue: Android app plus a Node API. Customers browse featured products, open a category, search, read a product, and send an enquiry. The sales inbox is a local Mailpit mailbox. No paid accounts.

## Demo

Home, a category, search, a product saved to the wish list, an enquiry sent, and the Saved tab. Recorded on emulators against the local API with [docs/media/demo.yaml](docs/media/demo.yaml).

| Phone | Tablet |
| --- | --- |
| <img src="docs/media/demo-phone.gif" alt="Phone demo" width="260"> | <img src="docs/media/demo-tablet.gif" alt="Tablet demo" width="560"> |

## Why this stack

The brief allows one client and one backend. This submission uses **Android (Kotlin, Jetpack Compose)** and **Node.js (TypeScript)**.

Android matches the Senior Android role this exercise is for, and it is one of the three allowed clients. TypeScript is the brief's preferred backend. The app never calls the Fake Store API. Product data, the email provider, and the look and feel each sit behind an interface so they can change without a rewrite. See [DECISIONS.md](DECISIONS.md).

## What you need

- Docker Desktop (or another engine that runs `docker compose`)
- Android Studio with an emulator, JDK 17, and Android SDK 35
- Nothing else. Mailpit, the API, and the product snapshot are in this repo.

## Run the backend (about 2 minutes)

From the repository root:

```bash
cp backend/.env.example backend/.env
docker compose up --build
```

- API: http://localhost:3000/health
- Sales inbox: http://localhost:8025

Leave that terminal open.

## Run the Android app

1. Open this folder in Android Studio and let Gradle sync.
2. Start a device emulator (not a physical phone, unless you change the base URL).
3. Run the `app` configuration.

To skip the build, download the latest debug APK from [Releases](https://github.com/abdulhamidreza/catalogue-poc/releases) and drag it onto a running emulator. The `apk-latest` release follows `main`. Each `android/*` branch has its own pre-release.

The emulator reaches the API at `http://10.0.2.2:3000`, which is the host machine's localhost. Override it in `local.properties` (see `local.properties.example`) with `catalogue.baseUrl=...` if you need a different host. Do not commit `local.properties`.

## Try the acceptance path

1. Home shows the five configured featured products.
2. Open a category. Top rated products are a section. The rest of that category is a second section.
3. Type a word and press Search. Only matching titles and descriptions remain.
4. Open a product. Press Enquire, fill name, email, and message, and submit.
5. The app shows Thank you. The email is in Mailpit at http://localhost:8025.

Turn the emulator's network off after home has loaded once. Home still shows the five saved products with an "offline, showing saved data" banner, including their images. Category, search, and product show an error with retry.

Beyond the criteria:

- **Save** on a product adds it to the wish list in the **Saved** tab. The list is stored on the device.
- **Stores** and **Account** are placeholder tabs that say "Coming soon".
- On a tablet or a wide window, a navigation rail replaces the bottom bar and product detail uses two panes.

Fake Store's image host is slow. The first time an image is requested it can take up to 20 seconds, and a grey "Image unavailable" placeholder shows if it times out. Leave the screen and come back, and it loads from the API's cache.

## Test

```bash
cd backend && npm ci && npm test
```

Android unit tests, from the repo root (or Android Studio):

```bash
./gradlew test
```

Maestro UI flows (emulator running, app installed, backend up):

```bash
maestro test .maestro
```

GitHub Actions has two workflows. **CI** runs the backend tests and the Android unit tests, and attaches a debug APK to the run. **CD** builds the same APK and publishes it as a GitHub Release with a stable download link, shown in the run summary.

## Docs

- [DECISIONS.md](DECISIONS.md) assumptions, cuts, and what grows next
- [AI_USAGE.md](AI_USAGE.md) tools, prompts, and time
- [docs/spec.md](docs/spec.md) acceptance behaviour
- [docs/frd.md](docs/frd.md) functional requirements
- [docs/test-plan.md](docs/test-plan.md)
- [docs/architecture.md](docs/architecture.md)
- [docs/benchmark.md](docs/benchmark.md)
- [docs/session-analysis.md](docs/session-analysis.md) time, models, agents, and the pull request stack
