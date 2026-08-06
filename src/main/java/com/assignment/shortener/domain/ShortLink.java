package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "short_links", indexes = { @Index(name = "idx_short_links_code", columnList = "code", unique = true),
        @Index(name = "idx_short_links_owner", columnList = "owner_id") })
public class ShortLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String code;
    @Column(nullable = false, columnDefinition = "text")
    private String originalUrl;
    @Column(name = "owner_id", nullable = false, length = 100)
    private String ownerId;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant expiresAt;
    @Column(nullable = false)
    private boolean enabled = true;
    @Column(length = 120)
    private String title;

    protected ShortLink() {
    }

    public ShortLink(String code, String originalUrl, String ownerId, Instant createdAt, Instant expiresAt,
            String title) {
        this.code = code;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getTitle() {
        return title;
    }

    public boolean expired(Instant now) {
        return expiresAt != null && !expiresAt.isAfter(now);
    }

    public void disable() {
        enabled = false;
    }

    public void enable() {
        enabled = true;
    }

    public void update(String url, Instant expiry, String title) {
        this.originalUrl = url;
        this.expiresAt = expiry;
        this.title = title;
    }
}
