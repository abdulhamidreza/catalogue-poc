# Decisions and assumptions

The acceptance criteria leave gaps on purpose. These are the calls made so the build could move. Each one is something to defend in the follow-up.

## Assumptions

- **Featured products are chosen, not computed.** The home criteria say "I have chosen 5 products to be top rated." Those five ids live in `FEATURED_PRODUCT_IDS`. Changing the selection does not require a code change. Default ids are 11, 12, 3, 18, and 5, which are high-rated items in the public catalogue, but the rule is the configured list.
- **Category page splits into two sections.** "Top rated" is the three products in that category with the highest `rating.rate`. Ties break by id. "Also in this category" is everything else, same sort. A category with three or fewer products has an empty additional section.
- **Search is a button, not live filtering.** Match is a case-insensitive substring of title or description. An empty term returns 400 rather than the whole catalogue.
- **Enquiry fields are name, email, and message.** The criteria say "contact details" and do not list fields. Phone was left out. Both the app and the API reject a blank name, a bad email, or a blank message. Success copy is exactly "Thank you".
- **The sales inbox is Mailpit over SMTP locally.** A reviewer must not create an account. `MailSender` is the only mail port. On AWS the host is `log`, so an enquiry still succeeds and the body is written to CloudWatch. A later SES adapter would implement the same interface. The API also runs as a Lambda Function URL so a physical phone can reach it without USB port forwarding. App Runner can run the same Docker image when Docker is available.
- **Fake Store can fail during review.** `ProductSource` tries the live API, then a committed JSON snapshot. The JSON body includes `source: "live"` or `source: "fixture"`. The Android app still talks only to this API.
- **Rate limit protects the router without blocking a demo.** Default is 60 requests per minute per IP, and 10 per minute on `POST /api/enquiries`. Image requests have their own limit of 300 per minute, because one grid can ask for a dozen images and they must not spend the page budget. All values come from the environment.
- **Emulator base URL is configuration.** Default `http://10.0.2.2:3000` is in `local.properties.example`, not a secret, and is not the only place the host can be set. The debug app allows cleartext HTTP so the emulator can reach that local API. A deployed API would be HTTPS and this flag would come off.
- **Look and feel follows the Officeworks brand, without its artwork.** The app name is "Officeworks Catalogue" and the top bar shows the name as plain text. Navy `#001080`, red `#D7122D`, and green call-to-action `#108600` were sampled from the public Play Store listing. The launcher icon is our own shape in those colours. No logo files or copied imagery are in the repo. Every colour is a token in `:core:design`, so a real design system can replace them.
- **The Fake Store image host is slow, so the API caches.** Upstream images take 7 to 30 seconds, and sometimes never arrive. The API keeps the product list for five minutes, keeps each image in memory once fetched, shares one upstream request between callers, waits 20 seconds, and starts fetching featured images when home is requested. A failed image returns a placeholder PNG marked `no-store`, so the app asks again next time. A real image is sent with a 30-day cache header, and Coil keeps it in its disk cache. The app loads `/api/products/:id/image`, never the upstream URL.
- **Home shows saved data first, then refreshes.** Saved featured products appear straight away with a thin progress bar. The "offline, showing saved data" banner appears only when the refresh fails. Returning to the app refreshes home.
- **The wish list is stored on the device.** Save on the product screen adds the product to a Room table, and the Saved tab lists it, offline included. There are no accounts in this proof of concept, so the list does not sync. It is the only other screen that shows saved data, and it has no network dependency.
- **Stores and Account are placeholder tabs.** They make the navigation look like the real app and say "Coming soon". Nothing behind them is in scope.
- **Phones and tablets share one layout code path.** At 600dp and wider, a navigation rail replaces the bottom bar, product detail becomes two panes, and forms and search are capped at a readable width. Grids use adaptive columns, so a tablet shows five tiles in a row.
- **Autofill hints are not on the enquiry form.** Compose 1.7 has no stable autofill API. Fields set keyboard types and IME actions instead.

## Dropped or simplified, and why

- **Offline enquiry queue.** The form needs the network. Saving leads in Room and flushing them with WorkManager is the right next product step, and it needs idempotency so a retry does not email sales twice. It is not an acceptance criterion, and a wrong "we already emailed sales" message would be worse than a clear error. Home and the local wish list are the only offline screens.
- **Category and search are one feature module.** They are the same list screen with two routes. Separate Gradle modules would repeat the list UI for no boundary the product needs yet. Home, product, and enquiry stay separate api/impl pairs.
- **No SES class beyond the interface.** Docker Compose remains the reviewer path. The AWS Lambda Function URL is extra so a phone can call the API. App Runner is documented but not required to run the assessment.
- **Maestro does not run in GitHub Actions.** An emulator job blows the "reviewer is unblocked" goal and the time box. Maestro runs locally. CI runs unit tests and attaches a debug APK to the run. CD publishes the same debug APK as a GitHub Release so it has a stable download link. It is a debug build pointed at `10.0.2.2:3000`, not a store release, so no signing keys are needed.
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
