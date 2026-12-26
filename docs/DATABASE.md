# Database design and integrity

SF-020 provides an empty [local PostgreSQL database](../README.md#run-postgresql-locally) with UTF-8 encoding and SCRAM authentication. Its bootstrap administrator must never become the application account. The backend has no database connection, application tables or migrations. The [shared tenant model](ARCHITECTURE.md) remains proposed.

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

PostgreSQL row-level security (RLS) is unresolved under [U4](DECISIONS.md). Evaluate transaction-local school context, pooled connection reuse, policy bypass privileges and fail-closed behavior with no context. Backend checks remain required in every case.
