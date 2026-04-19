# Cinema Tickets

## What this is

This is my solution to the DWP cinema ticket coding exercise. The task was to implement a `TicketService` that handles ticket purchases, works out the correct cost and number of seats, and rejects anything that breaks the business rules.

---

## How I approached it

My first instinct was to keep things simple and not over-engineer it. The brief asked for a `TicketService` implementation, so that's what I focused on.

The one thing I did pull out into a separate class was the business logic. I didn't want all the validation and calculation sitting inside `TicketServiceImpl` — it would have made it harder to read and harder to test. So I created `TicketValidationService` to handle all of that, and kept `TicketServiceImpl` focused on just orchestrating the flow.

The purchase flow works like this:

1. `TicketServiceImpl` receives the request
2. It passes everything to `TicketValidationService` to check the rules
3. If anything is invalid, an exception is thrown straight away — no payment, no seat reservation
4. If everything looks fine, it calculates the cost and seats, then calls the external services

I made sure payment and reservation are only called after validation passes. Payment is irreversible so it felt wrong to call it before checking everything is valid.

---


## Business rules covered

I went through the spec carefully and these are all the cases I handle:

- You need at least one Adult if you want Child or Infant tickets
- Infants sit on an Adult's lap, so you can't have more Infants than Adults
- Infants don't pay and don't get a seat
- Maximum of 25 tickets per transaction
- Account ID has to be a positive number — anything zero or below gets rejected
- You can't buy zero tickets

---

## Ticket prices

| Type | Price | Gets a seat |
|---|---|---|
| Adult | £25 | Yes |
| Child | £15 | Yes |
| Infant | £0 | No |

---

## Constraints

- `TicketService` interface left unchanged
- Nothing in `thirdparty.*` has been touched
- `TicketTypeRequest` is immutable — final class, private final fields, no setters

---



## Tests

I used JUnit 5 and Mockito. The external services are mocked so the tests focus purely on whether the business rules are being applied correctly. Tests are split into groups covering account ID checks, ticket limits, adult presence, the infant lap rule, cost calculations, seat calculations, and making sure the external services are called correctly.
