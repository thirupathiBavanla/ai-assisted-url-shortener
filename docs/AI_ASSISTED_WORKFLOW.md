# AI-Assisted Engineering Workflow

The engineer provides the requirement and owns every acceptance decision. The planner creates standard work products for clarification, design, implementation, tests, and release/risk evidence. Low-risk clarification can run automatically; design, code, migration and release tasks require approval.

Each task stores: original requirement, sanitized prompt, risk, approval decision, provider, generated candidate, validation evidence, actor and timestamps. Rejection terminates the run. Completion means all tasks have passed the local validation policy; it does not mean the code is merged or deployed.

```mermaid
sequenceDiagram
    participant Engineer as Engineer
    participant API as AgentController
    participant Service as AgentRunService
    participant Planner as TaskPlanner
    participant Validator as ValidationService

    Engineer->>API: POST /api/v1/engineering-runs
    API->>Service: create run
    Service->>Planner: plan requirement
    Planner-->>Service: tasks with risk
    Service->>Validator: evaluate candidate output
    Validator-->>Service: pass/fail evidence
    Service-->>Engineer: WAITING_APPROVAL or completed
```

Recommended production validators: isolated checkout, compile, unit/integration tests, mutation tests, OpenAPI diff, schema migration rehearsal, SAST, dependency scan, secret scan, license scan and performance smoke test.
