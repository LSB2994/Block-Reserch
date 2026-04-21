# Authentication — Concept & Flow

A stateless, JWT-based authentication module built with **Hexagonal (Ports & Adapters)** architecture and the **Use Case** pattern.

---

## 1. Core Concepts

### Authentication vs Authorization
| | What it answers | How we do it |
|---|---|---|
| **Authentication (AuthN)** | *Who are you?* | Verify password at login → issue a signed JWT |
| **Authorization (AuthZ)** | *What are you allowed to do?* | `Role` on the user, enforced per endpoint / method |

### Stateless session
The server stores **no HTTP session**. Every request must carry proof (a JWT access token in the `Authorization: Bearer …` header). Scales horizontally — any node can validate the token because it only needs the shared signing key.

### Why two tokens (Access + Refresh)?
Short-lived access + long-lived refresh is the industry standard. A single-token scheme forces a bad trade-off between UX (long lifetime → re-login rarely) and security (short lifetime → small blast radius if stolen).

| | Access token | Refresh token |
|---|---|---|
| Lifetime | **15 min** (short) | **7 days** (long) |
| Carried on | every API call | only `/refresh` and `/logout` |
| Stored server-side? | ❌ pure JWT | ✅ DB row, revocable |
| If stolen | limited blast radius | hardened by **rotation + reuse detection** |

**Why persist refresh tokens in DB?** A pure JWT cannot be revoked — the signature alone makes it valid. We need revocation for logout and for defeating stolen-token replay, so the refresh side is a database-backed ledger.

---

## 2. Architecture — Hexagonal (Ports & Adapters)

```
                 ┌────────────────────────────────────────────┐
                 │                DOMAIN (pure Java)          │
                 │                                            │
  IN PORTS  ────►│  RegisterUseCase   LoginUseCase            │◄──── OUT PORTS
  (driving)      │  RefreshTokensUC   LogoutUseCase           │   (driven)
                 │                                            │
                 │   model/ User, Email, Role, RefreshToken,  │   UserRepository
                 │          TokenPair, TokenType, …           │   RefreshTokenRepository
                 │   exception/ EmailTaken, InvalidCreds, …   │   PasswordHasher
                 └────────────────────────────────────────────┘   TokenIssuer
                          ▲                        ▲
                          │ implements             │ implements
                          │                        │
 ┌────────────────────────┴─┐            ┌─────────┴────────────────────┐
 │  APPLICATION (use cases) │            │  INFRASTRUCTURE (adapters)   │
 │                          │            │                              │
 │  RegisterService         │            │  web/       AuthController   │
 │  LoginService            │            │  security/  JwtTokenIssuer   │
 │  RefreshTokensService    │            │             BCryptHasher     │
 │  LogoutService           │            │             JwtAuthFilter    │
 │  TokenIssuanceService ◄──┤ (facade)   │  persistence/ JPA adapters   │
 └──────────────────────────┘            └──────────────────────────────┘
```

### The Dependency Rule
Dependencies point **inward only**:

```
infrastructure  →  application  →  domain
```

Nothing in `domain/` imports Spring, JPA, Jakarta, or JJWT. This means:
- Swap BCrypt → Argon2: write a new `PasswordHasher` adapter. Domain untouched.
- Swap Postgres → Mongo: write a new `UserRepository` adapter. Domain untouched.
- Unit-test services with in-memory fakes — no Spring context needed.

---

## 3. Package Layout

