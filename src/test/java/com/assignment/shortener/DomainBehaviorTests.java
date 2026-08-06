package com.assignment.shortener;

import com.assignment.shortener.agent.PromptSanitizer;
import com.assignment.shortener.agent.TaskPlanner;
import com.assignment.shortener.agent.ValidationService;
import com.assignment.shortener.domain.AgentTask;
import com.assignment.shortener.service.CodeGenerator;
import com.assignment.shortener.service.RateLimiterService;
import com.assignment.shortener.service.UrlPolicy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainBehaviorTests {
    private final UrlPolicy urlPolicy = new UrlPolicy();
    private final PromptSanitizer sanitizer = new PromptSanitizer();
    private final ValidationService validator = new ValidationService();
    private final CodeGenerator generator = new CodeGenerator();
    private final RateLimiterService rateLimiter = new RateLimiterService(2);
    private final TaskPlanner planner = new TaskPlanner();

    @Test
    void rejectsIpv6LiteralUrls() {
        assertThatThrownBy(() -> urlPolicy.validate("http://[::1]/health"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("local and private destinations");
    }

    @Test
    void rejectsMaskedPrivateIpLiteral() {
        assertThatThrownBy(() -> urlPolicy.validate("https://192.168.1.100/login"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("local and private destinations");
    }

    @Test
    void allowsStandardHttpsUrl() {
        assertThat(urlPolicy.validate("https://example.com").getHost()).isEqualTo("example.com");
    }

    @Test
    void redactsSecretTokenRegardlessOfCase() {
        String sanitized = sanitizer.sanitize("Token=abc123 API_KEY=xyz");

        assertThat(sanitized).contains("Token=[REDACTED]", "API_KEY=[REDACTED]");
    }

    @Test
    void leavesSafePromptContentAlone() {
        String text = "Generate a link service with secure defaults.";

        assertThat(sanitizer.sanitize(text)).isEqualTo(text);
    }

    @Test
    void identifiesEmptyCandidateAsValidationFailure() {
        var result = validator.validate("");

        assertThat(result.passed()).isFalse();
        assertThat(result.evidence()).contains("candidate output is empty");
    }

    @Test
    void generatesUniqueCodesForMultipleCalls() {
        String first = generator.next(8);
        String second = generator.next(8);

        assertThat(first).isNotEqualTo(second);
        assertThat(first).hasSize(8);
        assertThat(second).hasSize(8);
    }

    @Test
    void allowsSeparateOwnerRateLimitsIndependently() {
        rateLimiter.validate("owner-a");
        rateLimiter.validate("owner-b");
        rateLimiter.validate("owner-a");
        rateLimiter.validate("owner-b");
    }

    @Test
    void returnsMultiplePlannerTasksIncludingHighRisk() {
        var specs = planner.plan("Add a publish workflow");

        assertThat(specs).hasSize(5);
        assertThat(specs).extracting(TaskPlanner.Spec::risk).containsExactlyInAnyOrder(AgentTask.Risk.LOW,
                AgentTask.Risk.MEDIUM, AgentTask.Risk.HIGH, AgentTask.Risk.MEDIUM,
                AgentTask.Risk.MEDIUM);
    }
}
