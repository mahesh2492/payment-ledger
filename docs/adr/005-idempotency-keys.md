# ADR 005: Database-Backed Idempotency Keys for Transfer Requests

- **Status:** Accepted
- **Date:** 2026-12-29

## Context
Even with `@Transactional` atomicity (ADR-002), non-negative balance checks (ADR-003), and pessimistic row-level locking (ADR-004), client retries after network timeouts or dropped responses caused valid duplicate transfers. Because each retry arrived as a new request, the server treated it as a separate logical operation and moved money again.

## Decision
1. Accept an optional `Idempotency-Key` HTTP header on `POST /api/transfers` and pass it into `TransferService.transfer(...)`.
2. Add `idempotency_key` and `request_hash` (SHA-256 of `fromId:toId:amount`) columns to `ledger_transactions` via `V5__add_idempotency_key.sql`, backed by a partial unique index (`WHERE idempotency_key IS NOT NULL`).
3. Before locking or mutating accounts, check `LedgerTransactionRepository.findByIdempotencyKey(idempotencyKey)`:
    - Same key + same `request_hash` → safe no-op replay (return `200 OK` without moving money again).
    - Same key + different `request_hash` → throw `IdempotencyConflictException` mapped to HTTP `409 Conflict` (`ProblemDetail`).

## Consequences
- **Positive:** Retries with the same `Idempotency-Key` will not double-charge, mismatched payload reuse is caught loudly with `409 Conflict`, and the partial unique index enforces uniqueness at the database layer without backfilling legacy rows.
- **Negative:** Clients must generate and persist a stable unique key per logical transfer attempt. Concurrent duplicate retries with the same key still rely on the DB unique constraint as the final guard (throwing a data-integrity exception if both race past the initial `SELECT`).