```
com.app.blockreserch.auth
├── domain/                         ← pure, no framework imports
│   ├── model/
│   │   ├── User.java               ← aggregate root
│   │   ├── Email.java              ← value object (self-validating)
│   │   ├── HashedPassword.java     ← value object
│   │   ├── Role.java               ← USER / ADMIN
│   │   ├── RefreshToken.java       ← domain entity
│   │   ├── TokenPair.java          ← value object
│   │   └── TokenType.java          ← ACCESS / REFRESH
│   ├── port/
│   │   ├── in/                     ← driving ports (use-case interfaces)
│   │   │   ├── RegisterUseCase.java
│   │   │   ├── LoginUseCase.java
│   │   │   ├── RefreshTokensUseCase.java
│   │   │   └── LogoutUseCase.java
│   │   └── out/                    ← driven ports (SPI)
│   │       ├── UserRepository.java
│   │       ├── RefreshTokenRepository.java
│   │       ├── PasswordHasher.java
│   │       └── TokenIssuer.java
│   └── exception/                  ← domain exceptions
│
├── application/                    ← use-case implementations
│   ├── RegisterService.java
│   ├── LoginService.java
│   ├── RefreshTokensService.java
│   ├── LogoutService.java
│   └── TokenIssuanceService.java   ← facade: sign + persist
│
├── infrastructure/                 ← adapters (framework-aware)
│   ├── persistence/
│   │   ├── jpa/                    ← JPA entities + Spring Data repos
│   │   ├── mapper/                 ← domain ↔ entity
│   │   ├── UserRepositoryAdapter.java
│   │   └── RefreshTokenRepositoryAdapter.java
│   ├── security/
│   │   ├── JwtProperties.java
│   │   ├── JwtTokenIssuerAdapter.java
│   │   ├── BCryptPasswordHasherAdapter.java
│   │   ├── SecurityUser.java       ← Spring UserDetails wrapper
│   │   ├── DomainUserDetailsService.java
│   │   └── JwtAuthenticationFilter.java
│   └── web/
│       ├── AuthController.java
│       ├── UserController.java
│       ├── dto/                    ← web request/response shapes
│       ├── mapper/AuthWebMapper.java
│       └── error/GlobalExceptionHandler.java  ← RFC 7807
│
└── config/
    └── SecurityConfig.java         ← filter chain, roles, method security
```

---

## 4. Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Hexagonal / Ports & Adapters** | whole module | Domain independent of framework & DB |
| **Use Case (one class, one action)** | `application/*Service` | Single Responsibility; readable history |
| **Command object** | `UseCase.Command` records | Explicit input contract at the boundary |
| **DTO + Mapper** | `web/dto/`, `web/mapper/`, `persistence/mapper/` | Web & DB shapes never leak into domain |
| **Value Object** | `Email`, `HashedPassword` | Self-validating immutable data; prevents mixing raw & hashed |
| **Factory Method** | `User.register(...)`, `User.hydrate(...)`, `RefreshToken.issue(...)` | Force valid construction paths |
| **Repository (out port)** | `UserRepository`, `RefreshTokenRepository` | Persistence as abstraction |
| **Strategy** | `TokenType` + `TokenIssuer.issue(user, type)` | Same call path, different token |
| **Facade** | `TokenIssuanceService` | Collapses "sign + persist" flow used by register / login / refresh |
| **Adapter** | `*Adapter` classes | Translate framework calls into port calls |
| **Chain of Responsibility** | Spring `SecurityFilterChain` + `JwtAuthenticationFilter` | Standard filter pipeline |
| **Dependency Inversion** | services depend on ports, not impls | Swap vendors; test with fakes |
| **Problem Details (RFC 7807)** | `GlobalExceptionHandler` | Standard machine-readable errors |

---

## 5. Flows

### 5.1 Register

```
Client                   AuthController        RegisterService       Adapters
  │  POST /api/auth/register {email, pwd, name}
  │ ──────────────────────►│
  │                        │ toCommand (mapper)
  │                        │ ──────────────────►│
  │                        │                    │ Email.of(...)          ← VO validates format
  │                        │                    │ userRepo.existsByEmail?
  │                        │                    │   ─────────────────► UserRepositoryAdapter → JPA
  │                        │                    │ passwordHasher.hash  → BCrypt adapter
  │                        │                    │ User.register(...)   ← factory builds aggregate
  │                        │                    │ userRepo.save        → JPA
  │                        │                    │ tokenIssuance.issuePair(user)
  │                        │                    │   ├─ TokenIssuer.issue(ACCESS)
  │                        │                    │   ├─ TokenIssuer.issue(REFRESH)
  │                        │                    │   └─ refreshRepo.save(row)
  │                        │◄────── TokenPair ──│
  │ ◄─── 201 TokenResponseDto {access, refresh, "Bearer", expiresInMs}
```

