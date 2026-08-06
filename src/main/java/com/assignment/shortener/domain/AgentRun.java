package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agent_runs")
public class AgentRun {
    public enum Status {
        PLANNED, WAITING_APPROVAL, RUNNING, VALIDATING, COMPLETED, REJECTED, FAILED
    }

    @Id
    private UUID id;
    @Column(nullable = false, columnDefinition = "text")
    private String requirement;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant completedAt;
    @Column(nullable = false, length = 100)
    private String requestedBy;

    protected AgentRun() {
    }

    public AgentRun(UUID id, String requirement, String requestedBy, Instant now) {
        this.id = id;
        this.requirement = requirement;
        this.requestedBy = requestedBy;
        this.createdAt = now;
        this.status = Status.PLANNED;
    }

    public UUID getId() {
        return id;
    }

    public String getRequirement() {
        return requirement;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void status(Status s) {
        status = s;
        if (s == Status.COMPLETED || s == Status.REJECTED || s == Status.FAILED)
            completedAt = Instant.now();
    }
}
