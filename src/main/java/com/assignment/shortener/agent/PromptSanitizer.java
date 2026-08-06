package com.assignment.shortener.agent;

import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

@Component
public class PromptSanitizer {
        private static final Pattern SECRET = Pattern.compile("(?i)(api[_-]?key|password|secret|token)\\s*[:=]\\s*[^\\s,;]+",
            Pattern.MULTILINE);

    public String sanitize(String value) {
        return SECRET.matcher(value).replaceAll("$1=[REDACTED]");
    }
}
