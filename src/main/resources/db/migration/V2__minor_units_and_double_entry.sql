-- Convert accounts.balance from DOUBLE PRECISION to BIGINT minor units
ALTER TABLE accounts
    ALTER COLUMN balance TYPE BIGINT USING ROUND(balance * 100)::BIGINT;
