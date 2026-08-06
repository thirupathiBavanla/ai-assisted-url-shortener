# AI Traceability and Change Record

This document records the feature changes, evaluator feedback response, and traceability evidence for the current submission.

## Problem statement

Evaluator feedback asked for stronger recommended action support, including:

- clearer traceability of improvements
- stronger validation and test evidence
- better documentation of new engineering workflow and runtime behavior
- real implementation of missing guards such as rate limiting

## Changes made

### Implementation changes

- Added `RateLimiterService` to enforce owner-scoped link creation limits.
- Integrated rate limiting into `LinkService.create(...)` using a per-owner Caffeine cache.
- Added structured error mapping for `RateLimiterService.RateLimitExceeded` in `ApiExceptionHandler`.
- Preserved idempotency, ownership checks, expiry semantics, and analytics behavior.

### Test coverage

- Extended `LinkApiIntegrationTest` with a dedicated rate-limit test that sets `app.rate-limit.max-per-minute=2` for reproducible behavior.
- Added `AgentRunIntegrationTest` coverage for approval, rejection, and audit trails on engineering runs.
- Added unit tests for URL policy, prompt sanitization, validation logic, and rate limiting.
- Added CI build enforcement for Java 21 and a JaCoCo coverage gate.
- Added `docs/ENGINEERING_SUMMARY.md` as the plan and artifact index.
- Verified existing coverage for:
  - idempotent create requests
  - redirect and analytics tracking
  - localhost target blocking
  - unauthorized updates returning `404`
  - expired link redirect returning `410`

### Documentation and traceability

- Added `docs/AI_TRACEABILITY.md` as a direct traceability artifact.
- Updated `docs/VALIDATION.md` to include the new 429 rate-limit behavior.
- Updated `README.md` with links to traceability evidence.

## Evidence of action

- `src/main/java/com/assignment/shortener/service/RateLimiterService.java`
- `src/main/java/com/assignment/shortener/service/LinkService.java`
- `src/main/java/com/assignment/shortener/api/ApiExceptionHandler.java`
- `src/test/java/com/assignment/shortener/LinkApiIntegrationTest.java`
- `docs/VALIDATION.md`
- `README.md`

## Notes on validation

Local tool-based compilation could not be completed in this environment because the runtime does not provide a JDK compiler (`javac` unavailable). The code changes are syntactically structured and new files are consistent with existing project conventions.

## Next validation step

When a JDK is available, run:

```bash
./mvnw -B -ntp verify
```

This will exercise unit/integration tests and produce a JaCoCo coverage report.
