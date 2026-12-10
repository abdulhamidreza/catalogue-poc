# Decisions and assumptions

The acceptance criteria leave gaps on purpose. These are the calls made so the build could move. Each one is something to defend in the follow-up.

## Assumptions

- **Featured products are chosen, not computed.** The home criteria say "I have chosen 5 products to be top rated." Those five ids live in `FEATURED_PRODUCT_IDS`. Changing the selection does not require a code change. Default ids are 11, 12, 3, 18, and 5, which are high-rated items in the public catalogue, but the rule is the configured list.
- **Category page splits into two sections.** "Top rated" is the three products in that category with the highest `rating.rate`. Ties break by id. "Also in this category" is everything else, same sort. A category with three or fewer products has an empty additional section.
- **Search is a button, not live filtering.** Match is a case-insensitive substring of title or description. An empty term returns 400 rather than the whole catalogue.
- **Enquiry fields are name, email, and message.** The criteria say "contact details" and do not list fields. Phone was left out. Both the app and the API reject a blank name, a bad email, or a blank message. Success copy is exactly "Thank you".
- **The sales inbox is Mailpit over SMTP.** A reviewer must not create an account. `MailSender` is the only mail port. A later SES adapter would implement the same interface and read credentials from the environment. No CDK stack is deployed. The API container is the AWS-compatible unit (ECS, App Runner, or Fargate could run the same image). That deployment is not part of this proof of concept.
- **Fake Store can fail during review.** `ProductSource` tries the live API, then a committed JSON snapshot. The JSON body includes `source: "live"` or `source: "fixture"`. The Android app still talks only to this API.
- **Rate limit protects the router without blocking a demo.** Default is 60 requests per minute per IP, and 10 per minute on `POST /api/enquiries`. Both values come from the environment.
- **Emulator base URL is configuration.** Default `http://10.0.2.2:3000` is in `local.properties.example`, not a secret, and is not the only place the host can be set. The debug app allows cleartext HTTP so the emulator can reach that local API. A deployed API would be HTTPS and this flag would come off.
- **Look and feel is our own Material 3 palette.** Red, white, black, and yellow follow a familiar Australian retail site. No logo, wordmark, or copied imagery.
- **Featured images ignore HTTP cache headers.** Coil's disk cache is enabled, and `respectCacheHeaders` is off, because image responses are cached for a day by our own API. The app loads `/api/products/:id/image`. The API fetches the upstream file. Only the five featured products are kept in Room.

## Dropped or simplified, and why

- **Offline enquiry queue.** The form needs the network. Saving leads in Room and flushing them with WorkManager is the right next product step, and it needs idempotency so a retry does not email sales twice. It is not an acceptance criterion, and a wrong "we already emailed sales" message would be worse than a clear error. Home is the only offline screen.
- **Category and search are one feature module.** They are the same list screen with two routes. Separate Gradle modules would repeat the list UI for no boundary the product needs yet. Home, product, and enquiry stay separate api/impl pairs.
- **No deployed AWS, no SES class beyond the interface.** The brief says infrastructure must be AWS-compatible if it is included. Docker Compose is the reviewer path. Shipping a CDK app the reviewer must not deploy would add files nobody runs.
- **Maestro does not run in GitHub Actions.** An emulator job blows the "reviewer is unblocked" goal and the time box. Maestro runs locally. CI runs unit tests and publishes a debug APK.
- **One catalogue feature for category and search** is the module cut. The screens themselves both exist.

## How this can grow

- Swap `ProductSource` for a database or a commerce platform. Routes stay.
- Swap `MailSender` for SES. The enquiry route stays.
- Swap `:core:design` tokens when creative lands. Screens use the theme, not raw hex values.
- Feature `api` modules are the contracts other features and a future second client can share. `impl` modules are the Compose and Hilt details.
- The five featured ids are already data, so merchandising can change them without a release of business rules. A later admin screen would edit the same config.

## Another day

- Queue offline enquiries with a client-generated id and ignore duplicates on the server.
- Cache category responses the customer has already opened.
- Pagination once the catalogue is larger than the Fake Store sample.
- A real SES adapter and an App Runner service definition, still with Mailpit as the local adapter.
- Screenshot tests for the Compose previews.

## Time

Filled in [AI_USAGE.md](AI_USAGE.md) after the build, including anything past the 2–3 hour box.
