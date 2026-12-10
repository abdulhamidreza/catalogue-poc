# Functional requirements

## Users

One role: a customer browsing the catalogue and asking about a product. There is no login. Sales reads Mailpit. There is no admin UI. Featured products are chosen in configuration.

## FR-1 Home

The home screen shows the five configured products in the configured order. Each tile shows image, title, and price. Tapping a tile opens the product. A category control opens that category.

## FR-2 Category

The category screen has two groups: top rated (up to three) and the rest. Both groups use the same tile. The customer can move from a tile to the product screen.

## FR-3 Search

A text field and a Search button. Results use the same tile as category. No request is sent until the button is pressed.

## FR-4 Product

The product screen shows image, title, price, rating, category, and description, plus Save and Enquire actions.

## FR-5 Enquiry

The form collects name, email, and message. Submit calls `POST /api/enquiries` with the product id. On success the customer sees "Thank you" and Mailpit contains one email to the sales inbox with the product title and the contact details. Validation errors stay on the form.

## FR-6 Offline home

After featured products have been stored, a later failure to reach the API still shows those five products and the banner "offline, showing saved data". Category, search, product, and enquiry do not show cached data.

## FR-7 Images

Featured tile images remain visible offline because Coil disk cache is enabled. An image the API cannot fetch shows a placeholder, and the app asks again next time.

## FR-8 Operability

`docker compose up --build` starts the API and Mailpit. `GET /health` does not require a product call. The API rate-limits the router using environment values.

## FR-9 Wish list

Save on the product screen adds the product to a local wish list. The Saved tab lists saved products, opens them, and removes them. No network is used.

## FR-10 Phone and tablet

All screens adapt to the window width. Wide windows get a navigation rail, a two-pane product screen, and width-capped forms.

## Out of scope

Accounts, cart, checkout, payment, push, offline enquiry queue, and a deployed cloud environment.
