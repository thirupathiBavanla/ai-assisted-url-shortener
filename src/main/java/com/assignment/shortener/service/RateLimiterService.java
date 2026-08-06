package com.assignment.shortener.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimiterService {
    private final Cache<String, AtomicInteger> counts;
    private final int maxRequestsPerMinute;

    public RateLimiterService(@Value("${app.rate-limit.max-per-minute:30}") int maxRequestsPerMinute) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
        this.counts = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(1))
                .build();
    }

    public void validate(String key) {
        AtomicInteger counter = counts.get(key, ignored -> new AtomicInteger(0));
        if (counter.incrementAndGet() > maxRequestsPerMinute) {
            throw new RateLimitExceeded("Rate limit exceeded for " + key);
        }
    }

    public static class RateLimitExceeded extends RuntimeException {
        public RateLimitExceeded(String message) {
            super(message);
        }
    }
}
