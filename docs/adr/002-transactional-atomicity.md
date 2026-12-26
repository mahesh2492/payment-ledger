# ADR 002: Enforce Atomic Transfers with Spring `@Transactional`

- **Status:** Accepted
- **Date:** 2026-12-26

## Context
In Stage 2, executing `accountRepository.save(sender)` without a surrounding transaction caused partial commits: when a `RuntimeException` occurred mid-transfer, the debit committed permanently while the credit never executed, causing money to vanish from the system.

## Decision
Wrap `TransferService.transfer()` in a single Spring `@Transactional` boundary so that debiting the sender, crediting the receiver, creating the `ledger_transactions` row, and inserting both `ledger_entries` rows succeed or roll back together. Rely on Hibernate dirty checking for managed `Account` entities instead of redundant `save()` calls.

## Consequences
- **Positive:** Prevents partial commits and keeps total system balance consistent when runtime exceptions occur.
- **Negative:** Database connections and row locks are held for the duration of the method; `@Transactional` alone does not prevent overdrafts or concurrent race conditions (addressed in Stage 3).