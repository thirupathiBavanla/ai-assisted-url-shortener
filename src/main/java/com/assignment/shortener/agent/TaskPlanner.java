package com.assignment.shortener.agent;

import com.assignment.shortener.domain.AgentTask;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class TaskPlanner {
    public List<Spec> plan(String requirement) {
        return List.of(
                new Spec("Clarify requirement and assumptions", AgentTask.Risk.LOW,
                        "Extract intent, ambiguities, assumptions and measurable acceptance criteria for: "
                                + requirement),
                new Spec("Design API and persistence", AgentTask.Risk.MEDIUM,
                        "Produce API contract, data model, architecture decisions and trade-offs for: " + requirement),
                new Spec("Implement production code", AgentTask.Risk.HIGH,
                        "Generate cohesive implementation changes with secure defaults for: " + requirement),
                new Spec("Create tests and validation", AgentTask.Risk.MEDIUM,
                        "Create unit, integration, security and performance validation for: " + requirement),
                new Spec("Review risks and release evidence", AgentTask.Risk.MEDIUM,
                        "Review code quality, AI risks, operations, rollback and release evidence for: "
                                + requirement));
    }

    public record Spec(String title, AgentTask.Risk risk, String prompt) {
    }
}
