package com.assignment.shortener.agent;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.*;

@Component
@ConditionalOnProperty(name = "app.llm.provider", havingValue = "openai")
public class OpenAiCompatibleClient implements LlmClient {
    private final RestClient client;
    private final String model;

    public OpenAiCompatibleClient(RestClient.Builder b, @Value("${OPENAI_API_KEY:}") String key,
            @Value("${app.llm.base-url:https://api.openai.com/v1}") String base,
            @Value("${app.llm.model:gpt-4.1-mini}") String model) {
        if (key.isBlank())
            throw new IllegalStateException("OPENAI_API_KEY is required");
        this.client = b.baseUrl(base).defaultHeader("Authorization", "Bearer " + key).build();
        this.model = model;
    }

    @SuppressWarnings("unchecked")
    public String generate(String s, String u) {
        Map<String, Object> body = Map.of("model", model, "messages",
                List.of(Map.of("role", "system", "content", s), Map.of("role", "user", "content", u)), "temperature",
                0.1);
        Map<?, ?> res = client.post().uri("/chat/completions").contentType(MediaType.APPLICATION_JSON).body(body)
                .retrieve().body(Map.class);
        List<?> choices = (List<?>) res.get("choices");
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Map<?, ?> msg = (Map<?, ?>) first.get("message");
        return String.valueOf(msg.get("content"));
    }

    public String provider() {
        return "openai-compatible";
    }
}
