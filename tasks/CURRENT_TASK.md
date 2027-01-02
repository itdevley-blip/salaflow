# Phase 05 — SF-050B

**Authorization status.** The owner authorized SF-050B implementation, publication and merge after checks pass and mergeability is confirmed. SF-050C requires separate authorization.

**Execution status.** [SF-050A merged](HISTORY.md) in PR #9. SF-050B is implemented and verified locally. SF-050C remains unstarted. All [production blockers](../PROJECT_STATUS.md#open-decisions-and-production-blockers) remain open.

## Frontend baseline

[Next.js 16.5.3 and React 19.3.1](../frontend/package.json) use the App Router, [strict TypeScript](../frontend/tsconfig.json), Tailwind CSS 4 and pnpm. The [root layout](../frontend/src/app/layout.tsx) defaults to Khmer. The [home page](../frontend/src/app/page.tsx) remains a static placeholder. The [component preview](../frontend/src/app/components/page.tsx) is independent of authentication and school data.

## SF-050B — Application Layout & Navigation

**Objective and scope.** Use the reviewed A components for a desktop sidebar, mobile drawer, header, language switcher, school selector and account controls. Use clearly identified synthetic contexts until C.

The [navigation preview](../frontend/src/app/app/layout.tsx) is at `/app`. Use Account to choose a sample membership scenario.

**Acceptance criteria.** Verify keyboard, touch and screen-reader navigation, Escape and focus restoration, mobile and desktop widths, and Khmer and English labels. Preserve the selected school across language changes. Clear old school content immediately on switch. Demonstrate no membership, one school and multiple schools.

**Constraints.** Do not imply that hidden navigation grants or enforces permission. Keep academic workflows out of scope.

## SF-050C — Dashboard & Authentication Integration

**Objective and scope.** Connect the reviewed B shell to Spring-managed sessions and authorized school context. Show loading, empty, error, denied and available dashboard states in both languages.

**Acceptance criteria.** Verify login, renewal, expiry, CSRF-protected logout, revoked membership, role changes and rapid school switches with overlapping responses. Confirm old data is never displayed after context changes. Distinguish zero from unavailable counts. Use clearly labeled fixtures for state tests only.

**Constraints.** Agree the [current-user and school-context contracts](../docs/API.md#proposed-sf-050c-browser-context) before integration. Counts require separate authorized data sources. Preserve U2–U4. No new business workflows, live school records or deployment.

## Shared references and verification

Follow [frontend instructions](../frontend/AGENTS.md), [UI guidelines](../docs/UI_UX_GUIDELINES.md), [security](../docs/SECURITY.md), [decisions](../docs/DECISIONS.md) and [testing guidance](../docs/TESTING.md). After authorization, run pnpm lint, typecheck and production build for each implemented task. Record browser and accessibility evidence and any gaps. For C, rerun session, RBAC and school isolation tests.
