# Example Scenarios

## Greenfield
Input: Build a scalable URL shortener with APIs, persistence and analytics. Output: assumptions, API/data design, implementation candidate, tests and release evidence. Engineer approves design and code tasks separately.

```mermaid
graph TD
    A["Requirement"] --> B["Design"] --> C["Implementation"] --> D["Tests"] --> E["Release evidence"]
```

## Brownfield
Input: Existing redirect endpoint loses click events during database latency. Tasks identify the reliability defect, propose an outbox migration, create regression tests and require migration approval.

```mermaid
sequenceDiagram
    participant Engineer as Engineer
    participant Service as LinkService
    participant DB as Database

    Engineer->>Service: inspect redirect path
    Service->>DB: read/write link + click event
    DB-->>Service: latency or failure
    Service-->>Engineer: propose mitigation and tests
```

## Ambiguous
Input: Make aliases enterprise ready. Clarification output identifies ownership, character policy, reservation, expiry, case sensitivity and audit requirements before implementation is allowed.

```mermaid
flowchart LR
    A["Ambiguous request"] --> B["Clarification task"] --> C["Decision record"] --> D["Implementation gated"]
```
