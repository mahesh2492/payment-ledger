package com.payment.ledger.exception;

public class InsufficientFundsException extends RuntimeException {
    private final Long accountId;
    private final long available;
    private final long requested;

    public InsufficientFundsException(Long accountId, long available, long requested) {
        super("Account " + accountId + " has " + available + " minor units available but " + requested + " were requested");
        this.accountId = accountId;
        this.available = available;
        this.requested = requested;
    }

    public Long getAccountId() { return accountId; }
    public long getAvailable() { return available; }
    public long getRequested() { return requested; }
}
