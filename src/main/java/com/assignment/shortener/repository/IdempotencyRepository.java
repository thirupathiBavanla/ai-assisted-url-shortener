package com.assignment.shortener.repository;

import com.assignment.shortener.domain.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, Long> {
    Optional<IdempotencyRecord> findByOwnerIdAndRequestKey(String ownerId, String requestKey);
}