package com.assignment.shortener.api;

import com.assignment.shortener.api.Models.*;
import com.assignment.shortener.service.LinkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
public class LinkController {
    private final LinkService service;

    public LinkController(LinkService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/links")
    public ResponseEntity<LinkResponse> create(
            @RequestHeader(value = "X-Owner-Id", defaultValue = "anonymous") String owner,
            @RequestHeader(value = "Idempotency-Key", required = false) String idem,
            @Valid @RequestBody CreateLinkRequest r) {
        LinkResponse out = service.create(owner, idem, r);
        return ResponseEntity.created(URI.create(out.shortUrl())).body(out);
    }

    @GetMapping("/api/v1/links/{code}")
    public LinkResponse get(@PathVariable String code) {
        return service.get(code);
    }

    @GetMapping("/api/v1/links")
    public PageResponse<LinkResponse> list(
            @RequestHeader(value = "X-Owner-Id", defaultValue = "anonymous") String owner,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.list(owner, page, size);
    }

    @PutMapping("/api/v1/links/{code}")
    public LinkResponse update(@RequestHeader(value = "X-Owner-Id", defaultValue = "anonymous") String owner,
            @PathVariable String code, @Valid @RequestBody UpdateLinkRequest r) {
        return service.update(owner, code, r);
    }

    @DeleteMapping("/api/v1/links/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "X-Owner-Id", defaultValue = "anonymous") String owner,
            @PathVariable String code) {
        service.delete(owner, code);
    }

    @GetMapping("/api/v1/links/{code}/analytics")
    public AnalyticsResponse analytics(@RequestHeader(value = "X-Owner-Id", defaultValue = "anonymous") String owner,
            @PathVariable String code) {
        return service.analytics(owner, code);
    }

    @GetMapping("/{code:[A-Za-z0-9_-]{4,64}}")
    public ResponseEntity<Void> redirect(@PathVariable String code,
            @RequestHeader(value = "Referer", required = false) String ref,
            @RequestHeader(value = "User-Agent", required = false) String ua, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(service.resolveAndRecord(code, ref, ua, req.getRemoteAddr())).build();
    }
}
