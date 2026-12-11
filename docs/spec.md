# Spec

Behaviour the build has to show. Wording follows the brief. Where the brief is silent, the rule is the one in [DECISIONS.md](../DECISIONS.md).

## Home

Given five products have been chosen as featured, when the customer opens home, then those five products are shown.

Home shows the saved five straight away and refreshes them. If the refresh fails, home keeps the saved five and shows a banner: "offline, showing saved data". Images for those tiles come from Coil's disk cache.

## Category

Given products belong to categories, when the customer opens a category, then they see top rated products for that category and additional products in that category.

A failure shows an error and a retry action. Category is online-only.

## Search

Given the customer is looking for a product and has entered a term, when they press Search, then only products whose title or description contains that term are shown.

Search is online-only, with error and retry.

## Product

When the customer taps a product tile, they see that product's details. Online-only, with error and retry.

## Enquiry

Given the customer is on a product and presses Enquire, when they submit the form with contact details, then the sales inbox receives an email and the customer sees "Thank you".

The form is online-only. A failed submit stays on the form with the error. It does not say the email was sent.

## Wish list (beyond the brief)

When the customer presses Save on a product, it appears in the Saved tab. Pressing it again, or the heart on the Saved tab, removes it. The list is stored on the device and works offline.

## Layout

Every screen works on a phone and on a tablet. At 600dp and wider, a navigation rail replaces the bottom bar and product detail shows the image and the details side by side.

## Boundaries

- The client calls only this API.
- Secrets and environment-specific hosts are example files, not committed values.
- The reviewer can run the API with Docker Compose and the app on an Android emulator.
