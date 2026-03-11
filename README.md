# Secure E-commerce Platform (Week 9)

Enterprise-style Spring Boot 3 security project with:

- JWT access/refresh authentication with refresh rotation
- Token blacklisting on logout
- Role-based and method-level authorization
- OAuth2 login hooks (Google/GitHub)
- Multi-tenant context resolution (`X-Tenant-ID` + JWT tenant claim)
- API rate limiting (Resilience4j)
- Security headers + CORS configuration
- Audit event logging

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security 6
- JJWT
- PostgreSQL + Flyway
- Redis
- Resilience4j

## Run

```bash
docker compose up -d
mvn spring-boot:run
```

If Docker/PostgreSQL is not available, run with local H2 profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Default test/demo users:

- `admin@tenant1.com` / `SecurePass123!`
- `user@tenant1.com` / `SecurePass123!`

## Main Endpoints

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `POST /api/auth/reset-password`
- `GET /api/users/me`
- `GET/POST/PUT /api/tenants/**`

## Security Notes

- Access token expiry: 15 minutes
- Refresh token expiry: 7 days
- Refresh token is revoked and replaced on every refresh call
- Account locks after 5 failed login attempts

## Tests

```bash
mvn test -q
```

Includes:

- JWT creation/validation test
- Security integration tests for auth and unauthorized access
- Auth controller invalid credential test
