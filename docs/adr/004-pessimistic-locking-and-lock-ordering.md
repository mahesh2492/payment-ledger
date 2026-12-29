# ADR 004: Prevent Concurrent Double-Spends with Pessimistic Row-Level Locking

- **Status:** Accepted
- **Date:** 2026-12-29

## Context
Under PostgreSQL's default `READ COMMITTED` isolation level, standard `SELECT` queries do not lock rows. In Stage 3B, a 10-thread concurrent transfer test (`TransferConcurrencyTest`) sending `80` from an account with balance `100` allowed all 10 transfers to pass the `sender.getBalance() < amount` check simultaneously, producing 10 `DEBIT`/`CREDIT` pairs in `ledger_entries` while overwriting `accounts.balance` to `20` and `80` (silent lost updates). The `V4` `CHECK (balance >= 0)` constraint did not trigger because each thread computed a valid non-negative balance in memory.

## Decision
1. Add `AccountRepository.findByIdForUpdate(Long id)` annotated with `@Lock(LockModeType.PESSIMISTIC_WRITE)` so Hibernate issues `SELECT ... FOR UPDATE` inside the `@Transactional` boundary.
2. Acquire locks in deterministic ascending account ID order (`min(fromId, toId)` before `max(fromId, toId)`) to prevent deadlocks when two transfers move money in opposite directions (`A -> B` and `B -> A`) concurrently.
3. Keep `TransferConcurrencyTest` as a permanent regression test against real PostgreSQL.

## Consequences
- **Positive:** Serializes concurrent transfers touching the same accounts so `TransferConcurrencyTest` passes with `succeeded=1, rejected=9, alice=20, charlie=80` and keeps `ledger_entries` strictly in sync with `accounts.balance`.
- **Negative:** Under heavy contention on a single "hot" account (e.g., a platform fee account), threads block waiting on the row lock, reducing throughput and increasing latency.