package com.assignment.shortener.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agent_tasks", indexes = @Index(name = "idx_agent_tasks_run", columnList = "run_id"))
public class AgentTask {
    public enum Risk {
        LOW, MEDIUM, HIGH
    }

    public enum Status {
        PENDING, APPROVAL_REQUIRED, APPROVED, REJECTED, EXECUTED, VALIDATED, FAILED
    }

    @Id
    private UUID id;
    @Column(name = "run_id", nullable = false)
    private UUID runId;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, columnDefinition = "text")
    private String prompt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Risk risk;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    @Column(columnDefinition = "text")
    private String candidateOutput;
    @Column(columnDefinition = "text")
    private String validationEvidence;
    private Instant updatedAt;

    protected AgentTask() {
    }

    public AgentTask(UUID id, UUID runId, String title, String prompt, Risk risk, Status status) {
        this.id = id;
        this.runId = runId;
        this.title = title;
        this.prompt = prompt;
        this.risk = risk;
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getRunId() {
        return runId;
    }

    public String getTitle() {
        return title;
    }

    public String getPrompt() {
        return prompt;
    }

    public Risk getRisk() {
        return risk;
    }

    public Status getStatus() {
        return status;
    }

    public String getCandidateOutput() {
        return candidateOutput;
    }

    public String getValidationEvidence() {
        return validationEvidence;
    }

    public void approve() {
        status = Status.APPROVED;
        updatedAt = Instant.now();
    }

    public void reject() {
        status = Status.REJECTED;
        updatedAt = Instant.now();
    }

    public void executed(String out) {
        candidateOutput = out;
        status = Status.EXECUTED;
        updatedAt = Instant.now();
    }

    public void validated(String evidence) {
        validationEvidence = evidence;
        status = Status.VALIDATED;
        updatedAt = Instant.now();
    }

    public void fail(String evidence) {
        validationEvidence = evidence;
        status = Status.FAILED;
        updatedAt = Instant.now();
    }
}
