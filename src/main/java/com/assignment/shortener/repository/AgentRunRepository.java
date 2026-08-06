package com.assignment.shortener.repository;

import com.assignment.shortener.domain.AgentRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AgentRunRepository extends JpaRepository<AgentRun, UUID> {
}