### 5.2 Login

```
POST /api/auth/login ─► LoginService
                          ├─ Email.of(email)                  (throws → 401 InvalidCredentials)
                          ├─ userRepo.findByEmail             (empty → 401)
                          ├─ user.enabled && passwordHasher.matches(raw, user.password)   (no → 401)
                          └─ tokenIssuance.issuePair(user)    ── same as above
                                        │
                                        ▼
                               200 TokenResponseDto
```

### 5.3 Authenticated request — `GET /api/me`

```
Client                          Spring FilterChain                  Controller
  │  GET /api/me  Authorization: Bearer <access>
  │ ──────────────────────────►│
  │                            │ JwtAuthenticationFilter
  │                            │   ├─ tokenIssuer.parse(token)  (signature, issuer, expiry)
  │                            │   ├─ require typ == ACCESS
  │                            │   ├─ userDetailsService.loadUserByUsername(email)
  │                            │   └─ SecurityContextHolder.setAuthentication(...)
  │                            │ authorizeHttpRequests → authenticated? ✓
  │                            │ @PreAuthorize (if present) ✓
  │                            │ ──────────────►│ UserController.me(@AuthenticationPrincipal SecurityUser)
  │                            │                │ returns AuthWebMapper.toDto(principal.domainUser())
  │ ◄─── 200 MeResponseDto ────┤◄───────────────┤
```

### 5.4 Refresh — rotation + replay detection

```
POST /api/auth/refresh {refreshToken}
   │
   ▼
RefreshTokensService
   ├─ tokenIssuer.parse   → must succeed  (else 401)
   ├─ require type == REFRESH             (else 401)
   ├─ refreshRepo.findByToken             (missing → 401)
   ├─ stored.isUsable(now)?
   │     │ NO (revoked OR expired)
   │     │   └─► refreshRepo.revokeAllForUser(userId)    ← family-wide kill: replay detected
   │     │       throw InvalidTokenException             ← forces re-login
   │     └ YES
   │        ├─ refreshRepo.save(stored.revoke())         ← rotate: old token dies
   │        └─ tokenIssuance.issuePair(user)             ← fresh pair (new refresh stored)
   ▼
200 TokenResponseDto
```

**Why "revoke all for user" on replay?** If a revoked refresh token is ever presented again, only an attacker would do that (the legitimate client already traded it for a new one). Kill the entire refresh family for that user and force re-login. This is OAuth 2.0 Refresh Token Rotation with **reuse detection**.

### 5.5 Logout

```
POST /api/auth/logout {refreshToken}
   │
   ▼
LogoutService
   └─ refreshRepo.findByToken.ifPresent → save(rt.revoke())
   │
   ▼  204 No Content
```

> ⚠ The access token remains valid until its natural expiry. That is the *cost of stateless JWT*. Mitigations:
> - Keep access TTL short (15 min).
> - If instant revocation is required, add a `jti` denylist in Redis and check it in `JwtAuthenticationFilter`.

---

## 6. Class-level call graph

```
AuthController         (driving adapter, depends on In-Ports)
   └─► RegisterUseCase / LoginUseCase / …        (interface)
         ▲ implemented by
   RegisterService / LoginService / …            (application)
         └─► UserRepository, PasswordHasher,
             TokenIssuer, RefreshTokenRepository (out-ports, interface)
               ▲ implemented by
         UserRepositoryAdapter         (→ UserJpaRepository → UserJpaEntity)
         BCryptPasswordHasherAdapter   (→ Spring PasswordEncoder)
         JwtTokenIssuerAdapter         (→ JJWT + JwtProperties)
         RefreshTokenRepositoryAdapter (→ RefreshTokenJpaRepository)
```

