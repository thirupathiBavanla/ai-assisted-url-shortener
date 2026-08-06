package com.assignment.shortener.service;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class UrlPolicy {
    private static final Set<String> BLOCKED = Set.of("localhost", "127.0.0.1", "0.0.0.0", "::1");
    private static final Pattern IPV4_LITERAL = Pattern.compile("^(?:\\d{1,3}\\.){3}\\d{1,3}$");
    private static final Pattern IPV6_LITERAL = Pattern.compile("^\\[?[0-9a-fA-F:]+\\]?$");

    public URI validate(String raw) {
        try {
            URI u = URI.create(raw);
            String scheme = u.getScheme();
            String host = u.getHost();
            if (host == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                throw new IllegalArgumentException();
            }
            String normalizedHost = host.toLowerCase(Locale.ROOT);
            if (BLOCKED.contains(normalizedHost) || normalizedHost.endsWith(".local") || isPrivateIpLiteral(normalizedHost)) {
                throw new IllegalArgumentException("local and private destinations are not allowed");
            }
            return u;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    e.getMessage() == null ? "url must be an absolute HTTP(S) URL" : e.getMessage());
        }
    }

    private boolean isPrivateIpLiteral(String host) {
        if (!looksLikeIpLiteral(host)) {
            return false;
        }
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private boolean looksLikeIpLiteral(String host) {
        return IPV4_LITERAL.matcher(host).matches() || IPV6_LITERAL.matcher(host).matches();
    }
}
