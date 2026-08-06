# Architecture

## System map

```mermaid
flowchart TB
    subgraph Product["Product layer"]
        API["LinkController"] --> Service["LinkService"]
        Service --> Cache["Caffeine cache"]
        Service --> DB[("H2 / PostgreSQL")]
        API --> Policy["UrlPolicy"]
    end

    subgraph Workflow["Engineering workflow layer"]
        AgentAPI["AgentController"] --> AgentService["AgentRunService"]
        AgentService --> Planner["TaskPlanner"]
        AgentService --> Validator["ValidationService"]
        Planner --> Sanitizer["PromptSanitizer"]
        Sanitizer --> LLM["Mock or OpenAI-compatible client"]
        AgentService --> Audit[("Audit events")]
    end

    Product --> Workflow
```

## Runtime path
Client -> load balancer -> stateless Spring Boot instances -> Caffeine/Redis-compatible cache -> PostgreSQL. Redirect reads are cached; canonical ownership and mutation checks remain database-backed. Click events are append-only.

## Scale evolution
For a production scale-out, use Redis for shared link lookup, transactional outbox for click capture, Kafka for ingestion, and ClickHouse/BigQuery for analytical queries. Keep PostgreSQL as the source of truth for links and ownership.

## AI-assisted engineering path

```mermaid
sequenceDiagram
    participant Engineer as Engineer
    participant API as AgentController
    participant Service as AgentRunService
    participant Planner as TaskPlanner
    participant Validator as ValidationService
    participant Audit as Audit store

    Engineer->>API: create engineering run
    API->>Service: create(requirement)
    Service->>Planner: decompose requirement
    Planner-->>Service: risk-classified tasks
    Service->>Validator: validate candidate outputs
    Validator-->>Service: evidence + decision
    Service->>Audit: persist run state
    Service-->>Engineer: WAITING_APPROVAL / completed
```

## Key decisions
- SecureRandom code generation avoids predictable sequential identifiers.
- Database uniqueness is the final collision authority.
- Idempotency is scoped to owner and request key.
- Ownership is intentionally represented by `X-Owner-Id` for assignment simplicity; replace with OAuth2/JWT in production.
- Private/local destinations are rejected to reduce SSRF and abuse risk.
