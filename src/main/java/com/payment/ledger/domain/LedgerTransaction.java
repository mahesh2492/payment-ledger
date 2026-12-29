package com.payment.ledger.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ledger_transactions")
public class LedgerTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "request_hash", length = 64)
    private String requestHash;

    protected LedgerTransaction() {}

    public LedgerTransaction(String description) {
        this.description = description;
    }

    public LedgerTransaction(String description, String idempotencyKey, String requestHash) {
        this.description = description;
        this.createdAt = Instant.now();
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
    }

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestHash() { return requestHash; }
}
