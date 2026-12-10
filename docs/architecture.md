# Architecture

```mermaid
flowchart LR
  app[AndroidApp] --> api[NodeRouter]
  api --> source[ProductSource]
  source --> live[FakeStore]
  source --> fixture[JsonSnapshot]
  api --> mail[MailSender]
  mail --> mailpit[Mailpit]
  api --> images[ImageCache]
  images --> live
  app --> room[RoomFeaturedAndWishlist]
  app --> coil[CoilDiskCache]
```

## Backend

`createApp` builds an Express app from a config object and two ports: `ProductSource` and `MailSender`. Routes do not know about Fake Store or SMTP.

- `FakeStoreSource` performs the HTTP call.
- `FixtureSource` reads `backend/data/products.json`.
- `ResilientProductSource` tries live, then fixture. A live list is reused for five minutes and concurrent callers share one request.
- `ImageCache` fetches upstream images with a 20 second timeout, keeps them in memory, and backs off for a minute after a failure. The image route sends a placeholder PNG when it has nothing.
- `catalogue` chooses the five featured ids, splits a category, and filters search text.
- `enquiry` validates the body and sends one email.
- `express-rate-limit` sits on the `/api` router. Image requests skip it and use their own, looser limiter. Enquiry has a tighter limiter.

## Android

Gradle modules keep a contract away from Compose.

| Module | Role |
| --- | --- |
| `:core:model` | Product and enquiry types. No Android imports. |
| `:core:design` | Brand theme, top bar, search field, tiles, loading and empty states, phone and tablet width helpers. |
| `:core:network` | Retrofit API. Base URL is injected. |
| `:core:database` | Room store for the five featured products and the wish list. |
| `:feature:home:api` | Route and `HomeRepository`. |
| `:feature:home:impl` | Home screen, view model, network plus Room. |
| `:feature:catalog:api` | Category and search routes, `CatalogRepository`. |
| `:feature:catalog:impl` | Category and search screens. Online only. |
| `:feature:product:api` | Product route and `ProductRepository`. |
| `:feature:product:impl` | Details screen. Online only. |
| `:feature:enquiry:api` | Enquiry route and `EnquiryRepository`. |
| `:feature:enquiry:impl` | Form. Online only. |
| `:feature:wishlist:api` | Saved route and `WishlistRepository`. |
| `:feature:wishlist:impl` | Saved tab. Local only. |
| `:app` | Hilt application, bottom bar or navigation rail, navigation, Coil image loader. |

`api` modules are plain Kotlin. `impl` modules are Android libraries with Hilt. `:app` depends on the impl modules and never on Fake Store.

## Request path

The emulator calls `http://10.0.2.2:3000`. The API calls Fake Store from the container, or reads the snapshot. Enquiry mail goes to Mailpit on the compose network, port 1025. The reviewer reads it on port 8025 of the host.
