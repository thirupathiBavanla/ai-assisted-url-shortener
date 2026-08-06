package com.assignment.shortener;

import com.assignment.shortener.agent.TaskPlanner;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaskPlannerTest {
    private final TaskPlanner planner = new TaskPlanner();

    @Test
    void producesFiveSpecTasks() {
        var specs = planner.plan("Build a secure API");

        assertThat(specs).hasSize(5);
        assertThat(specs).allMatch(spec -> spec.title() != null && !spec.title().isBlank());
        assertThat(specs).anyMatch(spec -> spec.risk().name().equals("HIGH"));
    }

    @Test
    void includesReviewTaskForRiskAndReleaseEvidence() {
        var specs = planner.plan("Build a secure API");

        assertThat(specs.stream().map(TaskPlanner.Spec::title)).anyMatch(t -> t.contains("release evidence"));
    }
}
