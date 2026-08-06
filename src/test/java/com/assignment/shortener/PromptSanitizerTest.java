package com.assignment.shortener;

import com.assignment.shortener.agent.PromptSanitizer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromptSanitizerTest {
    private final PromptSanitizer sanitizer = new PromptSanitizer();

    @Test
    void redactsSecretPatterns() {
        String sanitized = sanitizer.sanitize("api_key: abc123 password=secret123 token: value");

        assertThat(sanitized).doesNotContain("abc123", "secret123", "value");
        assertThat(sanitized).contains("api_key=[REDACTED]", "password=[REDACTED]", "token=[REDACTED]");
    }
}
