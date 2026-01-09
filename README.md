# Pinglet API 🚀

Pinglet is a real-time instant messaging platform built with a **modular monolith first** approach using Spring Boot, designed to evolve into a **polyglot microservice architecture** (Spring Boot + Go).

This repository contains the **Pinglet API** — the core backend responsible for:
- authentication
- user management
- security
- policy enforcement

---

## 🧠 Architecture Philosophy

- **Spring Modulith** for strong module boundaries
- **JWT (RSA)** for stateless access tokens
- **Redis** for refresh tokens, session control, and policy caching
- **Event-driven policy invalidation**
- Designed to later extract **Realtime services into Go**

---

## 📦 Modules

### `auth`
Responsible for:
- signup / login / logout
- JWT access tokens
- refresh token rotation
- email verification
- enforcing user policy (banned, deleted, verified)

Public endpoints:
- `POST /auth/signup`
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`
- `GET  /auth/verify-email?token=...`

---

### `user`
Responsible for:
- user lifecycle
- profile data
- soft delete
- policy state (deleted, banned, verified)

Endpoints:
- `GET    /users/me` – private profile
- `GET    /users/@{username}` – public profile
- `DELETE /users/me` – self delete (soft delete)

---

## 🔐 Security

- Access tokens: **JWT (RS256)**
- Refresh tokens: **opaque, Redis-backed**
- Stateless HTTP API
- Policy enforcement:
    - deleted users blocked
    - banned users blocked
    - unverified emails blocked

---

## 🔑 JWT Keys

JWT uses RSA keys located at:


src/main/resources/keys/

├── jwt-private.pem

└── jwt-public.pem


---

## 🧪 Status

- ✅ User lifecycle
- ✅ Authentication & authorization
- ✅ Email verification (stub)
- 🔜 WebSocket / STOMP authentication
- 🔜 Realtime service (Go)
- 🔜 Chat & messaging

---

## 🛠️ Tech Stack

- Java 21
- Spring Boot
- Spring Security
- Spring Modulith
- PostgreSQL
- Redis
- JWT (jjwt)
- Docker (coming next)

---

## 📌 Notes

This project intentionally starts as a **modular monolith** to ensure:
- clean boundaries
- fast iteration
- safe evolution to microservices

---

## 👤 Author

Built by **Saumik Talukdar**  
Aspiring backend engineer | Distributed systems enthusiast

