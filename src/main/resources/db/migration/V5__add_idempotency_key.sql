ALTER TABLE ledger_transactions
    ADD COLUMN idempotency_key VARCHAR(128),
    ADD COLUMN request_hash VARCHAR(64);

CREATE UNIQUE INDEX uq_ledger_transactions_idempotency_key
    ON ledger_transactions (idempotency_key)
    WHERE idempotency_key IS NOT NULL;