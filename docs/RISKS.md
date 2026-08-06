# Risks and Mitigations

```mermaid
flowchart TD
    A["Operational risk"] --> B["Alias race"]
    A --> C["Duplicate create"]
    A --> D["SSRF / open redirect"]
    A --> E["Analytics latency"]
    A --> F["AI hallucination"]
    B --> G["Unique DB constraint"]
    C --> H["Owner-scoped idempotency"]
    D --> I["Policy block + allowlist"]
    E --> J["Outbox / queue"]
    F --> K["Approval gates + validation"]
```

- Alias race: database unique constraint and conflict translation.
- Duplicate creates: owner-scoped idempotency records.
- SSRF/open redirect abuse: only absolute HTTP(S), block localhost/local names, add reputation scanning in production.
- Analytics latency: move click capture to outbox/queue.
- Hot keys: distributed cache and request coalescing.
- AI hallucination: compile/tests/scans plus human approval.
- Prompt leakage: sanitizer, no secrets in prompts, restricted provider logging.
- Unsafe migration: high-risk classification, staging rehearsal and manual approval.
- Audit tampering: move audit events to append-only signed storage in production.
