# 0002. Idempotency keys in their own table, with one retry

- Status: accepted
- Rules: ARCH-03, ARCH-05, DB-02, DB-03

## Context

A client that loses the connection cannot know whether its payment was stored. If it sends the
payment again, the service must not store a second one. Two copies of a request can also arrive at
the same time, so checking for an earlier payment before the insert is not enough.

The solution must work on Postgres, Oracle and SQL Server with the same SQL. After a failed insert,
Postgres refuses every further statement in that transaction.

## Decision

`POST /api/v1/payments` requires an `Idempotency-Key` header of 1 to 255 visible ASCII characters.

- **Storage.** The table `payment_idempotency_key` has the key as its primary key and refers to the
  payment. The payment and its key are inserted in one transaction, so the database decides which of
  two simultaneous requests wins.
- **Retry.** `PaymentRecorder` makes one attempt in one transaction. `PaymentService` has no
  transaction of its own. If the key is taken, it calls `PaymentRecorder` once more. That attempt
  gets a new transaction and finds the payment of the request that won.
- **Same key, same payment.** The original payment is returned with status 201, as the first time.
- **Same key, different payment.** The answer is 422. The service compares the accounts, amount and
  currency with the stored payment, so `10.5` and `10.50` are the same amount.
- **Client.** The web form keeps a key until its payment is confirmed. Changed details get a new key.

## Alternatives

- **A key column on `payment`.** Existing payments have no key, and a unique constraint in SQL Server
  allows only one null. That engine would need a filtered index, and the large table would change.
- **`insert ... on conflict` or `merge`.** The first exists only in Postgres. `merge` can still fail
  with a duplicate key when requests are simultaneous, so it would need the retry as well.
- **A stored hash of the request.** The payment already holds every field to compare. A hash would
  also treat `10.5` and `10.50` as different.
- **A lock or cache outside the database.** It adds a system to run, and it cannot commit together
  with the payment.

## Consequences

- Clients that do not send the header get 400. Release clients that send it before the backend.
- The previous version of the service ignores the new table, so the release can be rolled back.
  While the previous version runs, it does not prevent duplicates.
- Keys never expire, so the table grows by one row for each payment. Deleting old keys needs a
  decision on how long a client may retry.
- The web form keeps its keys in memory. A payment entered again after a page reload gets a new key
  and can be a duplicate.
- The service has no authentication, so all callers share one set of keys. When it gets
  authentication, keys must belong to a caller. Otherwise one caller could receive another's payment.
- A new operation that creates something and can be retried should follow this pattern.
