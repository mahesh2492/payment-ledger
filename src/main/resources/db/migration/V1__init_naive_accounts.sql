CREATE TABLE accounts (
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(120)     NOT NULL,
    currency CHAR(3)          NOT NULL,
    balance  DOUBLE PRECISION NOT NULL
);