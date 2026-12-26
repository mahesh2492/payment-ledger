# ADR 001: Store Money in Minor Units and Record Double-Entry Audit Trails

- **Status:** Accepted
- **Date:** 2026-12-26

## Context
In Stage 1A, storing balances as `DOUBLE PRECISION` (`double` in Java) caused binary floating-point rounding drift (`0.10 + 0.20 = 0.30000000000000004`). Additionally, mutating `accounts.balance` in place left no immutable history of transfers, making reconciliation and debugging impossible.

## Decision
1. Store monetary amounts and account balances as `BIGINT` minor units (`long` in Java, e.g., paise/cents) paired with an explicit `CHAR(3)` currency code (`V2__use_minor_units.sql`).
2. Add append-only double-entry tables (`ledger_transactions` and `ledger_entries`) in `V3__add_double_entry_tables.sql` with `CHECK` constraints enforcing positive amounts (`amount > 0`) and valid directions (`DEBIT`, `CREDIT`).
3. Enforce currency matching between sender and receiver before recording any transfer.

## Consequences
- **Positive:** Eliminates floating-point rounding errors; every balance change has an immutable, queryable audit trail.
- **Negative:** Callers must convert display units (rupees/dollars) to and from minor units; requires extra rows per transfer (1 transaction + 2 entries).