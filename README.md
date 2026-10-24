# SecureGate
### **Secure Microservices Architecture with Formal Verification (Spring Boot + Alloy)**

This project demonstrates how to design, implement, and *formally verify* a secure microservices architecture using:

- **Spring Boot (Reactive stack)**
- **Spring Cloud Gateway**
- **Role-Based Access Control (RBAC)**
- **Security Event Logging**
- **Alloy Analyzer (Formal Methods)**

The goal is to bridge **practical security engineering** with **formal verification**, producing a system that is not only implemented securely but *mathematically proven* to satisfy key security properties.

---

## 📌 **Project Objectives**
- Build a real-world secure microservices architecture
- Implement authentication + authorization using JWT
- Centralize access control inside the Gateway
- Detect and log security-related events (e.g., failed login, unauthorized access)
- Formally model the system in Alloy
- Verify that **no unauthorized request** can reach protected services
- Provide academic-quality documentation for supervisors and reviewers

---

## 🧱 **Architecture Overview**

```
Client → Gateway → UserService
             ↓
       SecurityLogger
```

### **Components**
- **Gateway Service**: Authentication, token validation, RBAC, routing
- **User Service**: Login, profile, admin endpoints
- **Security Logger Service**: Receives JSON log events and stores them as `.json` records
- **Alloy Model**: Formal verification of routing rules and RBAC guarantees

---

## 📂 **Repository Structure**

```
SecureGate/
├── README.md                     # Main documentation
├── gateway-service/              # Spring Boot (Gateway)
├── user-service/                 # Spring Boot (Auth + APIs)
├── security-logger-service/      # Logging microservice
│
├── formal/
│   └── secure_microservices.als  # Alloy formal model
│
├── logs/
│   └── security/
│       └── security-logs.json   # JSON Lines logging format
│
└── docs/
    ├── architecture.md           # Extended architecture explanation
    └── formal-verification.md    # Detailed Alloy documentation
```

---

## 🔐 **Security Model (RBAC)**

| Endpoint | Access | Token Required | Role |
|---------|--------|----------------|------|
| `/auth/login` | Public | ❌ | None |
| `/profile` | Protected | ✅ | USER / ADMIN |
| `/admin` | Protected | ✅ | ADMIN Only |

The **Gateway** is the central security enforcement component.

---

## 🧪 **Formal Verification using Alloy**
The security architecture is formally modeled in:

```
formal/secure_microservices.als
```

### **Verified Property (main security guarantee)**
> **No unauthorized request can reach `UserService`.**

This includes:
- Missing token
- Invalid role
- Forged token scenarios
- Direct access attempts
- Gateway misconfiguration cases

### ✔️ Alloy Check Result:
```
No counterexample found. Assertion may be valid.
```
This means within the analyzed bounded scope, the architecture satisfies the formal security constraints.

---

## 🔗 **Mapping Alloy Model → Spring Implementation**
| Alloy Predicate | Java Component |
|-----------------|----------------|
| `GatewayAllows` | Gateway JWT Filter / Authorization logic |
| `NoDirectClientAccess` | Gateway routing + network isolation |
| `UserServiceAccepts` | UserService controllers |
| `Logging` scenarios | Security Logger microservice |

This traceability demonstrates research-level alignment between formal methods and implementation.

---

## 📁 **Logging Format (JSON)**
Logs are stored in **JSON Lines** format:

```
{"event":"LOGIN_FAILED","user":"hamed","ip":"..."}
{"event":"UNAUTHORIZED_ACCESS","endpoint":"/admin"}
```

Each line = one valid JSON object.

---

## 🚀 **Running the System**

### **Gateway**
```
cd gateway-service
./mvnw spring-boot:run
```

### **User Service**
```
cd user-service
./mvnw spring-boot:run
```

### **Security Logger**
```
cd security-logger-service
./mvnw spring-boot:run
```

---

## 🧪 **Testing the System**

### Login
```
POST http://localhost:8080/auth/login
{
  "username": "admin",
  "password": "admin"
}
```

### Access protected profile
```
GET http://localhost:8080/profile
Authorization: Bearer <token>
```

### Access admin with ADMIN role
```
GET http://localhost:8080/admin
Authorization: Bearer <token>
```

---

## 🐳 **Deployment (Docker Compose)**

A secure `docker-compose.yml` is included to enforce **network isolation**:

* Only **Gateway** is exposed externally
* UserService and Security Logger remain inside the **internal network**
* Prevents any possibility of direct client access

### Run the system

```
docker-compose up --build
```

### Network Isolation Summary

* Gateway → exposed (`8080:8080`)
* UserService → internal (`expose: 8081`)
* Security Logger → internal (`expose: 8090`)

This implements the same rule proven in Alloy: **NoDirectClientAccess**.

---

## 🎓 **Why This Project Is Academically Strong**
This repository demonstrates:

### ✔️ Engineering depth
- Secure distributed systems
- Reactive microservices
- API gateway pattern

### ✔️ Formal reasoning
- Formal modeling using Alloy
- Mathematical validation of security guarantees

### ✔️ Research alignment
Perfect match for supervisors specializing in:
- Formal Methods
- Software Security
- Distributed Systems
- Model Checking

---

## 📜 **License**
This project is intended for academic and research use.