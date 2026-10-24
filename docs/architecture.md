# Architecture Overview

This document provides a detailed technical description of the architecture for **SecureGate**, including diagrams for system components, request flows, and sequence-level behavior.

All diagrams are included using **Mermaid** so that they can be rendered in GitHub or documentation viewers.

---

# 🧱 System Architecture Diagram

```mermaid
graph LR
    C[Client]
    G[Gateway Service]
    U[User Service]
    L[Security Logger Service]

    C --> G
    G --> U
    G --> L

    subgraph Internal Network
        G
        U
        L
    end
```

**Description:**

* The **Gateway** is the sole entry point for external clients.
* All authentication, JWT validation, and RBAC enforcement occur inside the Gateway.
* The **User Service** exposes business logic endpoints (`/profile`, `/admin`), but is **never directly reachable** by clients.
* The **Security Logger Service** receives security events and stores them in JSONL format.

---

# 🔐 Authentication & Authorization Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant U as UserService
    participant L as SecurityLogger

    C->>G: POST /auth/login
    G->>U: Forward login request
    U-->>G: Return JWT token
    G-->>C: Return signed JWT

    Note over C,G: Client now makes authenticated requests

    C->>G: GET /profile (Authorization: Bearer token)
    G->>G: Validate Token + Check RBAC
    G->>U: Forward request
    U-->>G: Response
    G-->>C: Response

    C->>G: GET /admin with USER role
    G->>G: Token validation fails (RBAC)
    G->>L: Log UNAUTHORIZED_ACCESS event
    G-->>C: 403 Forbidden
```

**Highlights:**

* JWT validation and RBAC logic happen *only* at the Gateway.
* Unauthorized attempts generate events sent to the Security Logger.
* Services never trust the client directly.

---

# 🧪 Security Enforcement Layers

```mermaid
graph TD
    A[Client Request]
    B[Gateway - Authentication]
    C[Gateway - Authorization]
    D[Forward to UserService]
    E[Security Logger]

    A --> B
    B -->|Token OK| C
    C -->|Role OK| D
    C -->|Role Fail| E
    B -->|Token Fail| E
```

**Layers:**

1. **Authentication**: JWT validation
2. **Authorization**: Role-based access control
3. **Event Logging**: Every failure is logged into the logging service
4. **Isolation**: UserService is protected behind Gateway

---

# 📂 Component Diagram

```mermaid
graph LR

subgraph Gateway Service
    GF[JWT Filter]
    GR[Route Config]
    GS[RBAC Rules]
end

subgraph User Service
    UL[Login Controller]
    UP[Profile Controller]
    UA[Admin Controller]
end

subgraph Logger Service
    LE[Event Controller]
    LJ[JSONL Writer]
end

GF --> GR
GR --> UL
GR --> UP
GR --> UA
GF --> GS
GF --> LE
```

---

# 📘 Example: Request Routing Rules

```mermaid
graph LR
    A[/auth/login/] --> B((Public))
    C[/profile/] --> D((USER or ADMIN))
    E[/admin/] --> F((ADMIN only))
```

---

# 🔌 Network Isolation Model

```mermaid
graph TB
    C[Client]
    subgraph Public Internet
    end

    C -->|HTTPS| G[Gateway]

    subgraph Internal Network
        U[UserService]
        L[SecurityLogger]
    end

    G --> U
    G --> L
```

### Why This Matters

This layout ensures:

* Clients *cannot* call UserService or Logger directly
* Gateway controls all security decisions
* Implementation matches Alloy formal model

---

# 📑 Summary

* Gateway is the **single point of enforcement**.
* UserService and Security-Logger are **internal-only** (Docker network enforced).
* All security decisions centralized at Gateway.
* Architecture designed to align with **formal verification model**.
* Sequence diagrams demonstrate secure request handling in real scenarios.
* Network isolation enforces structural guarantees proven in Alloy.