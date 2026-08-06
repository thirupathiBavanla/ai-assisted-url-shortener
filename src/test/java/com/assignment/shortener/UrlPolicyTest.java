package com.assignment.shortener;

import com.assignment.shortener.service.UrlPolicy;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UrlPolicyTest {
    private final UrlPolicy policy = new UrlPolicy();

    @Test
    void allowsSecureUrl() {
        URI result = policy.validate("https://example.com/path?query=1");
        assertThat(result).isEqualTo(URI.create("https://example.com/path?query=1"));
    }

    @Test
    void rejectsLocalhostTargets() {
        assertThatThrownBy(() -> policy.validate("http://localhost/admin"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("local and private destinations");
    }

    @Test
    void rejectsPrivateIpTargets() {
        assertThatThrownBy(() -> policy.validate("http://192.168.0.1/setup"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("local and private destinations");
    }

    @Test
    void rejectsLocalDomainSuffix() {
        assertThatThrownBy(() -> policy.validate("https://service.local/health"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("local and private destinations");
    }

    @Test
    void rejectsNonHttpScheme() {
        assertThatThrownBy(() -> policy.validate("ftp://example.com"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("url must be an absolute HTTP(S) URL");
    }
}
