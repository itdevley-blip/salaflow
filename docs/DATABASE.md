# Database design and integrity

SF-020 provides an empty [local PostgreSQL database](../README.md#run-postgresql-locally) with UTF-8 encoding and SCRAM authentication. Its bootstrap administrator must never become the application account. The default backend remains disconnected. SF-040 uses a separate ephemeral database for the approved school access controls.

## Ownership and relationships

- A school is the tenant boundary. Keep a person's identity separate from school membership and role assignments. A global identity can have different permissions at different schools.
- Require a non-null `school_id` on every tenant-owned record. Document any global reference data explicitly. Derive ownership from the authorized backend context and prevent ordinary updates from moving records between schools.
- Keep teacher assignments, academic periods, classrooms, subjects, students and enrollments within one school. Tie attendance to an eligible enrollment and teaching period. Tie marks to the correct examination, subject and enrollment. Preserve historical context when enrollment changes.
- Define tenant-scoped uniqueness and composite foreign keys. For example, an attendance record's `(school_id, enrollment_id)` should reference a unique enrollment pair `(school_id, id)`. A valid enrollment ID from another school must fail even if application validation misses it.

## Queries and writes

Scope every lookup, join, update, delete, count and export by the authorized school. Start indexes for common school-scoped access paths with the relevant tenant key and verify query plans with representative data. Use parameters for values and allowlists for dynamic identifiers.

Validate date ranges, mark bounds and enrollment eligibility. Define the unit of attendance before choosing a uniqueness rule for duplicate submissions. Use transactions for related changes and guard against concurrent updates. Distinguish missing marks from zero. Retain corrections under the agreed audit and retention policy.

## Migration and recovery review

1. Once Flyway is approved, submit ordered migrations with the corresponding model change. Preserve applied versions and checksums. Document lock impact, expected volume and compatibility with the previous release.
2. For existing data, plan additive changes, scoped backfills and validation before tightening constraints. Require explicit approval for destructive steps and document restoration or forward repair.
3. Verify a clean database and an upgrade from a representative prior schema. Test duplicate, orphan and cross-school writes and a recovery rehearsal with synthetic records.

## School access storage

[Local V001](../backend/db/local/V001__school_access.sql) adds an isolated schema and a restricted login in a single transaction. Apply once in a disposable PostgreSQL cluster before enabling both local profiles. It creates new objects only, needs no backfill and leaves earlier tables intact. The previous backend ignores this schema. On failure roll back and rebuild only the disposable test project. No production migration or Flyway installation is included.

All six tenant tables force RLS for reads and writes. Only provisioning authority is global. Every relationship uses school-scoped identifiers. Teaching assignments bind to the precise target representing class, subject, instructional unit and enrollment. Fixture metadata is synthetic. Business modules must derive this mapping from authoritative data. No academic records are stored here.

The read-only API login has SELECT only. A one-connection HikariCP pool exercises reuse. PostgreSQL JDBC binds IDs and transaction-local context. Both dependencies are managed by Spring Boot (HikariCP Apache-2.0, pgJDBC BSD-2-Clause). Each decision rolls back its read transaction even after errors. Missing or cleared context yields no tenant rows. The URL school selects a candidate scope only. RLS limits query mistakes but cannot authenticate the caller or protect against a privileged role or code that can set arbitrary context. Always validate membership in the scoped query. Never use the bootstrap account for requests or jobs. Run jobs one school per transaction with explicit grants. Test writes under a separate temporary restricted role.
