package com.assignment.shortener.service;

import com.assignment.shortener.agent.*;
import com.assignment.shortener.api.Models.*;
import com.assignment.shortener.domain.*;
import com.assignment.shortener.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class AgentRunService {
    private final AgentRunRepository runs;
    private final AgentTaskRepository tasks;
    private final AuditEventRepository audit;
    private final TaskPlanner planner;
    private final LlmClient llm;
    private final PromptSanitizer sanitizer;
    private final ValidationService validator;

    public AgentRunService(AgentRunRepository runs, AgentTaskRepository tasks, AuditEventRepository audit,
            TaskPlanner planner, LlmClient llm, PromptSanitizer sanitizer, ValidationService validator) {
        this.runs = runs;
        this.tasks = tasks;
        this.audit = audit;
        this.planner = planner;
        this.llm = llm;
        this.sanitizer = sanitizer;
        this.validator = validator;
    }

    @Transactional
    public RunResponse create(CreateRunRequest r) {
        UUID id = UUID.randomUUID();
        AgentRun run = runs.save(new AgentRun(id, sanitizer.sanitize(r.requirement()), r.requestedBy(), Instant.now()));
        for (var s : planner.plan(run.getRequirement())) {
            var status = s.risk() == AgentTask.Risk.LOW ? AgentTask.Status.APPROVED
                    : AgentTask.Status.APPROVAL_REQUIRED;
            tasks.save(
                    new AgentTask(UUID.randomUUID(), id, s.title(), sanitizer.sanitize(s.prompt()), s.risk(), status));
        }
        run.status(AgentRun.Status.WAITING_APPROVAL);
        audit.save(new AuditEvent(id, null, "RUN_CREATED", r.requestedBy(), "Provider=" + llm.provider()));
        return response(run);
    }

    @Transactional(readOnly = true)
    public List<RunResponse> list() {
        return runs.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> tasks(UUID runId) {
        run(runId);
        return tasks
                .findByRunIdOrderByTitle(runId).stream().map(t -> new TaskResponse(t.getId(), t.getTitle(),
                        t.getRisk().name(), t.getStatus().name(), t.getCandidateOutput(), t.getValidationEvidence()))
                .toList();
    }

    @Transactional
    public RunResponse approve(UUID runId, UUID taskId, DecisionRequest d) {
        AgentTask t = task(taskId, runId);
        t.approve();
        audit.save(new AuditEvent(runId, taskId, "TASK_APPROVED", d.actor(), d.reason()));
        return executeReady(runId, d.actor());
    }

    @Transactional
    public RunResponse reject(UUID runId, UUID taskId, DecisionRequest d) {
        AgentTask t = task(taskId, runId);
        t.reject();
        AgentRun run = run(runId);
        run.status(AgentRun.Status.REJECTED);
        audit.save(new AuditEvent(runId, taskId, "TASK_REJECTED", d.actor(), d.reason()));
        return response(run);
    }

    @Transactional
    public RunResponse executeReady(UUID runId, String actor) {
        AgentRun run = run(runId);
        run.status(AgentRun.Status.RUNNING);
        for (AgentTask t : tasks.findByRunIdOrderByTitle(runId)) {
            if (t.getStatus() == AgentTask.Status.APPROVED) {
                String out = llm.generate(
                        "You are an AI coding assistant. The engineer owns all decisions. Return structured, reviewable output and never include secrets.",
                        t.getPrompt());
                t.executed(out);
                audit.save(
                        new AuditEvent(runId, t.getId(), "CANDIDATE_GENERATED", actor, "Provider=" + llm.provider()));
                var v = validator.validate(out);
                if (v.passed())
                    t.validated(v.evidence());
                else
                    t.fail(v.evidence());
                audit.save(new AuditEvent(runId, t.getId(), "VALIDATION_COMPLETED", "system", v.evidence()));
            }
        }
        boolean waiting = tasks.findByRunIdOrderByTitle(runId).stream()
                .anyMatch(t -> t.getStatus() == AgentTask.Status.APPROVAL_REQUIRED);
        boolean failed = tasks.findByRunIdOrderByTitle(runId).stream()
                .anyMatch(t -> t.getStatus() == AgentTask.Status.FAILED);
        run.status(failed ? AgentRun.Status.FAILED
                : waiting ? AgentRun.Status.WAITING_APPROVAL : AgentRun.Status.COMPLETED);
        return response(run);
    }

    @Transactional(readOnly = true)
    public RunResponse get(UUID id) {
        return response(run(id));
    }

    @Transactional(readOnly = true)
    public List<AuditResponse> audit(UUID id) {
        run(id);
        return audit.findByRunIdOrderByOccurredAt(id).stream()
                .map(a -> new AuditResponse(a.getAction(), a.getActor(), a.getOccurredAt(), a.getDetails())).toList();
    }

    private AgentRun run(UUID id) {
        return runs.findById(id).orElseThrow(() -> new LinkService.Missing("agent run not found"));
    }

    private AgentTask task(UUID tid, UUID rid) {
        AgentTask t = tasks.findById(tid).orElseThrow(() -> new LinkService.Missing("agent task not found"));
        if (!t.getRunId().equals(rid))
            throw new LinkService.Missing("agent task not found");
        return t;
    }

    private RunResponse response(AgentRun r) {
        return new RunResponse(r.getId(), r.getStatus().name(),
                tasks.findByRunIdOrderByTitle(r.getId()).stream().map(t -> new TaskResponse(t.getId(), t.getTitle(),
                        t.getRisk().name(), t.getStatus().name(), t.getCandidateOutput(), t.getValidationEvidence()))
                        .toList());
    }
}
