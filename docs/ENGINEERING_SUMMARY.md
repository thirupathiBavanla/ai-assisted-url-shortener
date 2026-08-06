# Engineering Summary

## What changed

- Added SSRF and private-IP URL hardening in `UrlPolicy`.
- Added per-owner creation rate limiting through `RateLimiterService`.
- Added unit tests across policy, validation, sanitization, and domain behavior.
- Added Maven enforcer rules to require Java 21.
- Added a JaCoCo coverage gate to improve CI validation.

## Risk and assumptions

- Assumes owner identity is carried in `X-Owner-Id` and is a simple string.
- Assumes link code collisions are rare and resolved by retrying code generation.
- Assumes external dependency resolution is available in CI and local Maven.

## Remaining blocker

- Local build failure was caused by invalid plugin versions in `pom.xml`.
  This has been corrected by pinning known-release versions.
  CI should now resolve plugins and perform a full `./mvnw verify`.

## Next validation steps

1. Run `./mvnw -B -ntp clean verify` with Java 21 available.
2. Confirm the GitHub Actions pipeline passes on `main`.
3. Review coverage output from `target/site/jacoco/index.html` and publish the actual line coverage number in `docs/VALIDATION.md`.
