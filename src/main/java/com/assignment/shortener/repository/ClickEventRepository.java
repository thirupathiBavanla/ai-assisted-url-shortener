package com.assignment.shortener.repository;

import com.assignment.shortener.domain.ClickEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.*;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    long countByShortCode(String code);

    long countByShortCodeAndClickedAtAfter(String code, Instant after);

    List<ClickEvent> findByShortCodeOrderByClickedAtDesc(String code, Pageable pageable);

    @Query("select e.referrer,count(e) from ClickEvent e where e.shortCode=:code group by e.referrer order by count(e) desc")
    List<Object[]> topReferrers(@Param("code") String code, Pageable pageable);
}