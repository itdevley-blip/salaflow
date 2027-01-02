# SalaFlow

SalaFlow is a planned Khmer and English educational SaaS platform for Cambodian schools. It brings school operations, student records, learning management and interactive classroom tools into one product vision.

The [frontend](frontend/package.json) serves a static home page and [component preview](frontend/src/app/components/page.tsx) without a backend. The [dashboard](#verify-the-dashboard-locally) requires the opt-in local integration.

The Project Manager's Phase 01.1 report-level review passed. Final documentation approval remains pending.

## Run the frontend

Use Node.js 24 and pnpm 11.25.0. From the repository root, run the following commands.

```sh
cd frontend
pnpm install --frozen-lockfile
pnpm dev
```

Open the local address printed by Next.js (port 3000 by default). The root route should show SalaFlow and the development notice in both languages. Visit `/components` to try the design system with sample data. Use the dashboard procedure for `/app`. Stop the server with Ctrl+C.

## Verify the frontend

From `frontend/`, run each check before starting the production server.

```sh
pnpm lint
pnpm typecheck
pnpm build
pnpm audit
pnpm start
```

Check that `/` returns HTTP 200 with the bilingual notice and loads the compiled Tailwind stylesheet. The App Router entry points are in `src/app/`. Next.js generates `next-env.d.ts` and `.next/` locally. Commit the pnpm lockfile when dependencies change. Follow the [component checks](docs/TESTING.md#component-preview) for browser verification.

## Verify and run the backend

Use a Java 21 JDK and set `JAVA_HOME` to its installation directory. The [Maven Wrapper](backend/.mvn/wrapper/maven-wrapper.properties) downloads Maven 3.9.16 and verifies its SHA-256 checksum. The first build requires access to Maven Central. No system Maven installation, database or identity provider is required.

From the repository root, run the following commands. On Windows use `.\mvnw.cmd` in place of `./mvnw`.

```sh
cd backend
./mvnw --version
./mvnw clean verify
java -jar target/salaflow-backend-0.1.0-SNAPSHOT.jar
```

In another terminal, run `curl -fsS http://127.0.0.1:8090/actuator/health`. A healthy process returns HTTP 200 with `{"status":"UP"}`. Set `SERVER_PORT` to change the port and use the same value in the request. Stop the server with Ctrl+C.

The [Spring Boot application](backend/src/main/java/com/salaflow/SalaFlowApplication.java) exposes only a health check by default. See the [backend tests](docs/TESTING.md) for the HTTP checks performed during verification.

## Run PostgreSQL locally

The [Compose service](compose.yaml) runs PostgreSQL 17.12 independently of both applications. Use Docker Engine, Docker Compose v2 with `up --wait`, a POSIX shell and OpenSSL. Run the commands from the repository root. Use synthetic data only.

On first setup, create the local password once. The command refuses to overwrite an existing file. Keep the file with its matching volume.

```sh
(umask 077 && mkdir -p .secrets && set -C && openssl rand -hex 32 > .secrets/postgres_password)
```

Start the database and check its status.

```sh
docker compose config --quiet
docker compose up -d --wait --wait-timeout 90 postgres
docker compose ps
docker compose port postgres 5432
```

Expect `healthy` and `127.0.0.1:5432`. If the port is busy, set `SALAFLOW_POSTGRES_PORT` in an ignored root `.env` before starting. The database is `salaflow`. The local `postgres` role is for administration only. To query it without displaying the password or installing a host client, run

```sh
docker compose exec postgres sh -ec 'PGPASSWORD="$(cat "$POSTGRES_PASSWORD_FILE")" exec psql -X -w -h 127.0.0.1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Exit with `\q`. Run [the isolated persistence test](docs/TESTING.md#local-postgresql) with `./scripts/verify-postgres.sh`. Use `docker compose down` to stop the service and retain the named volume. Do not add `--volumes` if you need the data. See [local operations and recovery](docs/DEPLOYMENT.md#local-postgresql) before changing the password, image or volume.

## Verify authentication locally

SF-030 provides a disposable Keycloak realm, an opt-in Spring Security endpoint and an automated Chromium login. The Next.js placeholder remains independent. Use a trusted local machine and synthetic data. The in-memory realm is reset whenever Keycloak restarts.

From the repository root, start the identity provider and backend in one terminal. Use a local Docker daemon. On Linux the container runs as UID 1000 and must be able to read the two owner-only files generated under `.secrets/`. Do not grant public read access.

```sh
./scripts/setup-keycloak.sh
cd backend
./mvnw clean verify
java -jar target/salaflow-backend-0.1.0-SNAPSHOT.jar --spring.profiles.active=keycloak-local --server.servlet.session.timeout=1m
```

From the root in another terminal, use Python 3 in a dedicated virtual environment outside the checkout. Install the [test dependencies](scripts/requirements-keycloak.txt) once. If Chromium is unavailable on PATH, run `python -m playwright install chromium` in that environment.

```sh
python -m pip install -r scripts/requirements-keycloak.txt
python scripts/verify-keycloak.py
python scripts/verify-browser-session.py
```

Open `http://localhost:8090/auth/` for the Spring browser check. The one-minute timeout override is for the idle expiry test. Restart Keycloak after changing the realm import. Keep ports 8180 (Keycloak), 8181 (test callback) and 8090 (backend) available on loopback. The [test](docs/TESTING.md#keycloak-authentication) waits for real expiry. Stop the Java process with Ctrl+C and run `docker compose stop keycloak`. No PostgreSQL service or Keycloak administrator is required. See the [U2 evaluation](docs/DECISIONS.md#u2-browser-session-evaluation) before enabling a product login.

## Verify school access locally

Use the PostgreSQL password file, Java 21 and Python verification environment described above. Leave ports 8090 and 8181 free. The test starts its own backend and disposable PostgreSQL project. It leaves the developer database untouched.

```sh
./scripts/setup-keycloak.sh
(cd backend && ./mvnw clean verify)
python scripts/verify-school-access.py
docker compose stop keycloak
```

See [school access verification](docs/TESTING.md#school-access-verification) and the [role matrix](docs/DECISIONS.md#u3-school-permissions).

## Verify the dashboard locally

Use only synthetic data on a trusted local machine. Meet the [school access prerequisites](#verify-school-access-locally), including the PostgreSQL password file, Python test environment and free loopback ports. Start Keycloak with the current realm import. If the disposable realm was running before its callback changed, restart that service first. From the repository root run the following in one terminal.

```sh
./scripts/setup-keycloak.sh
(cd backend && ./mvnw clean verify)
cd frontend
SF_DASHBOARD_LOCAL=1 pnpm build
pnpm start --hostname 127.0.0.1 --port 3000
```

From the repository root in another terminal run `python3 scripts/verify-dashboard.py`. The test starts Spring on port 8090 with a disposable database and opens `http://localhost:3000/app` in Chromium. It removes its own database and stops Spring on exit. Stop Next.js with Ctrl+C and stop the disposable identity service with `docker compose stop keycloak` when finished.

For manual local verification, start the packaged backend from `backend/` with `--spring.profiles.active=keycloak-local,school-local,dashboard-local` instead of running the test. Set `SF_DB_PORT` and `SF_DB_PASSWORD_FILE` for an isolated [V001](backend/db/local/V001__school_access.sql) database and its restricted `sf_access` login. An account without seeded active memberships sees the empty state. Use localhost in the browser. [Verification details](docs/TESTING.md#dashboard-integration) distinguish actual sessions from UI fixtures.

## Where to start

| Question | Reference |
| --- | --- |
| What exists and what is authorized next? | [Project status](PROJECT_STATUS.md) and [roadmap](docs/ROADMAP.md) |
| Who uses SalaFlow and what belongs in the MVP? | [Product requirements](docs/PRD.md) |
| Which technical choices are proposals or still open? | [Architecture](docs/ARCHITECTURE.md) and [decision register](docs/DECISIONS.md) |
| How should school records and requests be handled? | [Database](docs/DATABASE.md), [API](docs/API.md) and [security](docs/SECURITY.md) |
| How should the interface work in both languages? | [UI/UX guidelines](docs/UI_UX_GUIDELINES.md) |
| How should changes be verified and released? | [Testing](docs/TESTING.md) and [deployment](docs/DEPLOYMENT.md) |

Read [engineering instructions](AGENTS.md) before editing. The [environment example](.env.example) documents the optional local port setting. Keep local values and private data out of Git.
