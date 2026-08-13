# Customer Cart & Order Service

A Spring Boot microservice implementing a shopping cart → checkout → order flow, built as a hands-on
project to practice concurrency-safe inventory handling, idempotent payment processing, and clean
DTO/entity separation in a JPA-based REST API.

## What this demonstrates

- **Concurrency-safe stock reservation** — uses a single atomic conditional `UPDATE` (check + decrement
  in one SQL statement) rather than a separate SELECT-then-UPDATE, avoiding a check-then-act race
  condition when multiple customers try to reserve the same limited stock simultaneously.
- **Price consistency at checkout** — the price a customer sees when adding an item to their cart is
  snapshotted at that moment (`CartItem.itemCostSnapshot`), not re-derived live, so a price change
  elsewhere in the system can't silently change what a customer is charged.
- **Idempotent payment handling** — a database-level unique constraint on `transactionRef` ensures a
  duplicate payment webhook/event (a real-world occurrence with most payment gateways) can't create two
  orders for the same transaction.
- **Find-or-create cart model** — one active cart per customer, looked up (not guessed) via the
  customer relationship.
- **Clean layering** — entities never leave the service layer directly; all API responses go through
  dedicated request/response DTOs to avoid exposing JPA internals (and avoiding circular-reference
  serialization issues from bidirectional entity relationships).

## Tech stack

- Java 17, Spring Boot, Spring Data JPA (Hibernate)
- MySQL
- Lombok
- Jakarta Bean Validation

## Running locally

1. Create a local MySQL database named `customer_order`.
2. Set the following environment variables (see your IDE's run configuration, or export them in your shell):
   - `DB_USERNAME` (defaults to `root` if unset)
   - `DB_PASSWORD` (required — the app will fail to start without it)
3. Run `ShGraphqlApplication`. Hibernate will create the schema automatically on first run
   (`ddl-auto=update`).

## API overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/cart/items` | Add an item to the customer's active cart (creates a cart if none exists) |
| PUT | `/cart/items` | Update quantity of an existing cart item, or add if not present |
| GET | `/cart/{custId}` | View the current active cart, including calculated total |

## Known limitations / not yet implemented

- Checkout, payment, and order-creation endpoints are still in progress.
- No authentication yet — `custId` is currently passed directly in request bodies rather than derived
  from a security context. This is a known simplification for the current stage of the project.
- The stock reservation TTL / abandoned-cart cleanup job described in the design is not yet wired up.
- A GraphQL starter dependency is present from initial project scaffolding but not currently used —
  all endpoints are REST.

## Design notes

The full design doc — including the concurrency, price-consistency, and idempotency decisions and the
tradeoffs considered for each — is available on request / in project notes.

