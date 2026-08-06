package com.assignment.shortener;

import com.assignment.shortener.agent.ValidationService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationServiceTest {
    private final ValidationService validator = new ValidationService();

    @Test
    void rejectsCandidateContainingSecretPattern() {
        var result = validator.validate("export API_KEY=abc123");

        assertThat(result.passed()).isFalse();
        assertThat(result.evidence()).contains("possible secret detected");
    }

    @Test
    void acceptsSafeCandidateOutput() {
        var result = validator.validate("Generated link service implementation");

        assertThat(result.passed()).isTrue();
        assertThat(result.evidence()).contains("human code review still required");
    }
}
