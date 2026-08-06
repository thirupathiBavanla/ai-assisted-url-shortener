package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_events", indexes = @Index(name = "idx_audit_run_time", columnList = "run_id,occurred_at"))
public class AuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "run_id")
    private UUID runId;
    private UUID taskId;
    @Column(nullable = false, length = 80)
    private String action;
    @Column(nullable = false, length = 100)
    private String actor;
    @Column(nullable = false)
    private Instant occurredAt;
    @Column(columnDefinition = "text")
    private String details;

    protected AuditEvent() {
    }

    public AuditEvent(UUID runId, UUID taskId, String action, String actor, String details) {
        this.runId = runId;
        this.taskId = taskId;
        this.action = action;
        this.actor = actor;
        this.details = details;
        this.occurredAt = Instant.now();
    }

    public String getAction() {
        return action;
    }

    public String getActor() {
        return actor;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getDetails() {
        return details;
    }
}
