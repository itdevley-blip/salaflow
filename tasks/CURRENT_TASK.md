# Current task

## Task ID and phase

SF-014 — Phase 01.4, Backend Foundation.

## Objective

Build, test and run a standalone Java 21 service through the Maven Wrapper.

## Scope

Set up Spring Boot Web MVC, the application entry point and a minimal Actuator health check in `backend/`. Document the module boundary, build and startup procedure.

## Relevant references

- [Project status](../PROJECT_STATUS.md) and [task history](HISTORY.md)
- [Architecture](../docs/ARCHITECTURE.md), [roadmap](../docs/ROADMAP.md) and [testing](../docs/TESTING.md)

## Acceptance criteria

- Verify the pinned Maven distribution with Java 21 and run a clean build.
- Test the health response and confirm sensitive management endpoints are unavailable.
- Start the packaged JAR and verify its HTTP response independently.

## Task-specific constraints

No business features or Phase 01.5 integration work.

## Authorization status

Owner authorized SF-014, closing verification, a commit and push to `feature/SF-014-backend-foundation` and a PR targeting `main`. Merge and subsequent phases require separate authorization.

## Execution status

Verified on Linux with Java 21.0.13.1 and Maven 3.9.16. The clean build and an offline repeat without system Maven on PATH each passed all five tests. The packaged service returned HTTP 200 and only the overall status at `/actuator/health`. The test process was stopped. Review pending.
