# GRC Platform

Governance, risk and compliance platform for banks and finance companies: risk register, RCSA, controls,
incidents and losses, and (later) compliance obligations and KRIs. Arabic-first (RTL) with English.
Installs on the client's own servers; the same build can run on a rented cloud server.

- Release 1 scope: [docs/01-release-1-scope.md](docs/01-release-1-scope.md)
- Data model: [docs/02-data-model.md](docs/02-data-model.md)

## Stack
| Part | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4, Spring Security (JWT from Keycloak), JPA, Liquibase |
| Database | PostgreSQL 16 (schema kept portable for Oracle and SQL Server) |
| Identity | Keycloak (password policy, lockout, MFA, SSO via SAML/OIDC/LDAP) |
| Frontend | React 19, TypeScript, Ant Design (RTL), i18next |

## Run locally
1. Install Docker Desktop, Java 21 and Node.js 22.
2. `cp deploy/.env.example deploy/.env` and set the three passwords.
3. `cd deploy && docker compose up -d` (PostgreSQL on 5432, Keycloak on 8180).
4. In Keycloak (http://localhost:8180, realm `grc`) create your first user and give it the `grc-admin` role.
   The realm ships with no built-in accounts on purpose.
5. Backend: `cd backend && GRC_DB_PASSWORD=<your password> mvn spring-boot:run` (port 8080).
6. Frontend: `cd frontend && npm install && npm run dev` (http://localhost:5173).

## Tests
- Backend: `cd backend && mvn verify` (also writes the SBOM to `target/classes/META-INF/sbom/application.cdx.json`).
- Frontend: `cd frontend && npm test`.
CI runs both plus Semgrep and Trivy scans on every push.

## Built so far
- Tenant-aware base entity with audit columns, optimistic locking and soft delete.
- Tamper-evident audit log (SHA-256 hash chain) with list and verify endpoints; reading the log is itself logged.
- Business units API with bilingual names, line of defence, tree with cycle checks, admin-only changes.
- Arabic/English UI shell with live RTL/LTR switching.
