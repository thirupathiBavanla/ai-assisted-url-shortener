# Validation and Acceptance

Automated tests now cover the core link workflow and engineering-run workflow with explicit coverage for:

- link creation and redirect behavior
- idempotency replay for repeated requests
- analytics click counting
- localhost target blocking
- owner-scoped update/delete authorization
- expired-vs-unknown link handling (410 vs 404)
- owner-scoped per-minute create-rate limiting with explicit 429 handling
- persisted engineering runs, run listing, task inspection, and approval gates

## Evidence from the current implementation

- `./mvnw test` completed successfully with 4 tests run, 0 failures, 0 errors, 0 skipped.
- The engineering-run API now exposes run listing and task inspection alongside create/approve/reject/execute endpoints.
- The link API continues to support create, read, update, delete, redirect, analytics and policy enforcement.

```mermaid
flowchart LR
    A["Create link"] --> B["Redirect / analytics"]
    C["Create engineering run"] --> D["Approve or reject tasks"]
    D --> E["Persist audit evidence"]
```

Run `./mvnw verify`. CI repeats verification and builds the container. Manual acceptance: create -> redirect -> analytics count increments; update/disable prevents redirect; owner cannot mutate another owner's link; ambiguous engineering requirement produces assumptions and gated tasks; audit endpoint shows every decision and validation result.
