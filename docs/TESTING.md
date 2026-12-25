# Testing and verification plan

## Documentation checks for Phase 01.1

Compare the checkout with the required file inventory, including dotfiles. Review the content against the brief, follow relative links, compare MVP boundaries and decisions, inspect for secrets and exercise Git ignore rules on representative paths. The original Phase 01.1 deliverables contained no application code.

## Backend foundation checks

Run `./mvnw clean verify` in `backend/` with JDK 21. [SalaFlowApplicationTests](../backend/src/test/java/com/salaflow/SalaFlowApplicationTests.java) starts the real web application on a random port. It checks the HTTP status and exact JSON fields of the health response, then checks that management discovery, environment, configuration properties and metrics return 404. Inspect `target/surefire-reports/` for the current run. Verify the executable JAR separately with the [startup instructions](../README.md).

## Planned product checks

| Layer | Evidence to collect once implemented |
| --- | --- |
| Unit | Domain examples for period limits, enrollment eligibility, attendance correction, mark bounds and missing versus zero marks. |
| Database | Fresh and upgrade migrations on PostgreSQL, scoped uniqueness, foreign keys, concurrent edits, recovery and cross-school constraint failures. |
| API and identity | Compare real responses to OpenAPI. Exercise expired and invalid tokens, logout, membership revocation, rejected fields, safe errors and repeated writes. |
| Frontend | Verify form feedback, keyboard navigation, screen reader announcements, Khmer rendering, small screens and all loading, empty, error and success states. |
| End-to-end | Set up a school and period, assign a teacher, enroll a student, take attendance, record marks and reconcile a report card and dashboard in both languages. |
| Release | Review vulnerability scans, privacy of audit logs and exports, service readiness, backup restore and recovery drills. |

## Required isolation scenarios

Use synthetic schools A and B with similar class names and different rosters. Include an assigned teacher, another teacher in A, a person with different roles in both schools, a student and linked and unlinked guardians. Establish a successful authorized request as a control before testing denial.

1. Keep the school A teacher identity and substitute school B's school, session or enrollment identifier individually. Expect denial without a leaked name, count or changed record.
2. Repeat with an unassigned teacher in A and an unlinked guardian. Check lists, details, mutations and exports as applicable. Verify backend denial even when calling the API directly.
3. Switch schools for the dual member. Confirm old data disappears and privileges from A do not carry into B. Revoke membership and retry with the prior session.
4. Attempt a mismatched tenant reference at the database boundary. Verify rejection, transaction integrity and appropriate audit behavior. If RLS is adopted, repeat after connection reuse and with absent school context.

## Evidence standard

Record the revision or uncommitted inventory, environment, command, exit status, checks executed, failures, skips and limitations. For manual checks record expected and observed behavior. A zero-test run is insufficient. Link defects to reproducible synthetic cases and rerun affected checks after correction. Follow the [engineering instructions](../AGENTS.md) for handoff.
