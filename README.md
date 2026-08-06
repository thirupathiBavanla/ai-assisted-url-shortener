# AI-Assisted URL Shortener Enhanced

This repository contains two cohesive, runnable capabilities:

1. **Production-oriented URL shortener** with create/read/list/update/delete, custom aliases, TTL, enable/disable, idempotency, ownership checks, redirect tracking, analytics, secure URL policy, caching, metrics, PostgreSQL/H2, Flyway and structured errors.
2. **Engineer-led AI-assisted SDLC workflow** that accepts a requirement, persists an engineering run, decomposes it into risk-classified tasks, sanitizes prompts, requires human approval for medium/high-risk work, generates candidate outputs through a mock or OpenAI-compatible client, validates outputs, and stores audit evidence.

The AI is deliberately an assistant inside engineering tasks. It cannot merge, deploy, alter production data or bypass approval gates.

## System shape

```mermaid
flowchart TB
    Client["Client / curl / UI"] --> API["Link API"]
    Client --> Agent["Engineering-run API"]
    API --> Cache["Caffeine cache"]
    API --> DB[("PostgreSQL / H2")]
    Agent --> Planner["Task planner"]
    Planner --> Sanitizer["Prompt sanitizer"]
    Sanitizer --> LLM["LLM client"]
    LLM --> Validator["Validation service"]
    Validator --> Audit["Audit evidence"]
```

## Quick start

```bash
./mvnw verify
./mvnw spring-boot:run
```

Create a link:

```bash
curl -i -X POST http://localhost:8080/api/v1/links   -H 'Content-Type: application/json'   -H 'X-Owner-Id: candidate'   -H 'Idempotency-Key: demo-001'   -d '{"url":"https://example.com/docs","customAlias":"docs2026","ttlSeconds":3600,"title":"Docs"}'
```

Exercise redirect and analytics:

```bash
curl -i http://localhost:8080/docs2026
curl -H 'X-Owner-Id: candidate' http://localhost:8080/api/v1/links/docs2026/analytics
```

Create an AI-assisted engineering run:

```bash
curl -X POST http://localhost:8080/api/v1/engineering-runs   -H 'Content-Type: application/json'   -d '{"requirement":"Add per-tenant rate limiting and tests","requestedBy":"candidate"}'
```

The response includes task IDs. Approve a task explicitly:

```bash
curl -X POST http://localhost:8080/api/v1/engineering-runs/RUN_ID/tasks/TASK_ID/approve   -H 'Content-Type: application/json'   -d '{"actor":"candidate","reason":"Reviewed design and validation plan"}'
```

## Real LLM integration

Mock mode is the default. To use an OpenAI-compatible endpoint, set environment variables at runtime only:

```bash
export LLM_PROVIDER=openai
export OPENAI_API_KEY=...
export LLM_MODEL=gpt-4.1-mini
./mvnw spring-boot:run
```

No key is stored or written to audit output. Prompt sanitization redacts common secret patterns before provider calls.

## Requirements

- Java 21 is required to build and run this project.
- The local runtime must provide `javac` for Maven compile and test execution.

## Docker

```bash
./mvnw clean package
docker compose up --build
```

## Assignment evidence

- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — component design and scale path
- [docs/AI_ASSISTED_WORKFLOW.md](docs/AI_ASSISTED_WORKFLOW.md) — prompts, approval gates, ownership and traceability
- [docs/VALIDATION.md](docs/VALIDATION.md) — test matrix and acceptance evidence
- [docs/AI_TRACEABILITY.md](docs/AI_TRACEABILITY.md) — change traceability, feature outcomes, and evaluator feedback mapping
- [docs/SCENARIOS.md](docs/SCENARIOS.md) — greenfield, brownfield and ambiguous examples
- [docs/RISKS.md](docs/RISKS.md) — functional, AI, security, scalability and operational risks
- [openapi.yaml](openapi.yaml) — API contract
- [.github/workflows/ci.yml](.github/workflows/ci.yml) — repeatable verification

## Known prototype boundaries

The project records click events synchronously and uses a local Caffeine cache. At high scale, replace click writes with an outbox plus Kafka, use Redis for distributed caching/rate limiting, and aggregate analytics into an OLAP store. The included LLM validation is intentionally deterministic and lightweight; production adoption should add compilation/test execution in an isolated sandbox, SAST/SCA, policy-as-code and signed review evidence.
