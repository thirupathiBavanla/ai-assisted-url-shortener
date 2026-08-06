package com.assignment.shortener.service;

import com.assignment.shortener.api.Models.*;
import com.assignment.shortener.domain.*;
import com.assignment.shortener.repository.*;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LinkService {
    private final ShortLinkRepository links;
    private final ClickEventRepository clicks;
    private final IdempotencyRepository ids;
    private final CodeGenerator codes;
    private final UrlPolicy policy;
    private final RateLimiterService rateLimiter;
    private final MeterRegistry metrics;
    private final String baseUrl;
    private final Clock clock = Clock.systemUTC();

    public LinkService(
            ShortLinkRepository links,
            ClickEventRepository clicks,
            IdempotencyRepository ids,
            CodeGenerator codes,
            UrlPolicy policy,
            RateLimiterService rateLimiter,
            MeterRegistry metrics,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.links = links;
        this.clicks = clicks;
        this.ids = ids;
        this.codes = codes;
        this.policy = policy;
        this.rateLimiter = rateLimiter;
        this.metrics = metrics;
        this.baseUrl = baseUrl.replaceAll("/$", "");
    }

    @Transactional
    public LinkResponse create(String owner, String idem, CreateLinkRequest r) {
        rateLimiter.validate(owner);
        policy.validate(r.url());

        if (idem != null && !idem.isBlank()) {
            var existing = ids.findByOwnerIdAndRequestKey(owner, idem);
            if (existing.isPresent()) {
                return get(existing.get().getShortCode());
            }
        }

        String code = r.customAlias() == null ? allocate() : r.customAlias();
        if (links.existsByCode(code)) {
            throw new Conflict("short code already exists");
        }

        Instant now = clock.instant();
        Instant expiry = r.ttlSeconds() == null ? null : now.plusSeconds(r.ttlSeconds());

        try {
            ShortLink saved = links.saveAndFlush(new ShortLink(code, r.url(), owner, now, expiry, r.title()));
            if (idem != null && !idem.isBlank()) {
                ids.save(new IdempotencyRecord(owner, idem, code, now));
            }
            metrics.counter("shortener_links_created_total").increment();
            return map(saved);
        } catch (DataIntegrityViolationException e) {
            throw new Conflict("short code or idempotency key already exists");
        }
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "linkByCode", key = "#code")
    public LinkResponse get(String code) {
        return map(find(code));
    }

    @Transactional(readOnly = true)
    public PageResponse<LinkResponse> list(String owner, int page, int size) {
        Page<ShortLink> p = links.findByOwnerId(owner, PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PageResponse<>(p.map(this::map).getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    @Transactional
    @CacheEvict(cacheNames = "linkByCode", key = "#code")
    public LinkResponse update(String owner, String code, UpdateLinkRequest r) {
        policy.validate(r.url());
        ShortLink l = findOwned(owner, code);
        Instant expiry = r.ttlSeconds() == null ? l.getExpiresAt() : clock.instant().plusSeconds(r.ttlSeconds());
        l.update(r.url(), expiry, r.title());

        if (Boolean.TRUE.equals(r.enabled())) {
            l.enable();
        }
        if (Boolean.FALSE.equals(r.enabled())) {
            l.disable();
        }

        return map(l);
    }

    @Transactional
    @CacheEvict(cacheNames = "linkByCode", key = "#code")
    public void delete(String owner, String code) {
        links.delete(findOwned(owner, code));
    }

    @Transactional
    public URI resolveAndRecord(String code, String referrer, String ua, String ip) {
        ShortLink l = find(code);
        if (!l.isEnabled()) {
            throw new Gone("short link is disabled");
        }
        if (l.expired(clock.instant())) {
            throw new Gone("short link has expired");
        }
        clicks.save(new ClickEvent(code, clock.instant(), trim(referrer, 1024), trim(ua, 512), hash(ip)));
        metrics.counter("shortener_redirects_total").increment();
        return URI.create(l.getOriginalUrl());
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse analytics(String owner, String code) {
        findOwned(owner, code);
        var recent = clicks.findByShortCodeOrderByClickedAtDesc(code, PageRequest.of(0, 20)).stream()
                .map(e -> new ClickView(e.getClickedAt(), e.getReferrer(), e.getUserAgent()))
                .toList();

        Map<String, Long> refs = clicks.topReferrers(code, PageRequest.of(0, 10)).stream()
                .collect(Collectors.toMap(x -> String.valueOf(x[0]), x -> (Long) x[1], (a, b) -> a, LinkedHashMap::new));

        return new AnalyticsResponse(
                code,
                clicks.countByShortCode(code),
                clicks.countByShortCodeAndClickedAtAfter(code, clock.instant().minus(Duration.ofHours(24))),
                recent,
                refs
        );
    }

    private ShortLink find(String code) {
        return links.findByCode(code).orElseThrow(() -> new Missing("short code not found"));
    }

    private ShortLink findOwned(String owner, String code) {
        ShortLink l = find(code);
        if (!l.getOwnerId().equals(owner)) {
            throw new Missing("short code not found");
        }
        return l;
    }

    private String allocate() {
        for (int i = 0; i < 12; i++) {
            String c = codes.next(8);
            if (!links.existsByCode(c)) {
                return c;
            }
        }
        throw new IllegalStateException("could not allocate short code");
    }

    private LinkResponse map(ShortLink l) {
        return new LinkResponse(
                l.getCode(),
                baseUrl + "/" + l.getCode(),
                l.getOriginalUrl(),
                l.getOwnerId(),
                l.getCreatedAt(),
                l.getExpiresAt(),
                l.isEnabled(),
                l.getTitle()
        );
    }

    private static String trim(String s, int m) {
        return s == null ? null : s.substring(0, Math.min(m, s.length()));
    }

    private static String hash(String s) {
        if (s == null) {
            return null;
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))).substring(0, 32);
        } catch (Exception e) {
            return null;
        }
    }

    public static class Missing extends RuntimeException {
        public Missing(String m) {
            super(m);
        }
    }

    public static class Conflict extends RuntimeException {
        public Conflict(String m) {
            super(m);
        }
    }

    public static class Gone extends RuntimeException {
        public Gone(String m) {
            super(m);
        }
    }
}
