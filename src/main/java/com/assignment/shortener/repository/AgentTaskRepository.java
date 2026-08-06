package com.assignment.shortener.repository;

import com.assignment.shortener.domain.AgentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AgentTaskRepository extends JpaRepository<AgentTask, UUID> {
    List<AgentTask> findByRunIdOrderByTitle(UUID runId);
}