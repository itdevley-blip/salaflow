# Phase 05 planning

**Authorization status:** Planning only. All three tasks await owner approval of the visual design and explicit authorization to implement. No UI, dependency, authentication or database change is authorized by this plan.

**Execution status:** SF-050A, SF-050B and SF-050C are unstarted. Review them in order. [Phase 04 is complete](HISTORY.md). All [production blockers](../PROJECT_STATUS.md#open-decisions-and-production-blockers) remain open.

## Frontend baseline

At `818f93c`, [Next.js 16.5.3 and React 19.3.1](../frontend/package.json) use the App Router, [strict TypeScript](../frontend/tsconfig.json), Tailwind CSS 4 and pnpm. The [root layout](../frontend/src/app/layout.tsx) sets Khmer as the default language. The [home page](../frontend/src/app/page.tsx) is a static bilingual placeholder. [Global CSS](../frontend/src/app/globals.css) uses system fonts with a Noto Sans Khmer fallback. There is no shared component library, locale switcher, dashboard, session client or school selector.

## SF-050A — Design System & Component Library

**Objective and scope.** Define the reusable visual language and controls needed by the shell. Review palette, typography, spacing, focus, borders, disabled states and feedback patterns. Evaluate shared buttons, links, fields and status messages.

**Acceptance criteria.** Demonstrate Khmer combining marks and mixed-script wrapping, contrast, keyboard focus, accessible labels, zoom and reduced motion. Verify loading, disabled and error states without relying on color alone.

**Constraints.** Await the owner's visual reference or approval of the proposed direction. The current teal placeholder does not settle the palette. Inter, Kantumruy Pro, shadcn/ui, Lucide React and next-intl remain candidates. Review need, compatibility, licenses and security before adding any dependency.

## SF-050B — Application Layout & Navigation

**Objective and scope.** Use the reviewed A components for a desktop sidebar, mobile drawer, header, language switcher, school selector and account controls. Use clearly identified synthetic contexts until C.

**Acceptance criteria.** Verify keyboard, touch and screen-reader navigation, Escape and focus restoration, mobile and desktop widths, and Khmer and English labels. Preserve the selected school across language changes. Clear old school content immediately on switch. Demonstrate no membership, one school and multiple schools.

**Constraints.** Do not imply that hidden navigation grants or enforces permission. Keep academic workflows out of scope.

## SF-050C — Dashboard & Authentication Integration

**Objective and scope.** Connect the reviewed B shell to Spring-managed sessions and authorized school context. Show loading, empty, error, denied and available dashboard states in both languages.

**Acceptance criteria.** Verify login, renewal, expiry, CSRF-protected logout, revoked membership, role changes and rapid school switches with overlapping responses. Confirm old data is never displayed after context changes. Distinguish zero from unavailable counts. Use clearly labeled fixtures for state tests only.

**Constraints.** Agree the [current-user and school-context contracts](../docs/API.md#proposed-sf-050c-browser-context) before integration. Counts require separate authorized data sources. Preserve U2–U4. No new business workflows, live school records or deployment.

## Shared references and verification

Follow [frontend instructions](../frontend/AGENTS.md), [UI guidelines](../docs/UI_UX_GUIDELINES.md), [security](../docs/SECURITY.md), [decisions](../docs/DECISIONS.md) and [testing guidance](../docs/TESTING.md). After authorization, run pnpm lint, typecheck and production build for each implemented task. Record browser and accessibility evidence and any gaps. For C, rerun session, RBAC and school isolation tests.
