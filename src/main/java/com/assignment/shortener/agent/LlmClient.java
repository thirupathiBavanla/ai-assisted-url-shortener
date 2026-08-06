package com.assignment.shortener.agent;

public interface LlmClient {
    String generate(String systemPrompt, String userPrompt);

    String provider();
}
