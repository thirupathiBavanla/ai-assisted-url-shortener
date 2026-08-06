package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "idempotency_records", uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_owner_key", columnNames = {
        "owner_id", "request_key" }))
public class IdempotencyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "owner_id", nullable = false, length = 100)
    private String ownerId;
    @Column(name = "request_key", nullable = false, length = 100)
    private String requestKey;
    @Column(nullable = false, length = 64)
    private String shortCode;
    @Column(nullable = false)
    private Instant createdAt;

    protected IdempotencyRecord() {
    }

    public IdempotencyRecord(String ownerId, String requestKey, String shortCode, Instant createdAt) {
        this.ownerId = ownerId;
        this.requestKey = requestKey;
        this.shortCode = shortCode;
        this.createdAt = createdAt;
    }

    public String getShortCode() {
        return shortCode;
    }
}
