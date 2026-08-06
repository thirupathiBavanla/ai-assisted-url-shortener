# Validation and Acceptance

Automated tests now cover the core link workflow and engineering-run workflow with explicit coverage for:

- link creation and redirect behavior
- idempotency replay for repeated requests
- analytics click counting
- localhost target blocking
- owner-scoped update/delete authorization
- expired-vs-unknown link handling (410 vs 404)
- owner-scoped per-minute create-rate limiting with explicit 429 handling
- persisted engineering runs, run listing, task inspection, approval gates, and audit trails
- isolated component tests for URL policy, rate limiting, prompt sanitization, validation rules, and error mapping

## Evidence from the current implementation

- Added integration tests for owner rate limiting, engineering run approval, rejection, and audit event retrieval.
- The engineering-run API now exposes run listing and task inspection alongside create/approve/reject/execute endpoints.
- The link API continues to support create, read, update, delete, redirect, analytics and policy enforcement.
- Local verification is blocked in this environment because the runtime lacks a JDK compiler (`javac`) required by Maven.

```mermaid
flowchart LR
    A["Create link"] --> B["Redirect / analytics"]
    C["Create engineering run"] --> D["Approve or reject tasks"]
    D --> E["Persist audit evidence"]
```

Run `./mvnw verify`. CI repeats verification and builds the container. Manual acceptance: create -> redirect -> analytics count increments; update/disable prevents redirect; owner cannot mutate another owner's link; ambiguous engineering requirement produces assumptions and gated tasks; audit endpoint shows every decision and validation result.
