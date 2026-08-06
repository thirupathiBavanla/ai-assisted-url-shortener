package com.assignment.shortener;

import com.assignment.shortener.api.ApiExceptionHandler;
import com.assignment.shortener.api.Models.ErrorResponse;
import com.assignment.shortener.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void mapsRateLimitExceptionToHttp429() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/links");
        request.addHeader("X-Correlation-Id", "correlation-123");

        ErrorResponse response = handler.rateLimit(new RateLimiterService.RateLimitExceeded("limit exceeded"), request)
                .getBody();

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
        assertThat(response.code()).isEqualTo("RATE_LIMIT_EXCEEDED");
        assertThat(response.correlationId()).isEqualTo("correlation-123");
    }
}
