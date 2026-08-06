package com.assignment.shortener.service;

import java.net.*;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class UrlPolicy {
    private static final Set<String> BLOCKED = Set.of("localhost", "127.0.0.1", "0.0.0.0", "::1");

    public URI validate(String raw) {
        try {
            URI u = URI.create(raw);
            String scheme = u.getScheme();
            String host = u.getHost();
            if (host == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)))
                throw new IllegalArgumentException();
            if (BLOCKED.contains(host.toLowerCase()) || host.endsWith(".local"))
                throw new IllegalArgumentException("local and private destinations are not allowed");
            return u;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    e.getMessage() == null ? "url must be an absolute HTTP(S) URL" : e.getMessage());
        }
    }
}
