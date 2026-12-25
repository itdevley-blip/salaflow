# Current task

## Task ID and phase

SF-015 — Phase 01.5, Git Baseline and Integration Review.

## Objective

Verify that the merged frontend and backend work alongside each other and record the owner's U1 decisions.

## Scope

Review the initial history, branch strategy, tool versions, repository layout, independent builds and simultaneous local operation.

## Relevant references

- [Project status](../PROJECT_STATUS.md) and [task history](HISTORY.md)
- [Roadmap](../docs/ROADMAP.md), [U1](../docs/DECISIONS.md#u1-integration-review) and [combined checks](../docs/TESTING.md#combined-foundation-check)

## Acceptance criteria

- Confirm the baseline and PR merge history against remote `main`.
- Verify dependency pins, both builds, backend tests and simultaneous HTTP responses.
- Distinguish server reachability from browser access and record the accepted U1 recommendations, remaining limitations and REV-09 outcome.
- Verify the documentation diff and publish the reviewed commit on the feature branch for a PR to `main`.

## Task-specific constraints

Review and documentation only. Leave application code, dependencies, CORS and repository settings unchanged. No Phase 02 work.

## Authorization status

On 2026-12-25 the owner accepted U1 and authorized closing verification, a commit and push to `feature/SF-015-integration-review` and a PR targeting `main`. Merge and Phase 02 remain unauthorized.

## Execution status

Verified on Linux from a clean archive of `e501e50`. All final commands below exited 0.

- Frontend — `pnpm install --offline --frozen-lockfile` succeeded after access to the local pnpm store was granted. All 14 direct versions matched the lockfile and installation. `pnpm lint`, `pnpm typecheck`, `pnpm build` and `pnpm audit` passed with no reported advisories.
- Backend — the Maven archive matched the wrapper SHA-256. `./mvnw -o -B -ntp -C clean verify` passed all five HTTP tests with no skips. The packaged application used Java 21 bytecode.
- Runtime — three paired requests returned HTTP 200 for the bilingual page with compiled CSS and the health response `{"status":"UP"}`. Node read health directly. GET and OPTIONS with the frontend origin returned 200 without browser permission to read the response. Eight additional backend paths and the frontend health path returned 404. Each service worked independently. Both were stopped.

The builds used cached dependencies. No product API, browser session or business workflow exists to test. The browser routing choice remains deferred to the review of U2.
