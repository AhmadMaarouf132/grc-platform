# Notes for AI coding assistants

- Read docs/01-release-1-scope.md and docs/02-data-model.md before adding features.
- Every business table extends BaseEntity (tenant_id, audit columns, version, soft delete).
- Every create/update/delete calls AuditService.record inside the same transaction.
- Liquibase changelogs use portable types only (no JSONB, arrays or PostgreSQL-only SQL).
- All user-facing text goes through i18n (ar.json and en.json together); test screens in RTL.
- Never add built-in or default user accounts; users live in Keycloak.
- Run `mvn verify` in backend and `npm test` in frontend before committing.
