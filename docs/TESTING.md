# Testing and verification plan

## Documentation checks for Phase 01.1

Compare the checkout with the required file inventory, including dotfiles. Review the content against the brief, follow relative links, compare MVP boundaries and decisions, inspect for secrets and exercise Git ignore rules on representative paths. The original Phase 01.1 deliverables contained no application code.

## Component preview

Follow the [frontend verification steps](../README.md#verify-the-frontend) with the production server on port 3000. Use Chromium and Python Playwright at the [existing pin](../scripts/requirements-keycloak.txt). The frontend development dependencies supply axe-core. From the repository root run:

```sh
python3 scripts/verify-components.py --screenshots /tmp/salaflow-preview
```

The [browser check](../scripts/verify-components.py) uses loopback only. It checks the home page and both preview languages at 320, 390, 768, 1024 and 1440 CSS pixels, including text at 200%, actual rendered font families, focus, motion preferences, disabled buttons, validation and retained edits. It runs axe on both languages at 390 and 1440 px. Inspect the optional PNGs for Khmer marks, spacing and contrast. Automated checks do not replace native-reader and screen-reader review.

## Dashboard integration

Run the [local dashboard procedure](../README.md#verify-the-dashboard-locally). The [live test](../scripts/verify-dashboard.py) uses the registered callback, real Keycloak and an isolated PostgreSQL volume. It verifies session cookies, two tabs, overlapping target IDs, changing grants, membership loss, private no-store responses, renewal, idle expiry, CSRF denial and sign-out. Run the standalone [session](../README.md#verify-authentication-locally) and [school isolation](#school-access-verification) suites separately since they also need port 8090.

Run the following UI regressions with the built Next.js server. The [navigation suite](../scripts/verify-navigation.py) intercepts only test requests to the context APIs. It covers both languages, keyboard and touch, accessibility, zero versus missing counts, delayed responses, revoked access and outages. These screenshots contain fixtures and are not evidence of live school metrics.

```sh
python3 scripts/verify-navigation.py --screenshots /tmp/salaflow-navigation
python3 scripts/verify-components.py
```

## Backend foundation checks

Run `./mvnw clean verify` in `backend/` with JDK 21. [SalaFlowApplicationTests](../backend/src/test/java/com/salaflow/SalaFlowApplicationTests.java) starts the real web application on a random port. It checks the HTTP status and exact JSON fields of the health response, then checks that management discovery, environment, configuration properties and metrics return 404. Inspect `target/surefire-reports/` for the current run. Verify the executable JAR separately with the [startup instructions](../README.md).

## Combined foundation check

Use a clean copy of the same revision for both applications. Follow the [frontend and backend build instructions](../README.md). Use separate terminals for the two production servers.

1. From `frontend/`, run `pnpm start --hostname 127.0.0.1 --port 3000`. Verify the bilingual page and compiled stylesheet before starting the backend.
2. From `backend/`, run `java -jar target/salaflow-backend-0.1.0-SNAPSHOT.jar --server.address=127.0.0.1`. Check `http://127.0.0.1:3000/` and `http://127.0.0.1:8090/actuator/health` together. Expect HTTP 200 for both, with only `{"status":"UP"}` on health.
3. While both are up, compare a direct Node request and requests carrying the frontend origin. From `frontend/`, run the following checks.

   ```sh
   node -e "fetch('http://127.0.0.1:8090/actuator/health').then(async r => console.log(r.status, await r.json()))"
   curl -i -H 'Origin: http://127.0.0.1:3000' http://127.0.0.1:8090/actuator/health
   curl -i -X OPTIONS -H 'Origin: http://127.0.0.1:3000' -H 'Access-Control-Request-Method: GET' http://127.0.0.1:8090/actuator/health
   ```

   Node can read the JSON. The current backend sends no `Access-Control-Allow-Origin` for that origin, so browser JavaScript cannot read the response across ports. The placeholder makes no API calls. These probes establish process compatibility only.
4. Stop the frontend and verify health still works. Stop the backend and confirm both ports are free. Record the revision, commands, results and limitations.

## Local PostgreSQL

After [creating the ignored password file](../README.md#run-postgresql-locally), run [`./scripts/verify-postgres.sh`](../scripts/verify-postgres.sh) from the root. It starts a fresh Compose project on a random loopback port, verifies health and passwordless TCP denial, then writes a synthetic marker. It removes the container and network, starts a different container on the retained volume and checks the exact marker. The script removes only its disposable project and volume on exit. The regular development service can stay running.

For a negative readiness check, use a separate disposable project and a separate secret file. After a healthy first start, run `down`, replace only the disposable password file and start again without removing the volume. Expect `unhealthy` after the retry window. Never change the developer's password file for this test.

## Keycloak authentication

Run the [SF-030 procedure](../README.md#verify-authentication-locally). The Maven suite covers JWT claims and the default-off endpoint. The [browser verification](../scripts/verify-keycloak.py) submits a synthetic login to the real realm, exchanges the code with PKCE, validates the ID token and calls the Spring API with the access token. It expects invalid credentials, missing or malformed tokens, modified signatures, ID tokens, refresh tokens and expired access tokens to fail.

The test waits through the 20-second access lifetime, renews the session and checks rotation. It confirms logout with Keycloak, requires silent login to fail and checks that the old access token fails before expiry and refresh fails. It separately verifies explicit revocation and reuse denial for a rotated refresh token. A successful run exits 0. Use only local synthetic accounts. The callback server listens on loopback for the duration of the test and suppresses URL logging.

The [Spring session test](../scripts/verify-browser-session.py) uses two independent Chromium contexts. With the one-minute test timeout it checks cookie attributes, rotation, replay denial, CSRF, concurrent requests after access expiry, SSO logout and actual idle expiry. The page and form use the same origin. Allow at least 65 seconds.

## School access verification

Run the [local procedure](../README.md#verify-school-access-locally). The [test runner](../scripts/verify-school-access.py) uses a new random Compose project and the pinned PostgreSQL image. It applies V001 alongside an SF-020 marker, checks retention and supplies the restricted runtime login via a temporary owner-only password file. It removes the disposable volume afterwards.

The [SQL checks](../scripts/check-school-isolation.sql) exercise RLS without application filters, absent context, repeated use of a single connection after commit and rollback, a permitted insert, cross-school write denial, composite foreign keys and unchanged records. Chromium logs into the real realm. Requests using that session exercise the six roles against the packaged backend with overlapping target IDs, missing grants, wrong assignments, revoked membership, distinct release audiences and invalid input. Expect 204 for a permitted action, indistinguishable 404 errors for out-of-scope and absent targets, and 401 after logout. No product CRUD, reports, exports or production audit store exist yet.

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
4. Attempt a mismatched tenant reference at the database boundary. Verify rejection, transaction integrity and appropriate audit behavior. Repeat after connection reuse and with absent school context.

## Evidence standard

Record the revision or uncommitted inventory, environment, command, exit status, checks executed, failures, skips and limitations. For manual checks record expected and observed behavior. A zero-test run is insufficient. Link defects to reproducible synthetic cases and rerun affected checks after correction. Follow the [engineering instructions](../AGENTS.md) for handoff.
