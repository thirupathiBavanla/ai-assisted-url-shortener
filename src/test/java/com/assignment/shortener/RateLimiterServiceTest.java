package com.assignment.shortener;

import com.assignment.shortener.service.RateLimiterService;
import com.assignment.shortener.service.RateLimiterService.RateLimitExceeded;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RateLimiterServiceTest {
    private final RateLimiterService service = new RateLimiterService(2);

    @Test
    void allowsRequestsUnderLimit() {
        service.validate("owner-1");
        service.validate("owner-1");
    }

    @Test
    void rejectsRequestsAboveLimit() {
        service.validate("owner-2");
        service.validate("owner-2");
        assertThatThrownBy(() -> service.validate("owner-2")).isInstanceOf(RateLimitExceeded.class);
    }
}
