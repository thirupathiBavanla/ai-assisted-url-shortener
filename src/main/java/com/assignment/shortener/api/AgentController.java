package com.assignment.shortener.api;

import com.assignment.shortener.api.Models.*;
import com.assignment.shortener.service.AgentRunService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/engineering-runs")
public class AgentController {
    private final AgentRunService service;

    public AgentController(AgentRunService service) {
        this.service = service;
    }

    @GetMapping
    public List<RunResponse> list() {
        return service.list();
    }

    @PostMapping
    public RunResponse create(@Valid @RequestBody CreateRunRequest r) {
        return service.create(r);
    }

    @GetMapping("/{runId}")
    public RunResponse get(@PathVariable UUID runId) {
        return service.get(runId);
    }

    @GetMapping("/{runId}/tasks")
    public List<TaskResponse> tasks(@PathVariable UUID runId) {
        return service.tasks(runId);
    }

    @PostMapping("/{runId}/tasks/{taskId}/approve")
    public RunResponse approve(@PathVariable UUID runId, @PathVariable UUID taskId,
            @Valid @RequestBody DecisionRequest d) {
        return service.approve(runId, taskId, d);
    }

    @PostMapping("/{runId}/tasks/{taskId}/reject")
    public RunResponse reject(@PathVariable UUID runId, @PathVariable UUID taskId,
            @Valid @RequestBody DecisionRequest d) {
        return service.reject(runId, taskId, d);
    }

    @PostMapping("/{runId}/execute")
    public RunResponse execute(@PathVariable UUID runId, @RequestParam(defaultValue = "engineer") String actor) {
        return service.executeReady(runId, actor);
    }

    @GetMapping("/{runId}/audit")
    public List<AuditResponse> audit(@PathVariable UUID runId) {
        return service.audit(runId);
    }
}
