# Architecture

```mermaid
flowchart LR
  app[AndroidApp] --> api[NodeRouter]
  api --> source[ProductSource]
  source --> live[FakeStore]
  source --> fixture[JsonSnapshot]
  api --> mail[MailSender]
  mail --> mailpit[Mailpit]
  app --> room[RoomFeaturedCache]
  app --> coil[CoilDiskCache]
```

## Backend

`createApp` builds an Express app from a config object and two ports: `ProductSource` and `MailSender`. Routes do not know about Fake Store or SMTP.

- `FakeStoreSource` performs the HTTP call.
- `FixtureSource` reads `backend/data/products.json`.
- `ResilientProductSource` tries live, then fixture.
- `catalogue` chooses the five featured ids, splits a category, and filters search text.
- `enquiry` validates the body and sends one email.
- `express-rate-limit` sits on the `/api` router. Enquiry has a tighter limiter.

## Android

Gradle modules keep a contract away from Compose.

| Module | Role |
| --- | --- |
| `:core:model` | Product and enquiry types. No Android imports. |
| `:core:design` | Material 3 theme and shared tiles. |
| `:core:network` | Retrofit API. Base URL is injected. |
| `:core:database` | Room store for the five featured products. |
| `:feature:home:api` | Route and `HomeRepository`. |
| `:feature:home:impl` | Home screen, view model, network plus Room. |
| `:feature:catalog:api` | Category and search routes, `CatalogRepository`. |
| `:feature:catalog:impl` | Category and search screens. Online only. |
| `:feature:product:api` | Product route and `ProductRepository`. |
| `:feature:product:impl` | Details screen. Online only. |
| `:feature:enquiry:api` | Enquiry route and `EnquiryRepository`. |
| `:feature:enquiry:impl` | Form. Online only. |
| `:app` | Hilt application, navigation, Coil disk cache. |

`api` modules are plain Kotlin. `impl` modules are Android libraries with Hilt. `:app` depends on the impl modules and never on Fake Store.

## Request path

The emulator calls `http://10.0.2.2:3000`. The API calls Fake Store from the container, or reads the snapshot. Enquiry mail goes to Mailpit on the compose network, port 1025. The reviewer reads it on port 8025 of the host.
