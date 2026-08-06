package com.assignment.shortener.repository;

import com.assignment.shortener.domain.ShortLink;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {
    Optional<ShortLink> findByCode(String code);

    boolean existsByCode(String code);

    Page<ShortLink> findByOwnerId(String ownerId, Pageable pageable);
}