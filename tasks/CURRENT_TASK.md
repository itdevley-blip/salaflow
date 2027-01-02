# Phase 05 — SF-050C

**Authorization status.** The owner approved SF-050C implementation, [local API and routing](../docs/DECISIONS.md#sf-050c-local-integration), publication and merge subject to successful checks and mergeability. Phase 06 is not authorized.

**Execution status.** [SF-050B merged](HISTORY.md) in PR #10. SF-050C is implemented and verified locally with synthetic data. All [production blockers](../PROJECT_STATUS.md#open-decisions-and-production-blockers) remain open.

## SF-050C — Dashboard & Authentication Integration

**Objective and scope.** Connect the reviewed B shell to Spring-managed sessions and authorized school context. Show loading, empty, error, denied and available dashboard states in both languages.

**Acceptance criteria.** Verify login, renewal, expiry, CSRF-protected logout, revoked membership, role changes and rapid school switches with overlapping responses. Confirm old data is never displayed after context changes. Distinguish zero from unavailable counts. Use clearly labeled fixtures for state tests only.

**Constraints.** Use the approved [current-user and school-context contracts](../docs/API.md#sf-050c-browser-context). Counts require separate authorized data sources. Preserve U2–U4. No new business workflows, live school records or deployment.

## Shared references and verification

Follow [frontend instructions](../frontend/AGENTS.md), [UI guidelines](../docs/UI_UX_GUIDELINES.md), [security](../docs/SECURITY.md), [decisions](../docs/DECISIONS.md) and [testing guidance](../docs/TESTING.md). After authorization, run pnpm lint, typecheck and production build for each implemented task. Record browser and accessibility evidence and any gaps. For C, rerun session, RBAC and school isolation tests.
