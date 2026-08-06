package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "click_events", indexes = { @Index(name = "idx_click_code_time", columnList = "short_code,clicked_at") })
public class ClickEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "short_code", nullable = false, length = 64)
    private String shortCode;
    @Column(name = "clicked_at", nullable = false)
    private Instant clickedAt;
    @Column(length = 1024)
    private String referrer;
    @Column(length = 512)
    private String userAgent;
    @Column(length = 64)
    private String clientIpHash;

    protected ClickEvent() {
    }

    public ClickEvent(String shortCode, Instant clickedAt, String referrer, String userAgent, String clientIpHash) {
        this.shortCode = shortCode;
        this.clickedAt = clickedAt;
        this.referrer = referrer;
        this.userAgent = userAgent;
        this.clientIpHash = clientIpHash;
    }

    public String getShortCode() {
        return shortCode;
    }

    public Instant getClickedAt() {
        return clickedAt;
    }

    public String getReferrer() {
        return referrer;
    }

    public String getUserAgent() {
        return userAgent;
    }
}