The controller never references `RegisterService` directly — it asks for `RegisterUseCase`. This is Dependency Inversion in the small: we can add a decorator (e.g. `TracingRegister`, `RateLimitedRegister`) or swap the implementation without touching the controller.

---

## 7. HTTP API Reference

| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | public | `{email, password, fullName}` | `201 TokenResponseDto` |
| `POST` | `/api/auth/login` | public | `{email, password}` | `200 TokenResponseDto` |
| `POST` | `/api/auth/refresh` | public | `{refreshToken}` | `200 TokenResponseDto` |
| `POST` | `/api/auth/logout` | public | `{refreshToken}` | `204` |
| `GET`  | `/api/me` | Bearer | — | `200 MeResponseDto` |
| `GET`  | `/api/admin/ping` | Bearer + `ROLE_ADMIN` | — | `200 "pong from admin"` |

### TokenResponseDto
```json
{
  "accessToken": "eyJhbGciOi…",
  "refreshToken": "eyJhbGciOi…",
  "tokenType": "Bearer",
  "expiresInMs": 900000
}
```

### Error shape (RFC 7807 Problem Details)
```json
{
  "type": "urn:problem:authentication-failed",
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid email or password"
}
```

---

## 8. Configuration

`application.properties`:

```properties
app.jwt.secret=<base64-256bit-secret>          # override via env in prod
app.jwt.access-token-ttl-ms=900000             # 15 min
app.jwt.refresh-token-ttl-ms=604800000         # 7 days
app.jwt.issuer=block-reserch
```

Secret must be **≥ 256 bits** (HS256). Rotate by introducing a `kid` header and a key map.

---

## 9. Try it locally

```bash
./gradlew bootRun
```

```bash
# Register
curl -X POST localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"a@b.com","password":"password123","fullName":"Alice"}'

# Protected call
curl localhost:8080/api/me -H 'Authorization: Bearer <accessToken>'

# Refresh
curl -X POST localhost:8080/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refreshToken>"}'

# Logout
curl -X POST localhost:8080/api/auth/logout \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refreshToken>"}'
```

---

## 10. Intentionally out of scope (extension points)

| Feature | Where it plugs in |
|---|---|
| OAuth2 / social login | new `LoginUseCase` implementation |
| Email verification | domain event published from `RegisterService` |
| Rate limiting | filter before `JwtAuthenticationFilter` |
| Token hashing in DB | store `SHA-256(refresh)`; DB leak ≠ live tokens |
| Key rotation | `kid` header + `Map<String, SecretKey>` |
| Audit log | decorator around each use case |
| Instant revocation | Redis `jti` denylist checked in the filter |

---

## 11. Testing strategy

Because ports are interfaces, use cases can be unit-tested with plain in-memory fakes — **no Spring Context required**.

```
RegisterServiceTest
  ├─ new InMemoryUserRepository()
  ├─ new NoOpPasswordHasher()
  ├─ new StubTokenIssuer()
  └─ assert: registering twice with the same email throws EmailAlreadyRegisteredException
```

Integration tests use `@SpringBootTest` + Testcontainers for the real Postgres wiring, covering the adapters.

---

## 12. Glossary

- **Port** — an interface the domain owns. *In-port* = driven from outside (use cases). *Out-port* = driven to outside (SPI).
- **Adapter** — a concrete implementation of a port living in `infrastructure/`.
- **Aggregate** — a consistency boundary in the domain (`User` here).
- **Value Object** — immutable, equal-by-value (`Email`, `HashedPassword`).
- **Use Case** — one class that executes one business operation end-to-end.
- **Command** — the input record of a use case.
