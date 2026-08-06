package com.assignment.shortener.repository;

import com.assignment.shortener.domain.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findByRunIdOrderByOccurredAt(UUID runId);
}