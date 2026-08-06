# Validation and Acceptance

Automated tests cover link creation, custom alias, idempotency replay, redirect, click analytics, blocked localhost targets, persisted engineering runs, task count and approval gates.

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
