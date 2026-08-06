package com.assignment.shortener.agent;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.llm.provider", havingValue = "mock", matchIfMissing = true)
public class MockLlmClient implements LlmClient {
    public String generate(String s, String u) {
        return "MOCK CANDIDATE\nEngineer review required.\nPrompt: " + u;
    }

    public String provider() {
        return "mock";
    }
}
