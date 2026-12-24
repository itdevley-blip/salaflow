# Current task

## Task ID and phase

SF-013 — Phase 01.3, Frontend Foundation.

## Objective

Provide a reproducible Next.js 16 frontend that can be checked, built and served independently.

## Scope

Set up the App Router, strict TypeScript, Tailwind CSS and pnpm in `frontend/`. Include a static Khmer and English placeholder and document the development workflow.

## Relevant references

- [Project status](../PROJECT_STATUS.md) and [task history](HISTORY.md)
- [Frontend boundary](../docs/ARCHITECTURE.md) and [roadmap](../docs/ROADMAP.md)
- [UI guidelines](../docs/UI_UX_GUIDELINES.md) and [development commands](../README.md)

## Acceptance criteria

- Reproduce the installation using the pinned pnpm version and frozen lockfile.
- Run lint, TypeScript checks and a production build.
- Verify the root page and compiled CSS with the production server.
- Check browser rendering, Khmer typography, responsive layout, pinned dependencies and the Git diff.

## Task-specific constraints

No business features, backend scaffolding or Phase 01.4 work.

## Authorization status

Owner authorized SF-013, a push to `feature/SF-013-frontend-foundation` and a PR targeting `main`. Merge and subsequent phases require separate authorization.

## Execution status

Implemented and verified locally. Frozen installation, lint, type checking and production builds passed, including a clean offline install from the pnpm cache. Development and production servers returned HTTP 200 at `/` with Khmer and English text and compiled Tailwind utilities. No business workflows were exercised.

Chromium 156 rendered the production page at 320×568, 390×844, 768×1024, 844×390 and 1440×900. The system font was Noto Sans Khmer. Text and logo stayed centered without clipping or overlap. After adding the missing tab icon, every viewport passed with no console errors. All 14 direct dependency pins matched the lockfile and installed packages.
