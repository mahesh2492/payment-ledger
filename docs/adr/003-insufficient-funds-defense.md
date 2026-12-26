# ADR 003: Enforce Non-Negative Balances at Both Application and Database Layers

- **Status:** Accepted
- **Date:** 2026-12-26

## Context
Even with `@Transactional` atomicity (ADR-002), a transfer requesting more than the sender's available balance committed cleanly and drove the sender's balance negative (overdraft).

## Decision
1. Add an explicit pre-mutation check in `TransferService.transfer()` throwing `InsufficientFundsException` when `sender.getBalance() < amount`.
2. Map `InsufficientFundsException` to HTTP `422 Unprocessable Entity` via `ApiExceptionHandler` using Spring's RFC 7807 `ProblemDetail`.
3. Add a PostgreSQL `CHECK (balance >= 0)` constraint (`V4__add_non_negative_balance_check.sql`) as a last line of defense against any future code path or manual query attempting to overdraft an account.

## Consequences
- **Positive:** Prevents invalid negative balances cleanly with structured `422` errors; DB constraint enforces the invariant regardless of caller.
- **Negative:** Application check alone is still vulnerable to concurrent double-spend race conditions (two requests reading the same balance simultaneously)—addressed in Stage 3B.